package com.example.btapi.api.dto;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CredenciaisDTO {
    private Long id;
    private String login;
    private String password;
}