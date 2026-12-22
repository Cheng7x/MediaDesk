package cheng7.mediadesk.workspace;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkspaceMapper {

    @Options(
        useGeneratedKeys = true,
        keyProperty = "id",
        keyColumn = "id"
    )

    @Insert("""
    INSERT INTO workspaces (name)
    VALUES(#{name})
    """)
    int insert(Workspace workspace);

    @Select("""
    SELECT w.id, w.name, m.role
    FROM memberships AS m
    INNER JOIN workspaces AS w
        ON m.workspace_id = w.id
    WHERE m.user_id = #{userId}
    ORDER BY w.id
    LIMIT #{fetchSize} OFFSET #{offset};
    """)
    List<WorkspaceListItem> findByUserId(
        @Param("userId") Long userId,
        @Param("fetchSize") int fetchSize,
        @Param("offset") Long offset
    );
}
