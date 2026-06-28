package com.example.btapi.api.controller;

import com.example.btapi.api.dto.ScheduleDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.model.entity.Schedule;
import com.example.btapi.service.RouteService;
import com.example.btapi.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@CrossOrigin
public class ScheduleController {

    private final ScheduleService service;
    private final RouteService routeService;

    @GetMapping
    public ResponseEntity get() {

        List<Schedule> schedules = service.getSchedules();

        return ResponseEntity.ok(
                schedules.stream()
                        .map(ScheduleDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable Long id) {

        Optional<Schedule> schedule = service.getScheduleById(id);

        if (!schedule.isPresent()) {
            return new ResponseEntity<>("Schedule not found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(ScheduleDTO.create(schedule.get()));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody ScheduleDTO dto) {

        try {

            Schedule schedule = converter(dto);

            schedule = service.save(schedule);

            return new ResponseEntity<>(ScheduleDTO.create(schedule), HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity put(@PathVariable Long id,
                              @RequestBody ScheduleDTO dto) {

        if (!service.getScheduleById(id).isPresent()) {
            return new ResponseEntity<>("Schedule not found", HttpStatus.NOT_FOUND);
        }

        try {

            Schedule schedule = converter(dto);
            schedule.setId(id);

            schedule = service.save(schedule);

            return ResponseEntity.ok(ScheduleDTO.create(schedule));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable Long id) {

        Optional<Schedule> schedule = service.getScheduleById(id);

        if (!schedule.isPresent()) {
            return new ResponseEntity<>("Schedule not found", HttpStatus.NOT_FOUND);
        }

        service.delete(schedule.get());

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/Route/{routeId}")
    public ResponseEntity getByBus(@PathVariable Long routeId) {

        List<Schedule> schedules = service.getSchedulesByRouteId(routeId);

        return ResponseEntity.ok(
                schedules.stream()
                        .map(ScheduleDTO::create)
                        .collect(Collectors.toList())
        );
    }

    private Schedule converter(ScheduleDTO dto) {

        Schedule schedule = new Schedule();

        schedule.setDate(dto.getDate());
        schedule.setDepartureTime(dto.getDepartureTime());
        schedule.setArrivalTime(dto.getArrivalTime());

        if (dto.getRouteId() != null) {

            Optional<Route> Route = routeService.getRouteById(dto.getRouteId());

            if (Route.isPresent()) {
                schedule.setRoute(Route.get());
            } else {
                throw new RegraNegocioException("Route not found.");
            }
        }

        return schedule;
    }
}