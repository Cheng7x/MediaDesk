package cheng7.mediadesk.workspace;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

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
}
