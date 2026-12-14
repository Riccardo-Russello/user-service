package it.russello.contocorrente.domain.port.in;

import it.russello.contocorrente.domain.model.*;

public interface PersonPort {
    PageResponse<PersonResponse> findAll(PersonPageQuery query);

    PersonResponse findById(Long id);

    PersonResponse myProfile();

    PersonResponse update(Long id, PersonData data);

    void delete(Long id);
}
