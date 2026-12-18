package it.russello.contocorrente.domain.checker;

import it.russello.contocorrente.domain.port.out.AccountQueryPort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PersonAccountChecker {
    private final AccountQueryPort accountQueryPort;

    public boolean hasAccounts(Long personId) {
        var accounts = accountQueryPort.findByPersonId(personId);
        return accounts.totalElements() > 0;
    }
}
