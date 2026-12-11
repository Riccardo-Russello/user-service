package it.russello.contocorrente.application.port.in;

import it.russello.contocorrente.dto.LoginResponse;

public interface AuthUseCase {
    LoginResponse login(String username, String password);
}
