package com.example.pdcourier.controller;

import com.example.pdcourier.dto.request.CreateBoxRequest;
import com.example.pdcourier.dto.request.LoadBoxRequest;
import com.example.pdcourier.dto.response.*;
import com.example.pdcourier.service.BoxService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boxes")
@RequiredArgsConstructor
public class BoxController {

    private final BoxService boxService;

    @PostMapping("/create")
    public ResponseEntity<BoxDetailsResponse> createBox(@Valid @RequestBody CreateBoxRequest request) {
        return ResponseEntity.ok(boxService.createBox(request));
    }

    @PostMapping("/{txref}/items/{itemCode}")
    public ResponseEntity<BoxDetailsResponse> attachItemToBox(
            @PathVariable String txref,
            @PathVariable String itemCode
    ) {
        return ResponseEntity.ok(boxService.attachItemToBox(txref, itemCode));
    }

    @PostMapping("/{txref}/finalize-loading")
    public ResponseEntity<BoxDetailsResponse> finalizeLoading(@PathVariable String txref) {
        return ResponseEntity.ok(boxService.finalizeLoading(txref));
    }

    @GetMapping("/{txref}/items")
    public ResponseEntity<List<ItemResponse>> getLoadedItems(@PathVariable String txref) {
        return ResponseEntity.ok(boxService.getLoadedItems(txref));
    }

    @GetMapping("/available")
    public ResponseEntity<List<BoxDetailsResponse>> getAvailableBoxes() {
        return ResponseEntity.ok(boxService.getAvailableBoxes());
    }

    @GetMapping("/{txref}/battery")
    public ResponseEntity<BatteryResponse> getBatteryLevel(@PathVariable String txref) {
        return ResponseEntity.ok(boxService.getBatteryLevel(txref));
    }
}