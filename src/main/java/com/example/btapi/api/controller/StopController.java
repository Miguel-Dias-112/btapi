package com.example.btapi.api.controller;

import com.example.btapi.api.dto.StopDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.model.entity.Stop;
import com.example.btapi.service.RouteService;
import com.example.btapi.service.StopService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/stops")
@RequiredArgsConstructor
@CrossOrigin
public class StopController {

    private final StopService service;
    private final RouteService routeService;

    @GetMapping
    public ResponseEntity get() {

        List<Stop> stops = service.getStops();

        return ResponseEntity.ok(
                stops.stream()
                        .map(StopDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable Long id) {

        Optional<Stop> stop = service.getStopById(id);

        if (!stop.isPresent()) {
            return new ResponseEntity("Stop não encontrada", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(stop.map(StopDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody StopDTO dto) {

        try {

            Stop stop = converter(dto);

            stop = service.salvar(stop);
            return new ResponseEntity(stop, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity put(@PathVariable Long id, @RequestBody StopDTO dto) {

        if (!service.getStopById(id).isPresent()) {
            return new ResponseEntity("Stop não encontrada", HttpStatus.NOT_FOUND);
        }

        try {

            Stop stop = converter(dto);

            stop.setId(id);

            stop = service.salvar(stop);

            return ResponseEntity.ok(stop);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable Long id) {

        Optional<Stop> stop = service.getStopById(id);

        if (!stop.isPresent()) {
            return new ResponseEntity("Stop não encontrada", HttpStatus.NOT_FOUND);
        }

        service.excluir(stop.get());

        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }
    @GetMapping("/route/{routeId}")
    public ResponseEntity getByRoute(@PathVariable Long routeId) {
        List<Stop> stops = service.getStopsByRouteId(routeId);
        if (stops.isEmpty()) {
            return new ResponseEntity("Nenhuma stop encontrada para essa rota", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(
                stops.stream()
                        .map(StopDTO::create)
                        .collect(Collectors.toList())
        );
    }
    public Stop converter(StopDTO dto) {
        Stop stop = new Stop();
        stop.setName(dto.getName());
        stop.setLatitude(dto.getLatitude());
        stop.setLongitude(dto.getLongitude());

        if (dto.getRouteId() != null) {
            Optional<Route> route = routeService.getRouteById(dto.getRouteId());
            route.ifPresent(stop::setRoute);
        }

        return stop;
    }
}