package it.russello.contocorrente.domain.port.in;

import it.russello.contocorrente.domain.model.LoginResponse;

public interface LoginPort {
    LoginResponse login(String username, String password);
}
