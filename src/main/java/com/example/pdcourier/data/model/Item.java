package com.example.pdcourier.data.model;

import com.example.pdcourier.enums.BoxState;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Invalid item name")
    @Column(nullable = false)
    private String name;

    @Positive
    @Column(nullable = false)
    private double weight;

    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Invalid item code")
    @Column(nullable = false)
    private String code;

    @ManyToOne
    @JoinColumn(name = "box_id")
    private Box box;

    public Item(String name, double weight, String code) {
        this.name = name;
        this.weight = weight;
        this.code = code;
    }

}