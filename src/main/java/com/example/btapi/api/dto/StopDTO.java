package com.example.btapi.api.dto;


import lombok.Data;

@Data
public class StopDTO {

    private String name;

    private Double latitude;

    private Double longitude;

    private Long routeId;
}