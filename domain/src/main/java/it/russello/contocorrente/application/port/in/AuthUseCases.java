package it.russello.contocorrente.application.port.in;

import it.russello.contocorrente.dto.LoginResponse;

public interface AuthUseCases {
    LoginResponse login(String username, String password);
}
