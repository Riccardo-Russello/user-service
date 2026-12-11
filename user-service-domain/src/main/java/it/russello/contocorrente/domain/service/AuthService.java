package it.russello.contocorrente.domain.service;

import it.russello.contocorrente.domain.application.port.in.LoginUseCase;
import it.russello.contocorrente.domain.application.port.out.LoginSecurity;
import it.russello.contocorrente.domain.application.port.out.PersonStore;
import it.russello.contocorrente.domain.dto.LoginResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AuthService implements LoginUseCase {
    private final LoginSecurity loginSecurity;
    private final PersonStore personStore;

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
