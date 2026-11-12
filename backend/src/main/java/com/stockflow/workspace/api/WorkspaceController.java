package com.stockflow.workspace.api;

import java.util.List;
import java.util.UUID;

import com.stockflow.workspace.api.dto.WorkspaceRequest;
import com.stockflow.workspace.api.dto.WorkspaceResponse;
import com.stockflow.workspace.application.WorkspaceService;
import com.stockflow.workspace.domain.Workspace;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

  private final WorkspaceService workspaceService;

  public WorkspaceController(WorkspaceService workspaceService) {
    this.workspaceService = workspaceService;
  }

  @PostMapping
  public ResponseEntity<WorkspaceResponse> createWorkspace(
    @Valid @RequestBody WorkspaceRequest request,
    @AuthenticationPrincipal Jwt jwt
  ) {
    UUID userId = UUID.fromString(jwt.getSubject());
    Workspace created = workspaceService.createWorkspace(request.name(), userId);
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(WorkspaceResponse.from(created));
  }

  @GetMapping
  public List<WorkspaceResponse> getMyWorkspaces(@AuthenticationPrincipal Jwt jwt) {
    UUID userId = UUID.fromString(jwt.getSubject());
    return workspaceService.getMyWorkspaces(userId).stream()
      .map(WorkspaceResponse::from)
      .toList();
  }

  @GetMapping("/{workspaceId}")
  public WorkspaceResponse getWorkspaceById(
    @PathVariable("workspaceId") UUID workspaceId,
    @AuthenticationPrincipal Jwt jwt
  ) {
    UUID userId = UUID.fromString(jwt.getSubject());
    Workspace workspace = workspaceService.getWorkspaceById(workspaceId, userId);
    return WorkspaceResponse.from(workspace);
  }
}
