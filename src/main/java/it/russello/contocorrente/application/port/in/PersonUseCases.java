package it.russello.contocorrente.application.port.in;

import it.russello.contocorrente.dto.PersonRequest;
import it.russello.contocorrente.dto.PersonResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PersonUseCases {
    PersonResponse create(PersonRequest request);

    Page<PersonResponse> findAll(Pageable pageable);

    PersonResponse findById(Long id);

    PersonResponse myProfile();

    PersonResponse update(Long id, PersonRequest request);

    void delete(Long id);
}
