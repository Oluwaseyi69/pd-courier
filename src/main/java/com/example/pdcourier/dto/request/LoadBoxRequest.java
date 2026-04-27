package com.example.pdcourier.dto.request;

import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

@Data
public class LoadBoxRequest {
    @Valid
    private List<ItemRequest> items;
}
