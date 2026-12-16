package cheng7.mediadesk.auth;

import cheng7.mediadesk.user.UserAccount;
import cheng7.mediadesk.user.UserMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Locale;

/**
 * 将数据库用户转换为 Spring Security 的认证身份，密码校验由 DaoAuthenticationProvider 承担。
 * 此处不加载空间角色；空间权限需要根据请求处理时的成员关系另行判断。
 */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final UserMapper userMapper;

    public DatabaseUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 按登录账号加载身份；账号格式错误与用户不存在使用相同的失败提示。
     * 数据库访问异常继续向上传播，避免将基础设施故障误报为账号不存在。
     *
     * @param username 登录表单传入的非空账号；仅去除首尾 ASCII 空格并转为小写
     * @return 包含稳定用户 ID、显示名和待校验密码哈希的新身份对象
     * @throws UsernameNotFoundException 规范化后的账号不符合格式或没有对应用户
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        // Locale.ROOT 使账号大小写转换不随服务器语言变化；原始密码不参与账号规范化。
        String account = username
            .replaceAll("^ +| +$", "")
            .toLowerCase(Locale.ROOT);

        if (!account.matches("[a-z0-9_]{3,32}")) {
            throw new UsernameNotFoundException("账号或密码错误");
        }

        UserAccount user = userMapper.findByAccount(account);

        if (user == null) {
            throw new UsernameNotFoundException("账号或密码错误");
        }

        // 空权限集合不影响 authenticated() 判断，但不授予任何空间角色或资源访问权。
        return new MediaDeskPrincipal(
            user.getId(),
            user.getAccount(),
            user.getPasswordHash(),
            user.getDisplayName(),
            Collections.emptyList()
        );
    }
}
