package it.russello.contocorrente.domain.application.port.in;

import it.russello.contocorrente.domain.dto.LoginResponse;

public interface LoginUseCase {
    LoginResponse login(String username, String password);
}
