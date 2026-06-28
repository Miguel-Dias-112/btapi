package com.example.btapi.api.dto;

import com.example.btapi.model.entity.Schedule;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ScheduleDTO {

    private Long id;
    private LocalDate date;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private Long routeId;

    public static ScheduleDTO create(Schedule schedule) {

        ScheduleDTO dto = new ScheduleDTO();

        dto.setId(schedule.getId());
        dto.setDate(schedule.getDate());
        dto.setDepartureTime(schedule.getDepartureTime());
        dto.setArrivalTime(schedule.getArrivalTime());

        if (schedule.getRoute() != null) {
            dto.setRouteId(schedule.getRoute().getId());
        }

        return dto;
    }
}