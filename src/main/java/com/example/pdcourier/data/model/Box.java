package com.example.pdcourier.data.model;

import com.example.pdcourier.enums.BoxState;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "boxes")

public class Box {


    public Box(String txref, double batteryLevel) {
        this.txref = txref;
        this.batteryLevel = batteryLevel;
    }
    public void addItem(Item item) {
        this.items.add(item);
        item.setBox(this);
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String txref;

    @Column(nullable = false)
    private double weightLimit = 500.0;

    @Column(nullable = false)
    @Min(value = 0)
    @Max(value = 100)
    private double batteryLevel;

    @Enumerated(EnumType.STRING)
    private BoxState state = BoxState.IDLE;

    @OneToMany(mappedBy = "box", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Item> items = new ArrayList<>();

    public double getCurrentLoadWeight() {
        return items.stream().mapToDouble(Item::getWeight).sum();
    }


}
