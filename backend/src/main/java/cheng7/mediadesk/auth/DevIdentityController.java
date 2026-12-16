package cheng7.mediadesk.auth;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仅在 local 环境提供表单登录后的教学落点，通过安全链保证已认证，再返回账号。
 * 正式身份字段由 /api/me 提供，此接口不直接暴露 Authentication 或 principal。
 */
@RestController
@Profile("local")
public class DevIdentityController {

    @GetMapping("/dev/me")
    public Map<String, String> me(Authentication authentication) {
        return Map.of("account", authentication.getName());
    }
}
