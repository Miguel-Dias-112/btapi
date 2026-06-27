package com.example.btapi.api.dto;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ScheduleDTO {

    private LocalDate date;

    private LocalTime departureTime;

    private LocalTime arrivalTime;

    private Long busId;
}