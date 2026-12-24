package it.russello.contocorrente.domain.exception;

public class ApiException extends RuntimeException {
    public enum Code {
        USERNAME_ALREADY_EXISTS,
        PERSON_HAS_ACCOUNT,
        PERSON_NOT_FOUND,
        INVALID_CREDENTIALS,
        UPSTREAM_UNAVAILABLE
    }

    private final Code code;

    public ApiException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }

}
