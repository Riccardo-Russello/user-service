package it.russello.contocorrente.domain.dto;

import java.time.LocalDate;

public record PersonData(String firstName, String lastName, LocalDate dateOfBirth) {
}
