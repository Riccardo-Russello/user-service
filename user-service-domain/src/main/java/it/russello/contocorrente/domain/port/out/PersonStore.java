package it.russello.contocorrente.domain.port.out;

import it.russello.contocorrente.domain.model.PageResponse;
import it.russello.contocorrente.domain.model.PersonData;
import it.russello.contocorrente.domain.model.PersonPageQuery;
import it.russello.contocorrente.domain.model.PersonResponse;

import java.util.Optional;

public interface PersonStore {
    boolean existsByUsername(String username);

    Optional<Long> findIdByUsername(String username);

    Optional<PersonResponse> findById(Long id);

    PageResponse<PersonResponse> findAll(PersonPageQuery query);

    PersonResponse create(PersonData data, String username, String passwordHash);

    PersonResponse update(Long id, PersonData data);

    void delete(Long id);
}
