package cheng7.mediadesk.workspace;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {

    private final WorkspaceMapper workspaceMapper;
    private final MembershipMapper membershipMapper;

    public WorkspaceService(
        WorkspaceMapper workspaceMapper,
        MembershipMapper membershipMapper
    ) {
        this.workspaceMapper = workspaceMapper;
        this.membershipMapper = membershipMapper;
    }

    @Transactional
    public Workspace createWorkspace(Long userId, String name) {
        Workspace workspace = new Workspace(name);
        int workspaceMapperAffectedRows = workspaceMapper.insert(workspace);
        if (workspaceMapperAffectedRows != 1 || workspace.getId() == null) {
            throw new IllegalStateException("空间创建失败或主键未回填");
        }

        int membershipMapperAffectedRows = membershipMapper.insertOwner(userId, workspace.getId());
        if (membershipMapperAffectedRows != 1) {
            throw new IllegalStateException("Owner插入失败");
        }

        return workspace;
    }
}
