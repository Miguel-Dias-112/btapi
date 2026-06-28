package com.example.btapi.api.dto;

import com.example.btapi.model.entity.BusStatus;
import lombok.Data;
import org.modelmapper.ModelMapper;

@Data
public class BusStatusDTO {
    private Long id;
    private String description;

    public static BusStatusDTO create(BusStatus status) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(status, BusStatusDTO.class);
    }
}