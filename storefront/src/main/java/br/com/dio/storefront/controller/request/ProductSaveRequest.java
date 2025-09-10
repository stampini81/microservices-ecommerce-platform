package br.com.dio.storefront.controller.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ProductSaveRequest(
        @JsonProperty("id") @NotNull UUID id,
        @JsonProperty("name") @NotBlank String name) {
}
