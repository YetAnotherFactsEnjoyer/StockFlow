package com.stockflow.membership.api.dto;

import com.stockflow.membership.domain.WorkspaceRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
  @NotBlank @Email String email,
  @NotNull WorkspaceRole role
) {
}
