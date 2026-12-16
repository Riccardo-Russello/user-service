package it.russello.contocorrente.service;

import it.russello.contocorrente.domain.checker.PersonAccountChecker;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.model.*;
import it.russello.contocorrente.domain.port.out.CurrentPerson;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.service.PersonService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {
    private static final PersonResponse PERSON =
            new PersonResponse(1L, "Mario", "Rossi", LocalDate.of(1990, 5, 15));

    @Mock
    private PersonStore store;
    @Mock
    private CurrentPerson currentPerson;
    @Mock
    private PersonAccountChecker checker;
    @InjectMocks
    private PersonService service;

    @Test
    void findAllReturnsRequestedPage() {
        var query = new PersonPageQuery(0, 10, List.of());
        var page = new PageResponse<>(List.of(PERSON), 0, 10, 1L, 1);
        when(store.findAll(query)).thenReturn(page);
        assertEquals(page, service.findAll(query));
    }

    @Test
    void myProfileLoadsAuthenticatedPerson() {
        when(currentPerson.currentPersonId()).thenReturn(1L);
        when(store.findById(1L)).thenReturn(Optional.of(PERSON));
        assertEquals(PERSON, service.myProfile());
    }

    @Test
    void findByIdMissingPerson() {
        when(store.findById(1L)).thenReturn(Optional.empty());
        var error = assertThrows(ApiException.class, () -> service.findById(1L));
        assertEquals(ApiException.Code.PERSON_NOT_FOUND, error.getCode());
    }

    @Test
    void updateSkipsAccountCheck() {
        var data = new PersonData("Mario", "Rossi", PERSON.dateOfBirth());
        when(store.update(1L, data)).thenReturn(PERSON);
        assertEquals(PERSON, service.update(1L, data));
        verifyNoInteractions(checker);
    }

    @Test
    void deleteChecksPersonAndAccountsBeforeRemoval() {
        when(store.findById(1L)).thenReturn(Optional.of(PERSON));
        when(checker.hasAccounts(1L)).thenReturn(false);

        service.delete(1L);

        var order = inOrder(store, checker);
        order.verify(store).findById(1L);
        order.verify(checker).hasAccounts(1L);
        order.verify(store).delete(1L);
    }

    @Test
    void deleteRejectsPersonWithAccounts() {
        when(store.findById(1L)).thenReturn(Optional.of(PERSON));
        when(checker.hasAccounts(1L)).thenReturn(true);
        var error = assertThrows(ApiException.class, () -> service.delete(1L));
        assertEquals(ApiException.Code.PERSON_HAS_ACCOUNT, error.getCode());
        verify(store, never()).delete(anyLong());
    }

    @Test
    void deleteMissingPersonSkipsAccountCheck() {
        when(store.findById(1L)).thenReturn(Optional.empty());
        var error = assertThrows(ApiException.class, () -> service.delete(1L));
        assertEquals(ApiException.Code.PERSON_NOT_FOUND, error.getCode());
        verifyNoInteractions(checker);
        verify(store, never()).delete(anyLong());
    }

    @Test
    void deleteStopsWhenAccountServiceIsUnavailable() {
        when(store.findById(1L)).thenReturn(Optional.of(PERSON));
        when(checker.hasAccounts(1L)).thenThrow(
                new ApiException(ApiException.Code.UPSTREAM_UNAVAILABLE, "Servizio remoto non disponibile"));
        var error = assertThrows(ApiException.class, () -> service.delete(1L));
        assertEquals(ApiException.Code.UPSTREAM_UNAVAILABLE, error.getCode());
        verify(store, never()).delete(anyLong());
    }
}
