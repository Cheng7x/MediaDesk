package cheng7.mediadesk.auth;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 从当前认证身份构造字段白名单响应，避免暴露 principal 或持久化用户对象中的密码信息。
 */
@RestController
public class MeController {
    /**
     * 返回登录时的身份快照，不接受客户端指定其他用户，也不重新查询数据库。
     *
     * @param principal 由 Spring Security 从当前 Authentication 解析的 MediaDeskPrincipal；
     *                  依赖安全链先完成认证并保证身份类型匹配
     * @return 包含三个公开身份字段的 200 响应，设置 no-store 防止存储身份数据
     */
    @GetMapping("/api/me")
    public ResponseEntity<MeResponse> me(
        @AuthenticationPrincipal MediaDeskPrincipal principal
    ) {
        // BIGINT 以十进制字符串跨越 JavaScript 边界，避免大整数精度丢失。
        var body = new MeResponse(
            principal.getId().toString(),
            principal.getUsername(),
            principal.getDisplayName()
        );

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(body);
    }
}
