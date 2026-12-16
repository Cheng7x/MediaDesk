package cheng7.mediadesk.user;

/**
 * 承接 users 查询结果的持久化对象，通过无参构造和属性方法供 MyBatis 映射。
 * 包含密码哈希，只在数据访问和认证转换中使用；对外身份响应使用 MeResponse。
 */
public class UserAccount {
    private Long id;
    private String account;
    private String passwordHash;
    private String displayName;

    public UserAccount() {}

    public UserAccount(Long id, String account, String passwordHash, String displayName) {
        this.id = id;
        this.account = account;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
