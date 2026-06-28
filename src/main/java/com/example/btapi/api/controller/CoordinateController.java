package com.example.btapi.api.controller;

import com.example.btapi.api.dto.CoordinateDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Coordinate;
import com.example.btapi.model.entity.Route;
import com.example.btapi.service.CoordinateService;
import com.example.btapi.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/coordinates")
@RequiredArgsConstructor
@CrossOrigin
public class CoordinateController {

    private final CoordinateService service;
    private final RouteService routeService;

    @GetMapping
    public ResponseEntity get() {

        List<Coordinate> coordinates = service.getCoordinates();

        return ResponseEntity.ok(
                coordinates.stream()
                        .map(CoordinateDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable Long id) {

        Optional<Coordinate> coordinate = service.getCoordinateById(id);

        if (!coordinate.isPresent()) {
            return new ResponseEntity<>("Coordinate não encontrada", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(coordinate.map(CoordinateDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody CoordinateDTO dto) {

        try {

            Coordinate coordinate = converter(dto);

            coordinate = service.salvar(coordinate);

            return new ResponseEntity<>(coordinate, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity put(@PathVariable Long id,
                              @RequestBody CoordinateDTO dto) {

        if (!service.getCoordinateById(id).isPresent()) {
            return new ResponseEntity<>("Coordinate não encontrada", HttpStatus.NOT_FOUND);
        }

        try {

            Coordinate coordinate = converter(dto);

            coordinate.setId(id);

            coordinate = service.salvar(coordinate);

            return ResponseEntity.ok(coordinate);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable Long id) {

        Optional<Coordinate> coordinate = service.getCoordinateById(id);

        if (!coordinate.isPresent()) {
            return new ResponseEntity<>("Coordinate não encontrada", HttpStatus.NOT_FOUND);
        }

        service.excluir(coordinate.get());

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/route/{routeId}")
    public ResponseEntity getByRoute(@PathVariable Long routeId) {

        List<Coordinate> coordinates = service.getCoordinatesByRouteId(routeId);

        if (coordinates.isEmpty()) {
            return new ResponseEntity<>("Nenhuma coordenada encontrada para essa rota",
                    HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(
                coordinates.stream()
                        .map(CoordinateDTO::create)
                        .collect(Collectors.toList())
        );
    }
    @DeleteMapping("/route/{routeId}")
    public ResponseEntity deleteByRoute(@PathVariable Long routeId) {

        List<Coordinate> coordinates = service.getCoordinatesByRouteId(routeId);

        if (coordinates.isEmpty()) {
            return new ResponseEntity<>(
                    "Nenhuma coordenada encontrada para essa rota",
                    HttpStatus.NOT_FOUND
            );
        }

        service.deleteByRouteId(routeId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    private Coordinate converter(CoordinateDTO dto) {

        Coordinate coordinate = new Coordinate();

        coordinate.setLatitude(dto.getLatitude());
        coordinate.setLongitude(dto.getLongitude());

        if (dto.getRouteId() != null) {
            Optional<Route> route = routeService.getRouteById(dto.getRouteId());

            if (route.isPresent()) {
                coordinate.setRoute(route.get());
            } else {
                throw new RegraNegocioException("Rota não encontrada.");
            }
        }

        return coordinate;
    }
}