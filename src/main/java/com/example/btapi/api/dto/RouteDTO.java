package com.example.btapi.api.dto;
import lombok.Data;

@Data
public class RouteDTO {

    private String name;

    private String origin;

    private String destination;

    private Double distanceKm;

    private Integer estimatedTimeMinutes;

    private Double originLatitude;
    private Double originLongitude;

    private Double destinationLatitude;
    private Double destinationLongitude;
}