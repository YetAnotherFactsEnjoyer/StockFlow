package com.stockflow.product.application;

import java.util.UUID;

import com.stockflow.membership.domain.WorkspaceMembership;
import com.stockflow.membership.domain.WorkspaceRole;
import com.stockflow.membership.persistence.WorkspaceMembershipRepository;
import com.stockflow.workspace.domain.Workspace;
import com.stockflow.workspace.domain.exception.WorkspaceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class ProductAccessService {

  private final WorkspaceMembershipRepository membershipRepository;

  public ProductAccessService(WorkspaceMembershipRepository membershipRepository) {
    this.membershipRepository = membershipRepository;
  }

  public Workspace requireReadableWorkspace(UUID workspaceId, UUID actorId) {
    return requireMembership(workspaceId, actorId).getWorkspace();
  }

  public Workspace requireWritableWorkspace(UUID workspaceId, UUID actorId) {
    WorkspaceMembership membership = requireMembership(workspaceId, actorId);
    if (membership.getRole() == WorkspaceRole.VIEWER) {
      throw new AccessDeniedException("Viewer cannot modify products");
    }
    return membership.getWorkspace();
  }

  private WorkspaceMembership requireMembership(UUID workspaceId, UUID actorId) {
    return membershipRepository.findByWorkspace_IdAndUser_Id(workspaceId, actorId)
        .orElseThrow(WorkspaceNotFoundException::new);
  }
}
