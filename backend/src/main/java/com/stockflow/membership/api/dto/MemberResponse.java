package com.stockflow.membership.api.dto;

import java.time.Instant;
import java.util.UUID;

import com.stockflow.membership.domain.WorkspaceMembership;
import com.stockflow.membership.domain.WorkspaceRole;

public record MemberResponse(
  UUID id,
  UUID workspaceId,
  UUID userId,
  WorkspaceRole role,
  Instant createdAt
) {
  public static MemberResponse from(WorkspaceMembership membership) {
    return new MemberResponse(
      membership.getId(),
      membership.getWorkspace().getId(),
      membership.getUser().getId(),
      membership.getRole(),
      membership.getCreatedAt()
    );
  }
}
