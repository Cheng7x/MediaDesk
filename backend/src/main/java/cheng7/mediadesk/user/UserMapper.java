package cheng7.mediadesk.user;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 提供认证所需的用户读取；账号规范化由调用方完成，本层不校验密码或授予权限。
 */
@Mapper
public interface UserMapper {

    /**
     * 按唯一账号读取用户，结果包含认证所需的完整密码编码，不可直接作为接口响应。
     *
     * @param account 已去除首尾 ASCII 空格、转为小写且通过格式校验的账号
     * @return 对应用户；没有匹配记录时返回 null
     */
    // #{account} 使用参数绑定；列别名使属性映射不依赖全局下划线转驼峰配置。
    @Select("""
        SELECT id, account, password_hash AS passwordHash, display_name AS displayName
        FROM users
        WHERE account = #{account}
    """)
    UserAccount findByAccount(@Param("account") String account);
}
