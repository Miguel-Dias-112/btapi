package com.example.btapi.api.dto;

import com.example.btapi.model.entity.Stop;
import lombok.Data;
import org.modelmapper.ModelMapper;

@Data
public class StopDTO {
    private Long id;
    private String name;

    private Double latitude;

    private Double longitude;

    private Long routeId;

    public static StopDTO create(Stop stop) {

        ModelMapper modelMapper = new ModelMapper();

        StopDTO dto = modelMapper.map(stop, StopDTO.class);

        if (stop.getRoute() != null) {
            dto.setRouteId(stop.getRoute().getId());
        }

        return dto;
    }
}