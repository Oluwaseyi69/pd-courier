package com.example.pdcourier.dto.response;

import com.example.pdcourier.enums.BoxState;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BoxDetailsResponse {
    private String txref;
    private double batteryLevel;
    private double weightLimit;
    private double currentLoadWeight;
    private BoxState state;
    private List<ItemResponse> items;
//    private int hasSize;
}
