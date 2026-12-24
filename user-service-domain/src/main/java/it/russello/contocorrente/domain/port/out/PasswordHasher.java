package it.russello.contocorrente.domain.port.out;

public interface PasswordHasher {
    String encode(String password);
}
