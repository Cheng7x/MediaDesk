package cheng7.mediadesk.auth;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;

/**
 * 手动运行以生成隔离练习账号的完整密码编码，编码器创建方式与 PasswordConfig 一致。
 * 此类是演示入口，不是自动化测试或账号初始化器；控制台输出只用于虚构样例。
 */
public class PasswordHashDemo {

    static void main(String[] args) {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        String hash = encoder.encode("MediaDesk-demo-27!");
        System.out.println(hash);
    }
}
