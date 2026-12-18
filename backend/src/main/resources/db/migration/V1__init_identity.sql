CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       account VARCHAR(32) NOT NULL,
    -- 保存含算法标识的完整 PasswordEncoder 编码，不保存明文或去掉前缀后的片段。
                       password_hash VARCHAR(255) NOT NULL,
                       display_name VARCHAR(64) NOT NULL,

                       PRIMARY KEY (id),
                       CONSTRAINT uk_users_account UNIQUE (account)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_bin;

CREATE TABLE workspaces (
                            id BIGINT NOT NULL AUTO_INCREMENT,
                            name VARCHAR(100) NOT NULL,

                            PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_bin;

CREATE TABLE memberships (
                             user_id BIGINT NOT NULL,
                             workspace_id BIGINT NOT NULL,
                             role VARCHAR(16) NOT NULL,
    -- 非 Owner 映射为 NULL；MySQL 唯一索引允许多个 NULL，使其他角色可并存。
    -- 配合下方唯一索引只能保证每空间至多一个 Owner，不能保证至少一个或阻止移除。
                             owner_workspace_id BIGINT GENERATED ALWAYS AS (
                                 CASE WHEN role = 'Owner' THEN workspace_id ELSE NULL END
                                 ) VIRTUAL,

                             PRIMARY KEY (user_id, workspace_id),
                             CONSTRAINT uk_membership_one_owner UNIQUE (owner_workspace_id),
    -- 联合主键以 user_id 开头，另设空间索引以支持按 workspace_id 查询成员。
                             KEY idx_memberships_workspace (workspace_id),

                             CONSTRAINT ck_memberships_role
                                 CHECK (role IN ('Owner', 'Editor', 'Reviewer')),

    -- RESTRICT 保护被引用的父记录，不会阻止直接删除成员行；Owner 保护仍需业务规则。
                             CONSTRAINT fk_membership_user
                                 FOREIGN KEY (user_id) REFERENCES users(id)
                                     ON DELETE RESTRICT ON UPDATE RESTRICT,
                             CONSTRAINT fk_membership_workspace
                                 FOREIGN KEY (workspace_id) REFERENCES workspaces(id)
                                     ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_bin;
