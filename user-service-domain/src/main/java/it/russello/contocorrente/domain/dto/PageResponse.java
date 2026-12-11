package it.russello.contocorrente.domain.dto;

import java.util.List;

public record PageResponse<T>(List<T> content, int page, int size, Long totalElements, int totalPages) {
}
