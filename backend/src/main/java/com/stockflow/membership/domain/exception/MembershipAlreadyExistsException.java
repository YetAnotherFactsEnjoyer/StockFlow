package com.stockflow.membership.domain.exception;

public class MembershipAlreadyExistsException extends RuntimeException {

  public MembershipAlreadyExistsException() {
    super("User is already a member of this workspace");
  }
}
