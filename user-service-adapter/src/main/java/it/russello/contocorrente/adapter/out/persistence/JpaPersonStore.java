package it.russello.contocorrente.adapter.out.persistence;

import it.russello.contocorrente.domain.application.port.out.PersonStore;
import it.russello.contocorrente.domain.dto.PageResponse;
import it.russello.contocorrente.domain.dto.PersonData;
import it.russello.contocorrente.domain.dto.PersonPageQuery;
import it.russello.contocorrente.domain.dto.PersonResponse;
import it.russello.contocorrente.adapter.entity.Person;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import it.russello.contocorrente.adapter.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPersonStore implements PersonStore {
    private final PersonRepository repository;

    @Override
    public Optional<Long> findIdByUsername(String username) {
        return repository.findByUsername(username).map(Person::getId);
    }

    @Override
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    @Override
    public Optional<PersonResponse> findById(Long id) {
        return repository.findById(id).map(JpaPersonStore::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PersonResponse> findAll(PersonPageQuery query) {
        var orders = query.orders().stream()
                .map(order -> {
                    var direction = order.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC;
                    var sortOrder = new Sort.Order(direction, order.property());
                    return order.ignoreCase() ? sortOrder.ignoreCase() : sortOrder;
                })
                .toList();
        var pageable = PageRequest.of(query.page(), query.size(), Sort.by(orders));
        var page = repository.findAll(pageable).map(JpaPersonStore::toResponse);
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public PersonResponse create(PersonData data, String username, String passwordHash) {
        var person = new Person(data.firstName(), data.lastName(), data.dateOfBirth());
        person.setUsername(username);
        person.setPassword(passwordHash);
        return toResponse(repository.save(person));
    }

    @Override
    @Transactional
    public PersonResponse update(Long id, PersonData data) {
        var person = repository.findById(id)
                .orElseThrow(() -> new ApiException(Code.PERSON_NOT_FOUND, "Persona non trovata"));
        person.setFirstName(data.firstName());
        person.setLastName(data.lastName());
        person.setDateOfBirth(data.dateOfBirth());
        return toResponse(repository.save(person));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
        repository.flush();
    }

    private static PersonResponse toResponse(Person person) {
        return new PersonResponse(person.getId(), person.getFirstName(),
                person.getLastName(), person.getDateOfBirth());
    }
}
