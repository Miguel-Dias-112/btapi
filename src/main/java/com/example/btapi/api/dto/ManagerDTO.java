package com.example.btapi.api.dto;

import com.example.btapi.model.entity.Manager;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagerDTO {
    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String celular;
    private String ProfissionalId;
    public static ManagerDTO create(Manager manager) {
        ModelMapper modelMapper = new ModelMapper();
        ManagerDTO dto = modelMapper.map(manager, ManagerDTO.class);
        return dto;
    }
}