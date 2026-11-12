package com.stockflow.workspace.api.dto;

import java.time.Instant;
import java.util.UUID;

import com.stockflow.workspace.domain.Workspace;

public record WorkspaceResponse(
  UUID id,
  String name,
  Instant createdAt
) {
  public static WorkspaceResponse from(Workspace workspace) {
    return new WorkspaceResponse(
      workspace.getId(),
      workspace.getName(),
      workspace.getCreatedAt()
    );
  }
}
