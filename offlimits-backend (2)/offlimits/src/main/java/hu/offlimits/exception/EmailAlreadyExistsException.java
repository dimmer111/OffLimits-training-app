package hu.offlimits.exception;

public class EmailAlreadyExistsException extends ApiException {
    public EmailAlreadyExistsException() {
        super(409, "An account with this email address already exists.");
    }
}
