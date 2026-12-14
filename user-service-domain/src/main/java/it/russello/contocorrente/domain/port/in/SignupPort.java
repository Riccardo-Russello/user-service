package it.russello.contocorrente.domain.port.in;

import it.russello.contocorrente.domain.model.PersonData;
import it.russello.contocorrente.domain.model.PersonResponse;

public interface SignupPort {
    PersonResponse signup(PersonData data, String username, String password);
}