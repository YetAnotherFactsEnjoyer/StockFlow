package com.stockflow.workspace.domain.exception;

public class WorkspaceNotFoundException extends RuntimeException {

  public WorkspaceNotFoundException() {
    super("Workspace not found");
  }
}
