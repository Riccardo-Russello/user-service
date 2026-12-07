package it.russello.contocorrente.service;

import it.russello.contocorrente.dto.PersonRequest;
import it.russello.contocorrente.dto.PersonResponse;
import it.russello.contocorrente.entity.Person;
import it.russello.contocorrente.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.russello.contocorrente.application.port.in.PersonUseCases;
import it.russello.contocorrente.application.port.out.AccountLookup;
import it.russello.contocorrente.application.port.out.CurrentPerson;
import it.russello.contocorrente.application.port.out.PasswordHasher;
import it.russello.contocorrente.application.port.out.PersonStore;

@Service
@RequiredArgsConstructor
public class PersonService implements PersonUseCases {
    private final PersonStore personRepository;
    private final PasswordHasher passwordEncoder;
    private final CurrentPerson accountSecurity;
    private final AccountLookup accountClient;


    @PreAuthorize("isAnonymous() or hasRole('admin')")
    @Override
    public PersonResponse create(PersonRequest request) {
        if (personRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "USERNAME_ALREADY_EXISTS", "Username già utilizzato");
        }
        Person person = new Person(request.firstName(), request.lastName(), request.dateOfBirth());
        person.setUsername(request.username());
        person.setPassword(passwordEncoder.encode(request.password()));
        Person savedPerson = personRepository.save(person);
        return PersonResponse.from(savedPerson);
    }

    @PreAuthorize("hasRole('admin')")
    @Transactional(readOnly = true)
    @Override
    public Page<PersonResponse> findAll(Pageable pageable) {
        return personRepository.findAll(pageable)
                .map(PersonResponse::from);
    }

    @PreAuthorize("hasRole('admin')")
    @Override
    public PersonResponse findById(Long id) {
        return PersonResponse.from(requirePerson(id));
    }

    @PreAuthorize("hasAnyRole('admin', 'user')")
    @Override
    public PersonResponse myProfile() {
        Long personId = accountSecurity.currentPersonId();
        return PersonResponse.from(requirePerson(personId));
    }

    @PreAuthorize("hasRole('admin')")
    @Override
    public PersonResponse update(Long id, PersonRequest request) {
        Person person = requirePerson(id);
        person.setFirstName(request.firstName());
        person.setLastName(request.lastName());
        person.setDateOfBirth(request.dateOfBirth());

        Person savedPerson = personRepository.save(person);
        return PersonResponse.from(savedPerson);
    }

    @PreAuthorize("hasRole('admin')")
    @Override
    public void delete(Long id) {
        Person person = requirePerson(id);
        if (accountClient.hasAccounts(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "PERSON_HAS_ACCOUNT", "La persona ha conti associati");
        }

        personRepository.delete(person);
    }

    private Person requirePerson(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PERSON_NOT_FOUND", "Persona non trovata"));
    }

}
