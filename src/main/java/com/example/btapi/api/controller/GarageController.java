package com.example.btapi.api.controller;

import com.example.btapi.api.dto.GarageDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Garage;
import com.example.btapi.service.GarageService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/garages")
@RequiredArgsConstructor
@CrossOrigin
public class GarageController {

    private final GarageService service;

    @GetMapping
    public ResponseEntity get() {

        List<Garage> garages = service.getGarages();

        return ResponseEntity.ok(
                garages.stream()
                        .map(GarageDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {

        Optional<Garage> garage = service.getGarageById(id);

        if (!garage.isPresent()) {
            return new ResponseEntity("Garage não encontrada", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(garage.map(GarageDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody GarageDTO dto) {

        try {

            Garage garage = converter(dto);

            garage = service.salvar(garage);

            return new ResponseEntity(garage, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id,
                                    @RequestBody GarageDTO dto) {

        if (!service.getGarageById(id).isPresent()) {
            return new ResponseEntity("Garage não encontrada", HttpStatus.NOT_FOUND);
        }

        try {

            Garage garage = converter(dto);

            garage.setId(id);

            garage = service.salvar(garage);

            return ResponseEntity.ok(garage);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {

        Optional<Garage> garage = service.getGarageById(id);

        if (!garage.isPresent()) {
            return new ResponseEntity("Garage não encontrada", HttpStatus.NOT_FOUND);
        }

        try {

            service.excluir(garage.get());

            return new ResponseEntity(HttpStatus.NO_CONTENT);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Garage converter(GarageDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Garage.class);
    }
}