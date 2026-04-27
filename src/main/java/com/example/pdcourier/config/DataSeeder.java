package com.example.pdcourier.config;

import com.example.pdcourier.data.model.Box;
import com.example.pdcourier.data.model.Item;
import com.example.pdcourier.data.repository.BoxRepository;
import com.example.pdcourier.data.repository.ItemRepository;
import com.example.pdcourier.enums.BoxState;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor

public class DataSeeder {
    private final BoxRepository boxRepository;
    private final ItemRepository itemRepository;
    @Bean
    CommandLineRunner seedDatabase() {
        return args -> {
            if (boxRepository.count() == 0) {

                Box box1 = new Box("BOX001", 80.0);
                box1.setState(BoxState.IDLE);

                Box box2 = new Box("BOX002", 20.0);
                box2.setState(BoxState.IDLE);

                Box box3 = new Box("BOX003", 60.0);
                box3.setState(BoxState.LOADED);

                Item item1 = new Item("item-1", 100.0, "ITEM_1");
                Item item2 = new Item("item-2", 150.0, "ITEM_2");

                Item item3 = new Item("item-3", 120.0, "ITEM_3");
                Item item4 = new Item("item-4", 130.0, "ITEM_4");

                box3.addItem(item3);
                box3.addItem(item4);
                box3.setState(BoxState.LOADED);

                boxRepository.save(box1);
                boxRepository.save(box2);
                itemRepository.save(item1);
                itemRepository.save(item2);
                boxRepository.save(box3);
            }
        };
    }
}
