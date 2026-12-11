package it.russello.contocorrente.domain.service;

import it.russello.contocorrente.domain.dto.PageResponse;
import it.russello.contocorrente.domain.dto.PersonData;
import it.russello.contocorrente.domain.dto.PersonPageQuery;
import it.russello.contocorrente.domain.dto.PersonResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.application.port.in.PersonUseCases;
import it.russello.contocorrente.domain.application.port.out.AccountLookup;
import it.russello.contocorrente.domain.application.port.out.CurrentPerson;
import it.russello.contocorrente.domain.application.port.out.PersonStore;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PersonService implements PersonUseCases {
    private final PersonStore personRepository;
    private final CurrentPerson accountSecurity;
    private final AccountLookup accountClient;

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
