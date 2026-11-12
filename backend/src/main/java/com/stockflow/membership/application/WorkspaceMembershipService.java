package com.stockflow.membership.application;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.stockflow.identity.domain.User;
import com.stockflow.identity.domain.exception.UserNotFoundException;
import com.stockflow.identity.persistence.UserRepository;
import com.stockflow.membership.domain.WorkspaceMembership;
import com.stockflow.membership.domain.WorkspaceRole;
import com.stockflow.membership.domain.exception.MembershipAlreadyExistsException;
import com.stockflow.membership.persistence.WorkspaceMembershipRepository;
import com.stockflow.workspace.domain.exception.WorkspaceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceMembershipService {

  private final WorkspaceMembershipRepository membershipRepository;
  private final UserRepository userRepository;

  public WorkspaceMembershipService(
    WorkspaceMembershipRepository membershipRepository,
    UserRepository userRepository
  ) {
    this.membershipRepository = membershipRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public WorkspaceMembership addMember(
    UUID workspaceId,
    UUID actorId,
    String email,
    WorkspaceRole role
  ) {
    WorkspaceMembership actor = requireMember(workspaceId, actorId);
    requireOwner(actor);
    validateNewMember(email, role);

    User invited = findUserByEmail(email);
    if (membershipRepository.existsByWorkspace_IdAndUser_Id(workspaceId, invited.getId())) {
      throw new MembershipAlreadyExistsException();
    }

    WorkspaceMembership membership = new WorkspaceMembership(
      actor.getWorkspace(), invited, role
    );
    return membershipRepository.save(membership);
  }

  @Transactional(readOnly = true)
  public List<WorkspaceMembership> getMembers(UUID workspaceId, UUID actorId) {
    requireMember(workspaceId, actorId);
    return membershipRepository.findAllByWorkspace_IdOrderByCreatedAtAsc(workspaceId);
  }

  private WorkspaceMembership requireMember(UUID workspaceId, UUID actorId) {
    return membershipRepository.findByWorkspace_IdAndUser_Id(workspaceId, actorId)
      .orElseThrow(WorkspaceNotFoundException::new);
  }

  private void requireOwner(WorkspaceMembership actor) {
    if (actor.getRole() != WorkspaceRole.OWNER) {
      throw new AccessDeniedException("Only the workspace owner can add members");
    }
  }

  private void validateNewMember(String email, WorkspaceRole role) {
    if (email == null || email.isBlank()) {
      throw new IllegalArgumentException("Member email must not be blank");
    }
    if (role == null || role == WorkspaceRole.OWNER) {
      throw new IllegalArgumentException("Use ADMIN, MEMBER or VIEWER for new members");
    }
  }

  private User findUserByEmail(String email) {
    String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
    return userRepository.findByEmail(normalizedEmail)
      .orElseThrow(UserNotFoundException::new);
  }
}
