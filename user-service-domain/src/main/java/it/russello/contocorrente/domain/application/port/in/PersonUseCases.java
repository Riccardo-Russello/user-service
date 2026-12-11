package it.russello.contocorrente.domain.application.port.in;

import it.russello.contocorrente.domain.dto.*;

public interface PersonUseCases {
    PageResponse<PersonResponse> findAll(PersonPageQuery query);

    PersonResponse findById(Long id);

    PersonResponse myProfile();

    PersonResponse update(Long id, PersonData data);

    void delete(Long id);
}
