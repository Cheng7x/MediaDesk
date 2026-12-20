package cheng7.mediadesk.workspace;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MembershipMapper {

    @Insert("""
    INSERT INTO memberships (user_id, workspace_id, role)
    VALUES (#{userId}, #{workspaceId}, 'Owner')
    """)
    int insertOwner(
        @Param("userId") Long userId,
        @Param("workspaceId") Long workspaceId
    );
}
