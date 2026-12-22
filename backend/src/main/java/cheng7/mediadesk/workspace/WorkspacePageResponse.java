package cheng7.mediadesk.workspace;

import java.util.List;

public record WorkspacePageResponse(
    List<WorkspaceResponse> items,
    int page,
    int size,
    boolean hasNext
) {}
