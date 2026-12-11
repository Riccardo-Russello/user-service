package it.russello.contocorrente.domain.dto;

public record LoginResponse(String token, String tokenType, long expiresIn) {
}
