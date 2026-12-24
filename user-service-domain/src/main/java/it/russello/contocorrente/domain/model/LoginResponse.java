package it.russello.contocorrente.domain.model;

public record LoginResponse(String token, String tokenType, long expiresIn) {
}
