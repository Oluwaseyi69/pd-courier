package com.example.pdcourier.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ItemRequest {
    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$")
    private String name;

    @Positive
    private double weight;

    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9_]+$")
    private String code;
}
