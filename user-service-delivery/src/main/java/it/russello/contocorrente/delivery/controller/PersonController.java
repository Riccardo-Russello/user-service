package it.russello.contocorrente.delivery.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.russello.contocorrente.domain.dto.PageResponse;
import it.russello.contocorrente.domain.dto.PersonPageQuery;
import it.russello.contocorrente.delivery.dto.PersonRequest;
import it.russello.contocorrente.domain.dto.PersonResponse;
import it.russello.contocorrente.domain.application.port.in.PersonUseCases;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Persone", description = "Gestione delle persone")
@RestController
@RequestMapping("/api/person")
@RequiredArgsConstructor
public class PersonController {
    private final PersonUseCases personService;

    @Operation(summary = "Elenca le persone con paginazione")
    @GetMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<PageResponse<PersonResponse>> findAll(
            @ParameterObject
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        var orders = pageable.getSort().stream()
                .map(order -> new PersonPageQuery.Order(
                        order.getProperty(), order.isAscending(), order.isIgnoreCase()))
                .toList();
        var query = new PersonPageQuery(pageable.getPageNumber(), pageable.getPageSize(), orders);
        return ResponseEntity.ok(personService.findAll(query));
    }

    @Operation(summary = "Cerca una persona per ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<PersonResponse> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(personService.findById(id));
    }

    @Operation(summary = "Restituisce il profilo dell'utente autenticato")
    @GetMapping("/my_profile")
    @PreAuthorize("hasAnyRole('admin', 'user')")
    public ResponseEntity<PersonResponse> myProfile() {
        return ResponseEntity.status(HttpStatus.OK).body(personService.myProfile());
    }

    @Operation(summary = "Aggiorna una persona")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<PersonResponse> update(@PathVariable("id") Long id,
                                                 @Validated(PersonRequest.Update.class) @RequestBody PersonRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(personService.update(id, request.toData()));
    }

    @Operation(summary = "Elimina una persona")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        personService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
