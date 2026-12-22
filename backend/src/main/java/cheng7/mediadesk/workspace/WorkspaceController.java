package cheng7.mediadesk.workspace;

import cheng7.mediadesk.auth.MediaDeskPrincipal;
import cheng7.mediadesk.exception.InvalidBodyException;
import cheng7.mediadesk.exception.InvalidQueryException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Set;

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

    @GetMapping("/api/workspaces")
    public ResponseEntity<WorkspacePageResponse> listWorkspaces(
        @AuthenticationPrincipal MediaDeskPrincipal principal,
        @RequestParam MultiValueMap<String, String> params
    ) {
        Set<String> allowedParams = Set.of("page", "size");
        if (!allowedParams.containsAll(params.keySet())) {
            throw new InvalidQueryException("参数不合法");
        }

        int page = parsePositiveInt(params, "page", 1);
        int size = parsePositiveInt(params, "size", 20);
        if (size > 100) {
            throw new InvalidQueryException("参数不合法");
        }

        WorkspacePageResponse body = workspaceService.listWorkspaces(principal.getId(), page, size);
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(body);
    }

    private int parsePositiveInt(
        MultiValueMap<String, String> params,
        String key,
        int defaultValue
    ) {
        List<String> values = params.get(key);
        if (values == null) {
            return defaultValue;
        }

        if (values.size() != 1) {
            throw new InvalidQueryException("参数不合法");
        }

        String value = values.getFirst();
        if (!value.matches("[0-9]+")) {
            throw new InvalidQueryException("参数不合法");
        }

        int intValue;
        try {
            intValue = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidQueryException("分页参数超出范围");
        }

        if (intValue <= 0) {
            throw new InvalidQueryException("参数不合法");
        }

        return intValue;

    }
}
