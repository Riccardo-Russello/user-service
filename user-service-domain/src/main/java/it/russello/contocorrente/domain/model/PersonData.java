package it.russello.contocorrente.domain.model;

import java.time.LocalDate;

public record PersonData(String firstName, String lastName, LocalDate dateOfBirth) {
}
