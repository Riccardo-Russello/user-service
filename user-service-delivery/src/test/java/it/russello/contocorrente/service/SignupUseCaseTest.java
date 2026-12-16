package it.russello.contocorrente.service;

import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.model.PersonData;
import it.russello.contocorrente.domain.model.PersonResponse;
import it.russello.contocorrente.domain.port.out.PasswordHasher;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.usecase.SignupUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SignupUseCaseTest {
    private static final PersonData DATA = new PersonData("Mario", "Rossi", LocalDate.of(1990, 5, 15));

    @Mock
    private PersonStore store;
    @Mock
    private PasswordHasher hasher;
    @InjectMocks
    private SignupUseCase signup;

    @Test
    void signupStoresEncodedPassword() {
        var person = new PersonResponse(1L, "Mario", "Rossi", DATA.dateOfBirth());
        when(hasher.encode("passwmario")).thenReturn("encoded-password");
        when(store.create(DATA, "mario.rossi", "encoded-password")).thenReturn(person);

        assertEquals(person, signup.signup(DATA, "mario.rossi", "passwmario"));
        verify(store).existsByUsername("mario.rossi");
    }

    @Test
    void duplicateUsernameStopsBeforeHashingAndSaving() {
        when(store.existsByUsername("mario.rossi")).thenReturn(true);
        var error = assertThrows(ApiException.class,
                () -> signup.signup(DATA, "mario.rossi", "passwmario"));
        assertEquals(ApiException.Code.USERNAME_ALREADY_EXISTS, error.getCode());
        verifyNoInteractions(hasher);
        verify(store, never()).create(any(), any(), any());
    }
}
