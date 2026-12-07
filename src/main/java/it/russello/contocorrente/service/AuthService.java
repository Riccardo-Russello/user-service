package it.russello.contocorrente.service;

import it.russello.contocorrente.application.port.in.AuthUseCases;
import it.russello.contocorrente.application.port.out.LoginSecurity;
import it.russello.contocorrente.application.port.out.PersonStore;
import it.russello.contocorrente.dto.LoginRequest;
import it.russello.contocorrente.dto.LoginResponse;
import it.russello.contocorrente.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCases {
    private final LoginSecurity loginSecurity;
    private final PersonStore personStore;

    @Override
    public LoginResponse login(LoginRequest request) {
        var user = loginSecurity.authenticate(request.username(), request.password());
        Long personId = personStore.findByUsername(user.username())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Utente non trovato"))
                .getId();
        long expiresIn = 3600;
        String token = loginSecurity.issueToken(user, personId, expiresIn);
        return new LoginResponse(token, "Bearer", expiresIn);
    }
}
