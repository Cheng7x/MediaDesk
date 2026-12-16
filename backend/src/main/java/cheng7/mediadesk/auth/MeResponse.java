package cheng7.mediadesk.auth;

/**
 * 身份接口允许公开的字段集合，与数据库实体及认证凭据分离。
 *
 * @param id 稳定用户 ID 的十进制字符串，避免 JavaScript 数值精度丢失
 * @param account 登录时的规范化账号
 * @param displayName 登录时的显示名快照，不随数据库修改自动刷新
 */
public record MeResponse(
    String id,
    String account,
    String displayName) {}
