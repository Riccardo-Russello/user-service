package it.russello.contocorrente.domain.port.out;

import it.russello.contocorrente.domain.model.AccountSummary;
import it.russello.contocorrente.domain.model.PageResponse;

public interface AccountQueryPort {
    PageResponse<AccountSummary> findByPersonId(Long id);
}
