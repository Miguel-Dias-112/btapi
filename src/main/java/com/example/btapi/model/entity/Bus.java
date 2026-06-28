package com.example.btapi.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String plate;

    private String model;

    private Double latitude;
    private Double longitude;

    private Integer capacity;

    @ManyToOne
    private Garage garage;

    @ManyToOne
    private Route route;

    @ManyToOne
    private BusStatus status;

    @ManyToOne
    private  Driver driver;

}