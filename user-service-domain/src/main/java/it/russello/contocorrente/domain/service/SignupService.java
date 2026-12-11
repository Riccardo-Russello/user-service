package it.russello.contocorrente.domain.service;

import it.russello.contocorrente.domain.application.port.in.SignupUseCase;
import it.russello.contocorrente.domain.application.port.out.PasswordHasher;
import it.russello.contocorrente.domain.application.port.out.PersonStore;
import it.russello.contocorrente.domain.dto.PersonData;
import it.russello.contocorrente.domain.dto.PersonResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SignupService implements SignupUseCase {
    private final PersonStore personStore;
    private final PasswordHasher passwordHasher;

    @Override
    public PersonResponse signup(PersonData data, String username, String password) {
        if (personStore.existsByUsername(username)) {
            throw new ApiException(ApiException.Code.USERNAME_ALREADY_EXISTS, "Username già utilizzato");
        }
        return personStore.create(data, username, passwordHasher.encode(password));
    }
}