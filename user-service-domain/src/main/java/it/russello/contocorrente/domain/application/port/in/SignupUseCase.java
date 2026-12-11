package it.russello.contocorrente.domain.application.port.in;

import it.russello.contocorrente.domain.dto.PersonData;
import it.russello.contocorrente.domain.dto.PersonResponse;

public interface SignupUseCase {
    PersonResponse signup(PersonData data, String username, String password);
}