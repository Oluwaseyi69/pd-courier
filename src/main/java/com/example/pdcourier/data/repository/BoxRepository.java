package com.example.pdcourier.data.repository;

import com.example.pdcourier.data.model.Box;
import com.example.pdcourier.enums.BoxState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoxRepository extends JpaRepository<Box, Long> {
    Optional<Box> findByTxref(String txref);

    List<Box> findByStateAndBatteryLevelGreaterThanEqual(
            BoxState state, double batteryLevel
    );
}
