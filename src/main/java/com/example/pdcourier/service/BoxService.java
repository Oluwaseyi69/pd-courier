package com.example.pdcourier.service;

import com.example.pdcourier.data.model.Box;
import com.example.pdcourier.data.model.Item;
import com.example.pdcourier.data.repository.BoxRepository;
import com.example.pdcourier.data.repository.ItemRepository;
import com.example.pdcourier.dto.request.CreateBoxRequest;
import com.example.pdcourier.dto.response.*;
import com.example.pdcourier.enums.BoxState;
import com.example.pdcourier.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoxService {

    private final BoxRepository boxRepository;
    private final ItemRepository itemRepository;

    public BoxDetailsResponse createBox(CreateBoxRequest request) {
        String txref = generateTxref();

        Box box = new Box();
        box.setTxref(txref);
        box.setBatteryLevel(request.getBatteryLevel());
        box.setWeightLimit(500.0);
        box.setState(BoxState.IDLE);

        Box saved = boxRepository.save(box);
        return toBoxResponse(saved);
    }

    @Transactional
    public BoxDetailsResponse attachItemToBox(String txref, String itemCode) {
        System.out.println("txref: " + txref + ", itemCode: " + itemCode);
        Box box = boxRepository.findByTxref(txref)
                .orElseThrow(() -> new BoxNotFoundException("Box not found with txref: " + txref));

        Item item = itemRepository.findByCode(itemCode)
                .orElseThrow(() -> new ItemNotFoundException("Item not found with code: " + itemCode));

        if (item.getBox() != null) {
            throw new IllegalArgumentException("Item is already assigned to a box");
        }

        if (box.getBatteryLevel() < 25.0) {
            throw new BatteryLowException("Box battery is below 25%");
        }

        if (box.getState() == BoxState.DELIVERING
                || box.getState() == BoxState.DELIVERED
                || box.getState() == BoxState.RETURNING) {
            throw new InvalidBoxStateException("Box is not available for loading");
        }

        double totalWeightAfterLoading = box.getCurrentLoadWeight() + item.getWeight();
        if (totalWeightAfterLoading > box.getWeightLimit()) {
            throw new OverweightException("Loading this item exceeds box weight limit of " + box.getWeightLimit() + "g");
        }

        box.setState(BoxState.LOADING);
        box.addItem(item);

        Box saved = boxRepository.save(box);
        return toBoxDetailsResponse(saved);
    }

    @Transactional
    public BoxDetailsResponse finalizeLoading(String txref) {
        Box box = boxRepository.findByTxref(txref)
                .orElseThrow(() -> new BoxNotFoundException("Box not found with txref: " + txref));

        if (box.getState() != BoxState.LOADING) {
            throw new InvalidBoxStateException("Box must be in LOADING state before finalizing");
        }

        box.setState(BoxState.LOADED);
        Box saved = boxRepository.save(box);
        return toBoxResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getLoadedItems(String txref) {
        Box box = boxRepository.findByTxref(txref)
                .orElseThrow(() -> new BoxNotFoundException("Box not found with txref: " + txref));

        return itemRepository.findByBox_Txref(box.getTxref())
                .stream()
                .map(this::toItemResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BoxDetailsResponse> getAvailableBoxes() {
        return boxRepository.findAll()
                .stream()
                .filter(box -> (box.getState() == BoxState.IDLE || box.getState() == BoxState.LOADING))
                .filter(box -> box.getBatteryLevel() >= 25.0)
                .filter(box -> box.getCurrentLoadWeight() < box.getWeightLimit())
                .map(this::toBoxResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BatteryResponse getBatteryLevel(String txref) {
        Box box = boxRepository.findByTxref(txref)
                .orElseThrow(() -> new BoxNotFoundException("Box not found with txref: " + txref));

        return BatteryResponse.builder()
                .txref(box.getTxref())
                .batteryLevel(box.getBatteryLevel())
                .build();
    }

    private String generateTxref() {
        String txref;
        do {
            txref = "BOX-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 16)
                    .toUpperCase();
        } while (boxRepository.findByTxref(txref).isPresent());

        return txref;
    }

    private BoxDetailsResponse toBoxResponse(Box box) {
        return BoxDetailsResponse.builder()
                .txref(box.getTxref())
                .batteryLevel(box.getBatteryLevel())
                .weightLimit(box.getWeightLimit())
                .currentLoadWeight(box.getCurrentLoadWeight())
                .state(box.getState())
                .build();
    }

    private BoxDetailsResponse toBoxDetailsResponse(Box box) {
        return BoxDetailsResponse.builder()
                .txref(box.getTxref())
                .batteryLevel(box.getBatteryLevel())
                .weightLimit(box.getWeightLimit())
                .currentLoadWeight(box.getCurrentLoadWeight())
                .state(box.getState())
                .items(box.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList())
                .build();
    }

    private ItemResponse toItemResponse(Item item) {
        return ItemResponse.builder()
                .name(item.getName())
                .weight(item.getWeight())
                .code(item.getCode())
                .boxTxref(item.getBox() != null ? item.getBox().getTxref() : null)
                .build();
    }
}