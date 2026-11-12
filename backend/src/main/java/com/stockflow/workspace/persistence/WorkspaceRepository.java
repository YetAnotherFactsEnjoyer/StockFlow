package com.stockflow.workspace.persistence;

import java.util.UUID;

import com.stockflow.workspace.domain.Workspace;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
}
