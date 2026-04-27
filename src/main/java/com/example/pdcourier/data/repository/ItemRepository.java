package com.example.pdcourier.data.repository;

import com.example.pdcourier.data.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByCode(String code);

    List<Item> findByBox_Txref(String txref);
    List<Item> findByBoxIsNull();


}
