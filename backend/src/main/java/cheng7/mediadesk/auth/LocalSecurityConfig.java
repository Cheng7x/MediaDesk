package cheng7.mediadesk.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

/**
 * 仅在 local 环境组装数据库认证与 Session 表单登录，提供当前身份实践所需的安全链。
 * 未启用 local 时本配置不生效，不能据此推定其他环境采用相同的放行和错误响应规则。
 */
@Configuration
@Profile("local")
public class LocalSecurityConfig {
    /**
     * 将身份查询和密码校验交给同一 DaoAuthenticationProvider，业务查询层无需接触原始密码。
     *
     * @param userDetailsService 按账号加载数据库身份的服务
     * @param passwordEncoder 与数据库密码编码格式匹配的校验器
     * @return 供本地安全链使用的认证 Provider
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
        UserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * 为 API 选择 JSON 认证入口，同时保留本地表单登录与框架默认的 CSRF、Session 和注销机制。
     * permitAll 只放行授权检查，不会跳过安全过滤器或关闭 CSRF 校验。
     *
     * @param http Spring 提供的本次安全链构建器
     * @param authenticationProvider 数据库身份认证 Provider
     * @param apiAuthenticationEntryPoint 受保护 API 的未登录响应处理器
     * @param apiAccessDeniedHandler 此安全链共用的访问拒绝处理器
     * @return local 环境的 HTTP 安全过滤器链
     * @throws Exception 安全链配置或构建失败
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        DaoAuthenticationProvider authenticationProvider,
        ApiAuthenticationEntryPoint apiAuthenticationEntryPoint,
        ApiAccessDeniedHandler apiAccessDeniedHandler,
        ApiLoginFailureHandler apiLoginFailureHandler
    ) throws Exception {
        // 静态工厂方法 返回一个使用默认路径解析的 Builder 对象
        var paths = PathPatternRequestMatcher.withDefaults();
        // 创建一个匹配规则对象
        var apiLogout = paths.matcher(HttpMethod.POST, "/api/auth/logout");
        var formLogout = paths.matcher(HttpMethod.POST, "/logout");
        http.authenticationProvider(authenticationProvider)
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/api/ping",
                    "/api/dev/database",
                    "/error"
                ).permitAll()
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/csrf")
                .permitAll()
                .anyRequest().authenticated()
            )
            // 始终跳转到教学身份页，即使登录前保存了其他目标请求。
            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("account")
                .successHandler((request, response, authentication) -> {
                    response.setHeader("Cache-Control", "no-store");

                    if ("navigate".equals(request.getHeader("Sec-Fetch-Mode"))) {
                        response.sendRedirect(request.getContextPath() + "/api/me");
                        return;
                    }
                    
                    response.setStatus(204);
                })
                .failureHandler(apiLoginFailureHandler)
                .permitAll()
            )
            .exceptionHandling(handling -> handling
                .defaultAuthenticationEntryPointFor(
                    apiAuthenticationEntryPoint,
                    PathPatternRequestMatcher.withDefaults().matcher("/api/**")
                )
                // 此处没有路径匹配限制；表单等非 API 请求的拒绝也使用该 JSON 处理器。
                .accessDeniedHandler(apiAccessDeniedHandler)
            )
            // CSRF 保持默认启用；实际注销使用带有效 CSRF token 的 POST 请求。
            .logout(logout -> logout
                .logoutRequestMatcher(new OrRequestMatcher(apiLogout, formLogout))
                .logoutSuccessHandler(((request, response, authentication) -> {
                    if (apiLogout.matches(request)) {
                        response.setHeader("Cache-Control", "no-store");
                        response.setStatus(204);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/login?logout");
                    }
                })));

        return http.build();
    }
}
