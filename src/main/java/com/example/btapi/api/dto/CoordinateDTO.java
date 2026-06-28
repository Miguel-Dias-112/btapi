package com.example.btapi.api.dto;

import com.example.btapi.model.entity.Coordinate;
import lombok.Data;
import org.modelmapper.ModelMapper;
@Data
public class CoordinateDTO {
    private Long id;


    private Double latitude;

    private Double longitude;

    private Long routeId;

    public static CoordinateDTO create(Coordinate coordinate) {

        ModelMapper modelMapper = new ModelMapper();

        CoordinateDTO dto = modelMapper.map(coordinate, CoordinateDTO.class);

        if (coordinate.getRoute() != null) {
            dto.setRouteId(coordinate.getRoute().getId());
        }

        return dto;
    }
}
