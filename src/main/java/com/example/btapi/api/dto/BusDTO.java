package com.example.btapi.model.dto;

import lombok.Data;

@Data
public class BusDTO {

    private String plate;

    private String model;

    private Integer capacity;

    private Long garageId;

    private Long routeId;

    private Long statusId;
}