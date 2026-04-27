package com.example.pdcourier.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BatteryResponse {
    private String txref;
    private double batteryLevel;
}
