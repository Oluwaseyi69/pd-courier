package com.example.pdcourier.service;

import com.example.pdcourier.data.model.Item;
import com.example.pdcourier.data.repository.ItemRepository;
import com.example.pdcourier.dto.request.ItemRequest;
import com.example.pdcourier.dto.response.ItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemResponse createItem(ItemRequest request) {
        if (itemRepository.findByCode(request.getCode()).isPresent()) {
            throw new IllegalArgumentException("Item code already exists");
        }

        Item item = new Item(request.getName(), request.getWeight(), request.getCode());
        Item saved = itemRepository.save(item);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getUnassignedItems() {
        return itemRepository.findByBoxIsNull()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ItemResponse toResponse(Item item) {
        return ItemResponse.builder()
                .name(item.getName())
                .weight(item.getWeight())
                .code(item.getCode())
                .boxTxref(item.getBox() != null ? item.getBox().getTxref() : null)
                .build();
    }
}
