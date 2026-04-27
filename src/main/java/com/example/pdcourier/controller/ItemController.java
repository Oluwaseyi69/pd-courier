package com.example.pdcourier.controller;

import com.example.pdcourier.dto.request.ItemRequest;
import com.example.pdcourier.dto.response.ItemResponse;
import com.example.pdcourier.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @PostMapping
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody ItemRequest request) {
        return ResponseEntity.ok(itemService.createItem(request));
    }

    @GetMapping("/unassigned")
    public ResponseEntity<List<ItemResponse>> getUnassignedItems() {
        return ResponseEntity.ok(itemService.getUnassignedItems());
    }
}
