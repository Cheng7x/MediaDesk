package cheng7.mediadesk.workspace;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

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

    public WorkspacePageResponse listWorkspaces(
        Long userId,
        int page,
        int size
    ) {
        long offset = (long) (page - 1) * size;
        int fetchSize = size + 1;
        List<WorkspaceListItem> rows = workspaceMapper.findByUserId(userId, fetchSize, offset);
        boolean hasNext = rows.size() > size;

        List<WorkspaceResponse> items = new ArrayList<>();
        int endIndex = Math.min(rows.size(), size);
        for (WorkspaceListItem row : rows.subList(0, endIndex)) {
            items.add(new WorkspaceResponse(row.id().toString(), row.name(), row.role()));
        }

        return new WorkspacePageResponse(items, page, size, hasNext);
    }
}
