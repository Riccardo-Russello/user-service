package it.russello.contocorrente.application.port.in;

import it.russello.contocorrente.dto.*;

public interface PersonUseCases {
    PersonResponse create(PersonData data, String username, String password);

    PageResponse<PersonResponse> findAll(PersonPageQuery query);

    PersonResponse findById(Long id);

    PersonResponse myProfile();

    PersonResponse update(Long id, PersonData data);

    void delete(Long id);
}
