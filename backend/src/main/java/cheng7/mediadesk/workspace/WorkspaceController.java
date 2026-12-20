package cheng7.mediadesk.workspace;

import cheng7.mediadesk.auth.MediaDeskPrincipal;
import cheng7.mediadesk.exception.InvalidBodyException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @PostMapping("/api/workspaces")
    public ResponseEntity<WorkspaceResponse> createWorkspace(
        @AuthenticationPrincipal MediaDeskPrincipal principal,
        @RequestBody JsonNode body
    ) {
        if (!body.isObject() || body.size() != 1 ||
        !body.has("name") || !body.get("name").isString()) {
            throw new InvalidBodyException("空间名称不合法");
        }

        String name = body.get("name").stringValue();
        name = name.replaceAll("^ +| +$", "");

        if (name.isBlank() || name.codePointCount(0, name.length()) > 100) {
            throw new InvalidBodyException("空间名称不合法");
        }

        Long userId = principal.getId();
        Workspace workspace = workspaceService.createWorkspace(userId, name);

        return ResponseEntity.status(201).body(
            new WorkspaceResponse(
                workspace.getId().toString(),
                workspace.getName(),
                "Owner"
            )
        );
    }
}
