package com.stockflow.workspace.application;

import java.util.List;
import java.util.UUID;

import com.stockflow.identity.domain.User;
import com.stockflow.identity.domain.exception.UserNotFoundException;
import com.stockflow.identity.persistence.UserRepository;
import com.stockflow.membership.domain.WorkspaceMembership;
import com.stockflow.membership.domain.WorkspaceRole;
import com.stockflow.membership.persistence.WorkspaceMembershipRepository;
import com.stockflow.workspace.domain.Workspace;
import com.stockflow.workspace.domain.exception.WorkspaceNotFoundException;
import com.stockflow.workspace.persistence.WorkspaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {

  private final WorkspaceRepository workspaceRepository;
  private final WorkspaceMembershipRepository membershipRepository;
  private final UserRepository userRepository;

  public WorkspaceService(
    WorkspaceRepository workspaceRepository,
    WorkspaceMembershipRepository membershipRepository,
    UserRepository userRepository
  ) {
    this.workspaceRepository = workspaceRepository;
    this.membershipRepository = membershipRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public Workspace createWorkspace(String name, UUID ownerId) {
    String normalizedName = normalizeName(name);
    User owner = userRepository.findById(ownerId)
      .orElseThrow(UserNotFoundException::new);

    Workspace workspace = workspaceRepository.save(new Workspace(normalizedName, owner));
    membershipRepository.save(new WorkspaceMembership(workspace, owner, WorkspaceRole.OWNER));
    return workspace;
  }

  @Transactional(readOnly = true)
  public List<Workspace> getMyWorkspaces(UUID userId) {
    return membershipRepository.findAccessibleWorkspaces(userId);
  }

  @Transactional(readOnly = true)
  public Workspace getWorkspaceById(UUID workspaceId, UUID userId) {
    return membershipRepository
      .findByWorkspace_IdAndUser_Id(workspaceId, userId)
      .map(WorkspaceMembership::getWorkspace)
      .orElseThrow(WorkspaceNotFoundException::new);
  }

  private String normalizeName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Workspace name must not be blank");
    }
    String normalized = name.strip();
    if (normalized.length() > 255) {
      throw new IllegalArgumentException("Workspace name must be at most 255 characters");
    }
    return normalized;
  }
}
