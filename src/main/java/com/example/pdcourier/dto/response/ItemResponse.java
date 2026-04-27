package com.example.pdcourier.dto.response;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ItemResponse {
    private String name;
    private double weight;
    private String code;
    private String boxTxref;

}
