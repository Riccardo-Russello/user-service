package it.russello.contocorrente.domain.usecase;

import it.russello.contocorrente.domain.port.in.LoginPort;
import it.russello.contocorrente.domain.port.out.LoginSecurity;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.model.LoginResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoginUseCase implements LoginPort {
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
