package cheng7.mediadesk.auth;

import cheng7.mediadesk.user.UserAccount;
import cheng7.mediadesk.user.UserMapper;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitWebConfig(LoginFailureTest.Config.class)
@ActiveProfiles("local")
class LoginFailureTest {
    @Configuration
    @EnableWebSecurity
    @EnableWebMvc
    @Import({LocalSecurityConfig.class, PasswordConfig.class, DatabaseUserDetailsService.class,
        ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class, ApiLoginFailureHandler.class,
        CsrfController.class, MeController.class})
    static class Config {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }

        // 仅替换查询边界，让真实的认证 Provider 负责区分密码错误与依赖故障。
        @Bean
        UserMapper userMapper(PasswordEncoder encoder) {
            String hash = encoder.encode("test-only");
            return account -> {
                if ("unavailable".equals(account)) {
                    throw new DataAccessResourceFailureException("mapper-failure-marker");
                }
                return new UserAccount(1L, account, hash, "测试用户");
            };
        }
    }

    private MockMvc mvc;

    @BeforeEach
    void setUp(@Autowired WebApplicationContext context,
               @Qualifier("springSecurityFilterChain") @Autowired Filter security) {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        checkFailure("demo_user", 401, "BAD_CREDENTIALS");
    }

    @Test
    void databaseFailureReturns500WithoutInternalDetails() throws Exception {
        checkFailure("unavailable", 500, "INTERNAL_ERROR");
    }

    private void checkFailure(String account, int expected, String code) throws Exception {
        var session = new MockHttpSession();
        var response = mvc.perform(get("/api/auth/csrf").session(session))
            .andExpect(status().isOk()).andReturn().getResponse();
        var csrf = new ObjectMapper().readValue(response.getContentAsByteArray(), CsrfResponse.class);
        mvc.perform(post("/api/auth/login").session(session)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(csrf.headerName(), csrf.token())
                .param("account", account).param("password", "wrong"))
            .andExpect(status().is(expected))
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.code").value(code))
            .andExpect(content().string(not(containsString("mapper-failure-marker"))));
        mvc.perform(get("/api/me").session(session))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"));
    }
}
