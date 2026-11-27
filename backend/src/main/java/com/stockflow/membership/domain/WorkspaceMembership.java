package com.stockflow.membership.domain;

import java.time.Instant;
import java.util.UUID;

import com.stockflow.identity.domain.User;
import com.stockflow.workspace.domain.Workspace;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(
  name = "workspace_memberships",
  uniqueConstraints = @UniqueConstraint(
    name = "uq_workspace_memberships_workspace_user",
    columnNames = {"workspace_id", "user_id"}
  )
)
public class WorkspaceMembership {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "workspace_id", nullable = false)
  private Workspace workspace;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private WorkspaceRole role;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  protected WorkspaceMembership() {
  }

  public WorkspaceMembership(Workspace workspace, User user, WorkspaceRole role) {
    this.workspace = workspace;
    this.user = user;
    this.role = role;
  }

  public UUID getId() {
    return id;
  }

  public Workspace getWorkspace() {
    return workspace;
  }

  public User getUser() {
    return user;
  }

  public WorkspaceRole getRole() {
    return role;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
