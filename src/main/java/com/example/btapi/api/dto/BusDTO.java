// package com.example.btapi.model.dto;
// import lombok.AllArgsConstructor;
// import lombok.Data;
// import lombok.NoArgsConstructor;
// import com.org.modelmapper.ModelMapper;
// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// public class BusDTO {

//     private Long id;
//     private Integer matricula;
//     private String nome;
//     private String cpf;
//     private String email;
//     private String celular;
//     private Long idCurso;

//     public static BusDTO create(Bus bus) {
//         ModelMapper modelMapper = new ModelMapper();
//         BusDTO dto = modelMapper.map(bus, BusDTO.class);
//         return dto;
//     }

// }