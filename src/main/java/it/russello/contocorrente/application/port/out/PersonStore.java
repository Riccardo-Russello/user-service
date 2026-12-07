package it.russello.contocorrente.application.port.out;

import it.russello.contocorrente.entity.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PersonStore {
    boolean existsByUsername(String username);

    Optional<Person> findByUsername(String username);

    Optional<Person> findById(Long id);

    Page<Person> findAll(Pageable pageable);

    Person save(Person person);

    void delete(Person person);
}
