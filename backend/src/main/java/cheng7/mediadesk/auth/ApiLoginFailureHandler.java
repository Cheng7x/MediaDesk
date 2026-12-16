package cheng7.mediadesk.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.Writer;
import java.util.UUID;

@Component
public class ApiLoginFailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;

    public ApiLoginFailureHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     *
     * @param request the request during which the authentication attempt occurred.
     * @param response the response.
     * @param exception the exception which was thrown to reject the authentication
     * request.
     * @throws IOException 获取响应 Writer 或输出 JSON 失败
     */

    @Override
    public void onAuthenticationFailure(
        @NonNull HttpServletRequest request,
        HttpServletResponse response,
        @NonNull AuthenticationException exception
    ) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        Writer writer = response.getWriter();

        ApiError apiError;

        if (exception instanceof AuthenticationServiceException) {
            response.setStatus(500);
            apiError = new ApiError(
                "INTERNAL_ERROR",
                "登录暂时不可用",
                UUID.randomUUID().toString()
            );
        } else {
            response.setStatus(401);
            apiError = new ApiError(
                "BAD_CREDENTIALS",
                "账号或密码错误",
                UUID.randomUUID().toString()
            );
        }

        objectMapper.writeValue(writer, apiError);
    }
}
