package com.example.btapi.api.dto;

import com.example.btapi.model.entity.Usr;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;
    private String login;
    private String password;
    private String passwordRepeat;
    private String cpf;
    private boolean admin;

    public static UserDTO create(Usr usr) {
        ModelMapper modelMapper = new ModelMapper();
        UserDTO dto = modelMapper.map(usr, UserDTO.class);
        return dto;
    }
}