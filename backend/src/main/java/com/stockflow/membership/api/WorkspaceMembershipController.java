package com.stockflow.membership.api;

import java.util.List;
import java.util.UUID;

import com.stockflow.membership.api.dto.AddMemberRequest;
import com.stockflow.membership.api.dto.MemberResponse;
import com.stockflow.membership.application.WorkspaceMembershipService;
import com.stockflow.membership.domain.WorkspaceMembership;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/members")
public class WorkspaceMembershipController {

  private final WorkspaceMembershipService membershipService;

  public WorkspaceMembershipController(WorkspaceMembershipService membershipService) {
    this.membershipService = membershipService;
  }

  @PostMapping
  public ResponseEntity<MemberResponse> addMember(
    @PathVariable("workspaceId") UUID workspaceId,
    @Valid @RequestBody AddMemberRequest request,
    @AuthenticationPrincipal Jwt jwt
  ) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    WorkspaceMembership added = membershipService.addMember(
      workspaceId, actorId, request.email(), request.role()
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(MemberResponse.from(added));
  }

  @GetMapping
  public List<MemberResponse> getMembers(
    @PathVariable("workspaceId") UUID workspaceId,
    @AuthenticationPrincipal Jwt jwt
  ) {
    UUID actorId = UUID.fromString(jwt.getSubject());
    return membershipService.getMembers(workspaceId, actorId).stream()
      .map(MemberResponse::from)
      .toList();
  }
}
