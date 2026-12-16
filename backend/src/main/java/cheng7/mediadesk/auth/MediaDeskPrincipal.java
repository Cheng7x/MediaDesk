package cheng7.mediadesk.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * 在框架 User 上扩展业务身份，供认证成功后的会话及身份接口使用。
 * 账号与显示名是登录时快照，不在此保存可能变化的空间成员关系。
 * 沿用父类的凭据擦除能力，不额外保存一份密码哈希，也不直接作为 HTTP 响应序列化。
 */
public class MediaDeskPrincipal extends User {
    private final Long id;
    private final String displayName;

    /**
     * 创建一次用户加载对应的身份；构造对象本身不代表密码已验证成功。
     *
     * @param id 数据库生成的稳定用户 ID，身份接口依赖其非空
     * @param account 数据库保存的规范化登录账号
     * @param passwordHash 供 Provider 校验的完整密码编码，交由父类保存及擦除
     * @param displayName 登录时读取的显示名
     * @param authorities 框架权限集合，不可为 null；当前调用方传入空集合
     */
    public MediaDeskPrincipal(
        Long id,
        String account,
        String passwordHash,
        String displayName,
        Collection<? extends GrantedAuthority> authorities
    ) {
        super(account, passwordHash, authorities);
        this.id = id;
        this.displayName = displayName;
    }

    public Long getId() {
        return this.id;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}
