package com.example.pdcourier.dto.response;

import com.example.pdcourier.enums.BoxState;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BoxResponse {
    private String txref;
    private double batteryLevel;
    private double weightLimit;
    private double currentLoadWeight;
    private BoxState state;
}
