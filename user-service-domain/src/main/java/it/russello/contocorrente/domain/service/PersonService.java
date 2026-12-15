package it.russello.contocorrente.domain.service;

import it.russello.contocorrente.domain.model.PageResponse;
import it.russello.contocorrente.domain.model.PersonData;
import it.russello.contocorrente.domain.model.PersonPageQuery;
import it.russello.contocorrente.domain.model.PersonResponse;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.port.in.PersonPort;
import it.russello.contocorrente.domain.port.out.PersonAccountChecker;
import it.russello.contocorrente.domain.port.out.CurrentPerson;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.exception.ApiException.Code;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PersonService implements PersonPort {
    private final PersonStore personRepository;
    private final CurrentPerson currentPerson;
    private final PersonAccountChecker personAccountChecker;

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
        return findById(currentPerson.currentPersonId());
    }

    @Override
    public PersonResponse update(Long id, PersonData data) {
        return personRepository.update(id, data);
    }

    @Override
    public void delete(Long id) {
        findById(id);
        if (personAccountChecker.hasAccounts(id)) {
            throw new ApiException(Code.PERSON_HAS_ACCOUNT, "La persona ha conti associati");
        }
        personRepository.delete(id);
    }


}
