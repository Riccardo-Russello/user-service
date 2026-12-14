package it.russello.contocorrente.domain.service;

import it.russello.contocorrente.domain.port.in.SignupPort;
import it.russello.contocorrente.domain.port.out.PasswordHasher;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.model.PersonData;
import it.russello.contocorrente.domain.model.PersonResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SignupUseCase implements SignupPort {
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