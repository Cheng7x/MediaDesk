package cheng7.mediadesk.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.Writer;
import java.util.UUID;

/**
 * 在安全过滤器层将受保护 API 的未登录请求转换为 JSON 401，避免客户端收到登录页重定向。
 * 该处理发生在 MVC Controller 之前，不依赖 ControllerAdvice 捕获异常。
 */
@Component
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public ApiAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 写入固定的公开错误字段，不向客户端暴露认证异常细节。
     *
     * @param request 触发认证要求的请求
     * @param response 用于写入状态、禁止存储的缓存指令和 JSON 错误体的响应
     * @param authenticationException 认证失败上下文，不直接序列化到响应
     * @throws IOException 获取响应 Writer 或输出 JSON 失败
     */
    @Override
    public void commence(
        @NonNull HttpServletRequest request,
        HttpServletResponse response,
        @NonNull AuthenticationException authenticationException
    ) throws IOException {
        response.setStatus(401);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        Writer writer = response.getWriter();

        // 此 UUID 在生成错误体时创建，尚未与请求上下文或日志关联。
        ApiError apiError = new ApiError(
            "AUTH_REQUIRED",
            "请先登录",
            UUID.randomUUID().toString()
        );

        objectMapper.writeValue(writer, apiError);
    }
}
