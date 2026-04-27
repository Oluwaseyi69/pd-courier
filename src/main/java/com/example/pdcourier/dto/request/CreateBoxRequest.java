package com.example.pdcourier.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateBoxRequest {
    @Min(0)
    @Max(100)
    private double batteryLevel;
}
