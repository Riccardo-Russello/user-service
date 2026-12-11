package it.russello.contocorrente.domain.application.port.out;

public interface PasswordHasher {
    String encode(String password);
}
