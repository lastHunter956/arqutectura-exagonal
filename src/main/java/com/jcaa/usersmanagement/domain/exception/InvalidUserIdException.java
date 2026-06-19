package com.jcaa.usersmanagement.domain.exception;

public final class InvalidUserIdException extends DomainException {

  private static final String MESSAGE_EMPTY = "The user id must not be empty.";

  private InvalidUserIdException(final String message) {
    super(message);
  }

  public static InvalidUserIdException becauseValueIsEmpty() {
    return new InvalidUserIdException(MESSAGE_EMPTY);
  }

  public static InvalidUserIdException becauseFormatIsInvalid(final String value) {
    return new InvalidUserIdException(String.format("The user id '%s' has an invalid format. It must be a valid UUID.", value));
  }
}
