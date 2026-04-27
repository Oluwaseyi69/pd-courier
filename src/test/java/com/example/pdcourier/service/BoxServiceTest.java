package com.example.pdcourier.service;

import com.example.pdcourier.data.model.Box;
import com.example.pdcourier.data.model.Item;
import com.example.pdcourier.data.repository.BoxRepository;
import com.example.pdcourier.data.repository.ItemRepository;
import com.example.pdcourier.dto.request.CreateBoxRequest;
import com.example.pdcourier.dto.response.BatteryResponse;
import com.example.pdcourier.dto.response.BoxDetailsResponse;
import com.example.pdcourier.dto.response.BoxResponse;
import com.example.pdcourier.dto.response.ItemResponse;
import com.example.pdcourier.enums.BoxState;
import com.example.pdcourier.exception.BatteryLowException;
import com.example.pdcourier.exception.InvalidBoxStateException;
import com.example.pdcourier.exception.OverweightException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoxServiceTest {

    @Mock
    private BoxRepository boxRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private BoxService boxService;

    private Box idleBox;
    private Box lowBatteryBox;
    private Item item1;
    private Item item2;

    @BeforeEach
    void setUp() {
        idleBox = new Box("BOX-123", 90.0);
        idleBox.setState(BoxState.IDLE);

        lowBatteryBox = new Box("BOX-LOW", 20.0);
        lowBatteryBox.setState(BoxState.IDLE);

        item1 = new Item("item-1", 100.0, "ITEM_1");
        item2 = new Item("item-2", 150.0, "ITEM_2");
    }

    @Test
    void createBox_shouldGenerateTxrefAndSaveBox() {
        CreateBoxRequest request = new CreateBoxRequest();
        request.setBatteryLevel(80.0);

        when(boxRepository.findByTxref(anyString())).thenReturn(Optional.empty());
        when(boxRepository.save(any(Box.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BoxDetailsResponse response = boxService.createBox(request);

        assertThat(response.getTxref()).startsWith("BOX-");
        assertThat(response.getTxref().length()).isLessThanOrEqualTo(20);
        assertThat(response.getBatteryLevel()).isEqualTo(80.0);
        assertThat(response.getWeightLimit()).isEqualTo(500.0);
        assertThat(response.getCurrentLoadWeight()).isZero();
        assertThat(response.getState()).isEqualTo(BoxState.IDLE);

        verify(boxRepository).save(any(Box.class));
    }

//    @Test
//    void attachItemToBox_shouldAttachItemSuccessfully() {
//        when(boxRepository.findByTxref("BOX-123")).thenReturn(Optional.of(idleBox));
//        when(itemRepository.findByCode("ITEM_1")).thenReturn(Optional.of(item1));
//        when(boxRepository.save(any(Box.class))).thenAnswer(invocation -> invocation.getArgument(0));
//        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));
//
//        BoxDetailsResponse response = boxService.attachItemToBox("BOX-123", "ITEM_1");
//
//        assertThat(response.getTxref()).isEqualTo("BOX-123");
//        assertThat(response.getState()).isEqualTo(BoxState.LOADING);
//        assertThat(response.getCurrentLoadWeight()).isEqualTo(100.0);
//        assertEquals(1, response.getItems().size());
//        assertThat(response.getItems().get(0).getCode()).isEqualTo("ITEM_1");
//        assertThat(response.getItems().get(0).getBoxTxref()).isEqualTo("BOX-123");
//
//        verify(boxRepository).save(any(Box.class));
//    }

    @Test
    void attachItemToBox_shouldRejectLowBatteryBox() {
        when(boxRepository.findByTxref("BOX-LOW")).thenReturn(Optional.of(lowBatteryBox));
        when(itemRepository.findByCode("ITEM_1")).thenReturn(Optional.of(item1));

        assertThrows(BatteryLowException.class,
                () -> boxService.attachItemToBox("BOX-LOW", "ITEM_1"));

        verify(boxRepository, never()).save(any(Box.class));
    }

    @Test
    void attachItemToBox_shouldRejectOverweightLoading() {
        Box heavyBox = new Box("BOX-HEAVY", 80.0);
        heavyBox.setState(BoxState.IDLE);
        heavyBox.addItem(new Item("existing", 450.0, "EXIST_1"));

        when(boxRepository.findByTxref("BOX-HEAVY")).thenReturn(Optional.of(heavyBox));
        when(itemRepository.findByCode("ITEM_2")).thenReturn(Optional.of(item2));

        assertThrows(OverweightException.class,
                () -> boxService.attachItemToBox("BOX-HEAVY", "ITEM_2"));

        verify(boxRepository, never()).save(any(Box.class));
    }

    @Test
    void attachItemToBox_shouldRejectWhenBoxIsNotAvailableForLoading() {
        Box deliveredBox = new Box("BOX-DONE", 90.0);
        deliveredBox.setState(BoxState.DELIVERED);

        when(boxRepository.findByTxref("BOX-DONE")).thenReturn(Optional.of(deliveredBox));
        when(itemRepository.findByCode("ITEM_1")).thenReturn(Optional.of(item1));

        assertThrows(InvalidBoxStateException.class,
                () -> boxService.attachItemToBox("BOX-DONE", "ITEM_1"));

//        verify(boxRepository, never()).save(any(Box.class));
    }

    @Test
    void finalizeLoading_shouldMoveBoxToLoaded() {
        Box loadingBox = new Box("BOX-LOADING", 90.0);
        loadingBox.setState(BoxState.LOADING);

        when(boxRepository.findByTxref("BOX-LOADING")).thenReturn(Optional.of(loadingBox));
        when(boxRepository.save(any(Box.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BoxDetailsResponse response = boxService.finalizeLoading("BOX-LOADING");

        assertThat(response.getTxref()).isEqualTo("BOX-LOADING");
        assertThat(response.getState()).isEqualTo(BoxState.LOADED);

        verify(boxRepository).save(any(Box.class));
    }

    @Test
    void finalizeLoading_shouldRejectIfNotInLoadingState() {
        when(boxRepository.findByTxref("BOX-123")).thenReturn(Optional.of(idleBox));

        assertThrows(InvalidBoxStateException.class,
                () -> boxService.finalizeLoading("BOX-123"));

        verify(boxRepository, never()).save(any(Box.class));
    }

    @Test
    void getLoadedItems_shouldReturnItemsForBox() {
        when(boxRepository.findByTxref("BOX-123")).thenReturn(Optional.of(idleBox));
        when(itemRepository.findByBox_Txref("BOX-123")).thenReturn(List.of(item1, item2));

        List<ItemResponse> items = boxService.getLoadedItems("BOX-123");

        assertThat(items.get(0).getCode()).isEqualTo("ITEM_1");
        assertThat(items.get(1).getCode()).isEqualTo("ITEM_2");
        assertEquals(2, items.size());

    }

    @Test
    void getAvailableBoxes_shouldReturnOnlyEligibleBoxes() {
        Box goodBox = new Box("BOX-GOOD", 80.0);
        goodBox.setState(BoxState.IDLE);

        Box badBatteryBox = new Box("BOX-BAD-BATTERY", 20.0);
        badBatteryBox.setState(BoxState.IDLE);

        Box loadedBox = new Box("BOX-LOADED", 80.0);
        loadedBox.setState(BoxState.LOADED);

        when(boxRepository.findAll()).thenReturn(List.of(goodBox, badBatteryBox, loadedBox));

        List<BoxDetailsResponse> availableBoxes = boxService.getAvailableBoxes();

        assertEquals(1, availableBoxes.size());
        assertThat(availableBoxes.get(0).getTxref()).isEqualTo("BOX-GOOD");
        assertThat(availableBoxes.get(0).getState()).isEqualTo(BoxState.IDLE);
    }

    @Test
    void getBatteryLevel_shouldReturnBatteryCapacity() {
        when(boxRepository.findByTxref("BOX-123")).thenReturn(Optional.of(idleBox));

        BatteryResponse response = boxService.getBatteryLevel("BOX-123");

        assertThat(response.getTxref()).isEqualTo("BOX-123");
        assertThat(response.getBatteryLevel()).isEqualTo(90.0);
    }
}