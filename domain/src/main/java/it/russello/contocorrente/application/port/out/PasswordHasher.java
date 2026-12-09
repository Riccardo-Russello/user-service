package it.russello.contocorrente.application.port.out;

public interface PasswordHasher {
    String encode(String password);
}
