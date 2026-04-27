package com.example.pdcourier.dto.response;

import com.example.pdcourier.enums.BoxState;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class LoadBoxResponse {
    private String txref;
    private BoxState state;
    private double currentLoadWeight;
    private double weightLimit;
    private List<ItemResponse> items;
}
