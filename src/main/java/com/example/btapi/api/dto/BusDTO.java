package com.example.btapi.model.dto;

import com.example.btapi.model.entity.Bus;
import lombok.Data;
import org.modelmapper.ModelMapper;

@Data
public class BusDTO {

    private String plate;

    private String model;

    private Integer capacity;

    private Long garageId;

    private Long routeId;

    private Long statusId;

    public static BusDTO create(Bus bus) {

        ModelMapper modelMapper = new ModelMapper();

        BusDTO dto = modelMapper.map(bus, BusDTO.class);

        if (bus.getGarage() != null)
            dto.setGarageId(bus.getGarage().getId());

        if (bus.getRoute() != null)
            dto.setRouteId(bus.getRoute().getId());

        if (bus.getStatus() != null)
            dto.setStatusId(bus.getStatus().getId());

        return dto;
    }
}
