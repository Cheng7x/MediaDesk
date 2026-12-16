package cheng7.mediadesk.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 为数据库认证提供统一的密码编码器，不在业务代码中自行比较或还原密码。
 */
@Configuration
public class PasswordConfig {

    /**
     * 保留编码中的算法标识，使校验时能选择对应的 PasswordEncoder。
     *
     * @return 框架提供的 DelegatingPasswordEncoder；入库时须保留包含 {id} 前缀的完整结果
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
