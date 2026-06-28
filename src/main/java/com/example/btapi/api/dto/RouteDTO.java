package com.example.btapi.api.dto;
import com.example.btapi.model.entity.Route;
import lombok.Data;
import org.modelmapper.ModelMapper;

@Data
public class RouteDTO {
    private Long id;
    private String name;

    private String origin;

    private String destination;

    private Double distanceKm;

    private Integer estimatedTimeMinutes;

    private Double originLatitude;
    private Double originLongitude;

    private Double destinationLatitude;
    private Double destinationLongitude;
    public static RouteDTO create(Route route) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(route, RouteDTO.class);
    }
}