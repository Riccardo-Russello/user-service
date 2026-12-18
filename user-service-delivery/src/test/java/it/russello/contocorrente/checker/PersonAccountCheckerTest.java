package it.russello.contocorrente.checker;

import it.russello.contocorrente.domain.checker.PersonAccountChecker;
import it.russello.contocorrente.domain.model.PageResponse;
import it.russello.contocorrente.domain.port.out.AccountQueryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonAccountCheckerTest {
    @Mock
    private AccountQueryPort accounts;
    @InjectMocks
    private PersonAccountChecker checker;

    @Test
    void zeroTotalMeansNoAccounts() {
        when(accounts.findByPersonId(10L)).thenReturn(new PageResponse<>(List.of(), 0, 1, 0L, 0));
        assertFalse(checker.hasAccounts(10L));
    }

    @Test
    void positiveTotalCountsEvenWhenCurrentPageIsEmpty() {
        when(accounts.findByPersonId(10L)).thenReturn(new PageResponse<>(List.of(), 2, 1, 2L, 2));
        assertTrue(checker.hasAccounts(10L));
    }
}
