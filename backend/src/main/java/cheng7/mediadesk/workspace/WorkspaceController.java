package cheng7.mediadesk.workspace;

import cheng7.mediadesk.auth.ApiError;
import cheng7.mediadesk.auth.MediaDeskPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@RestController
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @PostMapping("/api/workspaces")
    public ResponseEntity<?> createWorkspace(
        @AuthenticationPrincipal MediaDeskPrincipal principal,
        @RequestBody JsonNode body
    ) {
        if (!body.isObject() || body.size() != 1 ||
        !body.has("name") || !body.get("name").isString()) {
            return invalidBody();
        }

        String name = body.get("name").stringValue();
        name = name.replaceAll("^ +| +$", "");

        if (name.isBlank() || name.codePointCount(0, name.length()) > 100) {
            return invalidBody();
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

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(
        HttpMessageNotReadableException exception
    ) {
        return invalidBody();
    }

    private ResponseEntity<ApiError> invalidBody() {
        return ResponseEntity.badRequest().body(
            new ApiError(
                "INVALID_BODY",
                "空间名称不合法",
                UUID.randomUUID().toString()
            )
        );
    }
}
