package com.example.btapi.api.controller;

import com.example.btapi.api.dto.RouteDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@CrossOrigin
public class RouteController {

    private final RouteService service;

    @GetMapping
    public ResponseEntity get() {

        List<Route> routes = service.getRoutes();

        return ResponseEntity.ok(
                routes.stream()
                        .map(RouteDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {

        Optional<Route> route = service.getRouteById(id);

        if (!route.isPresent()) {
            return new ResponseEntity("Route não encontrada", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(route.map(RouteDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody RouteDTO dto) {

        try {

            Route route = converter(dto);
            
            route = service.salvar(route);

            return new ResponseEntity(route, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id,
                                    @RequestBody RouteDTO dto) {

        if (!service.getRouteById(id).isPresent()) {
            return new ResponseEntity("Route não encontrada", HttpStatus.NOT_FOUND);
        }

        try {

            Route route = converter(dto);

            route.setId(id);

            route = service.salvar(route);

            return ResponseEntity.ok(route);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {

        Optional<Route> route = service.getRouteById(id);

        if (!route.isPresent()) {
            return new ResponseEntity("Route não encontrada", HttpStatus.NOT_FOUND);
        }

        try {

            service.excluir(route.get());

            return new ResponseEntity(HttpStatus.NO_CONTENT);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Route converter(RouteDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Route.class);
    }
}