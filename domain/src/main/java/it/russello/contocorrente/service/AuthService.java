package it.russello.contocorrente.service;

import it.russello.contocorrente.application.port.in.AuthUseCases;
import it.russello.contocorrente.application.port.out.LoginSecurity;
import it.russello.contocorrente.application.port.out.PersonStore;
import it.russello.contocorrente.dto.LoginResponse;
import it.russello.contocorrente.exception.ApiException;
import it.russello.contocorrente.exception.ApiException.Code;

public class AuthService implements AuthUseCases {
    private final LoginSecurity loginSecurity;
    private final PersonStore personStore;

    public AuthService(LoginSecurity loginSecurity, PersonStore personStore) {
        this.loginSecurity = loginSecurity;
        this.personStore = personStore;
    }

    @Override
    public LoginResponse login(String username, String password) {
        var user = loginSecurity.authenticate(username, password);
        Long personId = personStore.findIdByUsername(user.username())
                .orElseThrow(() -> new ApiException(Code.INVALID_CREDENTIALS, "Utente non trovato"));
        long expiresIn = 3600;
        String token = loginSecurity.issueToken(user, personId, expiresIn);
        return new LoginResponse(token, "Bearer", expiresIn);
    }
}
