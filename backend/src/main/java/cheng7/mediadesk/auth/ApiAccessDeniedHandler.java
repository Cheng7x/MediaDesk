package cheng7.mediadesk.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.Writer;
import java.util.UUID;

/**
 * 将安全过滤器中的访问拒绝转换为 JSON 403，并区分 CSRF 失败与其他拒绝原因。
 * CSRF 校验可能先于身份鉴别拒绝请求，因此收到 403 不代表用户已经登录。
 */
@Component
public class ApiAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper objectMapper;

    public ApiAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 使用稳定错误码表达拒绝类型，响应不包含异常消息或 CSRF token。
     *
     * @param request 被安全过滤器拒绝的请求
     * @param response 用于写入禁止存储的 JSON 403 响应
     * @param exception 决定错误码的拒绝原因
     * @throws IOException 获取响应 Writer 或输出 JSON 失败
     */
    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException exception
    ) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.setStatus(403);
        ApiError apiError;
        // 同时覆盖 token 缺失与不匹配，不把服务端期望值回显给客户端。
        if (exception instanceof CsrfException) {
            apiError = new ApiError(
                "CSRF_REJECTED",
                "请重试",
                UUID.randomUUID().toString()
            );
        } else {
            apiError = new ApiError(
                "FORBIDDEN",
                "请重试",
                UUID.randomUUID().toString()
            );
        }

        Writer writer = response.getWriter();

        objectMapper.writeValue(writer, apiError);
    }
}
