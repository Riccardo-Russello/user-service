package it.russello.contocorrente.domain.model;


import java.time.LocalDate;

public record PersonResponse(Long id, String firstName, String lastName, LocalDate dateOfBirth) {

}
