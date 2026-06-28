package com.example.btapi.api.dto;

import com.example.btapi.model.entity.Driver;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverDTO {

    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String celular;
    private String cnh;

    public static DriverDTO create(Driver driver) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(driver, DriverDTO.class);
    }
}