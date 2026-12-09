package it.russello.contocorrente.service;

import it.russello.contocorrente.dto.PageResponse;
import it.russello.contocorrente.dto.PersonData;
import it.russello.contocorrente.dto.PersonPageQuery;
import it.russello.contocorrente.dto.PersonResponse;
import it.russello.contocorrente.exception.ApiException;
import it.russello.contocorrente.application.port.in.PersonUseCases;
import it.russello.contocorrente.application.port.out.AccountLookup;
import it.russello.contocorrente.application.port.out.CurrentPerson;
import it.russello.contocorrente.application.port.out.PasswordHasher;
import it.russello.contocorrente.application.port.out.PersonStore;
import it.russello.contocorrente.exception.ApiException.Code;


public class PersonService implements PersonUseCases {
    private final PersonStore personRepository;
    private final PasswordHasher passwordEncoder;
    private final CurrentPerson accountSecurity;
    private final AccountLookup accountClient;

    public PersonService(PersonStore personRepository, PasswordHasher passwordEncoder,
                         CurrentPerson accountSecurity, AccountLookup accountClient) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountSecurity = accountSecurity;
        this.accountClient = accountClient;
    }


    @Override
    public PersonResponse create(PersonData data, String username, String password) {
        if (personRepository.existsByUsername(username)) {
            throw new ApiException(ApiException.Code.USERNAME_ALREADY_EXISTS, "Username già utilizzato");
        }
        return personRepository.create(data, username, passwordEncoder.encode(password));
    }

    @Override
    public PageResponse<PersonResponse> findAll(PersonPageQuery query) {
        return personRepository.findAll(query);
    }

    @Override
    public PersonResponse findById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ApiException(ApiException.Code.PERSON_NOT_FOUND, "Persona non trovata"));
    }

    @Override
    public PersonResponse myProfile() {
        return findById(accountSecurity.currentPersonId());
    }

    @Override
    public PersonResponse update(Long id, PersonData data) {
        return personRepository.update(id, data);
    }

    @Override
    public void delete(Long id) {
        findById(id);
        if (accountClient.hasAccounts(id)) {
            throw new ApiException(Code.PERSON_HAS_ACCOUNT, "La persona ha conti associati");
        }
        personRepository.delete(id);
    }


}
