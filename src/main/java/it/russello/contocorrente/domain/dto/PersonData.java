package it.russello.contocorrente.dto;

import java.time.LocalDate;

public record PersonData(String firstName, String lastName, LocalDate dateOfBirth) {
}
