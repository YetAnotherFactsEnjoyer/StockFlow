package com.stockflow.membership.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.stockflow.membership.domain.WorkspaceMembership;
import com.stockflow.workspace.domain.Workspace;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkspaceMembershipRepository
  extends JpaRepository<WorkspaceMembership, UUID> {

  @Query("""
    select m.workspace
    from WorkspaceMembership m
    where m.user.id = :userId
    order by m.workspace.createdAt desc
    """)
  List<Workspace> findAccessibleWorkspaces(@Param("userId") UUID userId);

  @EntityGraph(attributePaths = "workspace")
  Optional<WorkspaceMembership> findByWorkspace_IdAndUser_Id(
    UUID workspaceId,
    UUID userId
  );

  boolean existsByWorkspace_IdAndUser_Id(UUID workspaceId, UUID userId);

  @EntityGraph(attributePaths = {"workspace", "user"})
  List<WorkspaceMembership> findAllByWorkspace_IdOrderByCreatedAtAsc(UUID workspaceId);
}
