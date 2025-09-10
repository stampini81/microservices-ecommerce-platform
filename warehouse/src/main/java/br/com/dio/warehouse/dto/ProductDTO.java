package br.com.dio.warehouse.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductDTO(
        Long id,
        @NotBlank String name,
        @Size(max = 255) String description,
        @NotNull @Positive BigDecimal price,
        @NotNull @PositiveOrZero Integer quantity) {
}
