package com.example.btapi.api.dto;
import com.example.btapi.model.entity.Garage;
import lombok.Data;
import org.modelmapper.ModelMapper;

@Data
public class GarageDTO {
    private Long id;

    private String name;

    private String address;
    public static GarageDTO create(Garage garage) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(garage, GarageDTO.class);
    }
}