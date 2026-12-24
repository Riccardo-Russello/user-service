package it.russello.contocorrente.persistence;

import it.russello.contocorrente.adapter.entity.Person;
import it.russello.contocorrente.adapter.entity.Role;
import it.russello.contocorrente.adapter.persistence.JpaPersonStore;
import it.russello.contocorrente.adapter.repository.PersonRepository;
import it.russello.contocorrente.domain.exception.ApiException;
import it.russello.contocorrente.domain.model.*;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.*;
import org.springframework.test.util.ReflectionTestUtils;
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
class JpaPersonStoreTest {
    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 15);

    @Mock
    private PersonRepository personRepository;
    @InjectMocks
    private JpaPersonStore store;

    private static Person person(Long id) {
        Person person = new Person("Mario", "Rossi", BIRTH_DATE);
        ReflectionTestUtils.setField(person, "id", id);
        return person;
    }

    @Test
    void createStoresHashedPasswordAndDefaultRole() {
        when(personRepository.save(any(Person.class))).thenReturn(person(1L));
        var data = new PersonData("Mario", "Rossi", BIRTH_DATE);
        var response = store.create(data, "mario.rossi", "encoded-password");
        assertEquals(new PersonResponse(1L, "Mario", "Rossi", BIRTH_DATE), response);
        ArgumentCaptor<Person> captor = ArgumentCaptor.forClass(Person.class);
        verify(personRepository).save(captor.capture());
        Person submitted = captor.getValue();
        assertNull(submitted.getId());
        assertEquals("Mario", submitted.getFirstName());
        assertEquals("Rossi", submitted.getLastName());
        assertEquals(BIRTH_DATE, submitted.getDateOfBirth());
        assertEquals("mario.rossi", submitted.getUsername());
        assertEquals("encoded-password", submitted.getPassword());
        assertEquals(Role.user, submitted.getRole());
    }

    @Test
    void createPreservesLongNamesAndBirthDate() {
        var data = new PersonData("a".repeat(30), "b".repeat(30), LocalDate.now());
        when(personRepository.save(any(Person.class))).thenAnswer(call -> call.getArgument(0));
        var result = store.create(data, "more30.char", "encoded-password");
        assertEquals(new PersonResponse(null, data.firstName(), data.lastName(), data.dateOfBirth()), result);
    }

    @Test
    void findAll() {
        Person first = person(1L);
        Person second = new Person("Anna", "Bianchi", LocalDate.of(1985, 1, 10));
        ReflectionTestUtils.setField(second, "id", 2L);
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id"));
        when(personRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(first, second), pageable, 2));
        var query = new PersonPageQuery(0, 10,
                List.of(new PersonPageQuery.Order("id", true, false)));
        PageResponse<PersonResponse> responses = store.findAll(query);
        assertEquals(List.of(
                new PersonResponse(1L, "Mario", "Rossi", BIRTH_DATE),
                new PersonResponse(2L, "Anna", "Bianchi", LocalDate.of(1985, 1, 10))
        ), responses.content());
        assertEquals(0, responses.page());
        assertEquals(10, responses.size());
        assertEquals(2L, responses.totalElements());
        assertEquals(1, responses.totalPages());
        verify(personRepository).findAll(pageable);
    }

    @Test
    void findAllReturnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id"));
        when(personRepository.findAll(pageable)).thenReturn(Page.empty(pageable));
        var query = new PersonPageQuery(0, 10,
                List.of(new PersonPageQuery.Order("id", true, false)));
        PageResponse<PersonResponse> responses = store.findAll(query);
        assertTrue(responses.content().isEmpty());
        assertEquals(0L, responses.totalElements());
        assertEquals(0, responses.totalPages());
        verify(personRepository).findAll(pageable);
    }

    @Test
    void findByIdReturnsPerson() {
        Person existing = person(1L);
        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        PersonResponse response = store.findById(1L).orElseThrow();

        assertEquals(new PersonResponse(1L, "Mario", "Rossi", BIRTH_DATE), response);
        verify(personRepository).findById(1L);
    }

    @Test
    void updateExistingPerson() {
        Person existing = person(1L);
        PersonData request = new PersonData("Luigi", "Verdi", LocalDate.of(1988, 3, 20));
        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(personRepository.save(existing)).thenReturn(existing);
        PersonResponse response = store.update(1L, request);
        assertEquals(new PersonResponse(1L, "Luigi", "Verdi", LocalDate.of(1988, 3, 20)), response);
        assertEquals("Luigi", existing.getFirstName());
        assertEquals("Verdi", existing.getLastName());
        assertEquals(request.dateOfBirth(), existing.getDateOfBirth());
        verify(personRepository).save(existing);
    }

    @Test
    void updateMissingPerson() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());
        ApiException exception = assertThrows(ApiException.class, () -> store.update(1L, new PersonData("Mario", "Rossi", BIRTH_DATE)));
        assertEquals(ApiException.Code.PERSON_NOT_FOUND, exception.getCode());
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void updateMustNotChangeCredentials() {
        Person existing = person(1L);
        existing.setUsername("mario.rossi");
        existing.setPassword("encoded-password");
        existing.setRole(Role.admin);
        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(personRepository.save(existing)).thenReturn(existing);
        store.update(1L, new PersonData("Anna", "Verdi", LocalDate.of(1995, 2, 10)));
        assertEquals("mario.rossi", existing.getUsername());
        assertEquals("encoded-password", existing.getPassword());
        assertEquals(Role.admin, existing.getRole());
    }

    @Test
    void deleteFlushesAfterRemoval() {
        store.delete(1L);
        var order = inOrder(personRepository);
        order.verify(personRepository).deleteById(1L);
        order.verify(personRepository).flush();
    }
}
