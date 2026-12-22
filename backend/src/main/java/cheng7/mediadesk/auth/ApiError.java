package cheng7.mediadesk.auth;

/**
 * 安全处理器使用的公开错误体，不承载异常堆栈或内部认证数据。
 *
 * @param code      供客户端区分错误类型的稳定代码
 * @param message   面向用户的提示
 * @param requestId 当前处理器为错误响应生成的 UUID，尚不是贯穿请求与日志的追踪标识
 */
public record ApiError(
        String code,
        String message,
        String requestId) {
}
