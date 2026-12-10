package it.russello.contocorrente.application.port.out;

import it.russello.contocorrente.dto.PageResponse;
import it.russello.contocorrente.dto.PersonData;
import it.russello.contocorrente.dto.PersonPageQuery;
import it.russello.contocorrente.dto.PersonResponse;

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
