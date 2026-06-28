package com.example.btapi.api.controller;

import com.example.btapi.api.dto.DriverDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Driver;
import com.example.btapi.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
@CrossOrigin
public class DriverController {

    private final DriverService service;

    @GetMapping
    public ResponseEntity get() {
        List<Driver> drivers = service.getDrivers();

        return ResponseEntity.ok(
                drivers.stream()
                        .map(DriverDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Driver> driver = service.getDriverById(id);

        if (!driver.isPresent()) {
            return new ResponseEntity<>("Driver não encontrado", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(driver.map(DriverDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody DriverDTO dto) {
        try {
            Driver driver = converter(dto);
            driver = service.salvar(driver);

            return new ResponseEntity<>(driver, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id,
                                    @RequestBody DriverDTO dto) {

        if (!service.getDriverById(id).isPresent()) {
            return new ResponseEntity<>("Driver não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            Driver driver = converter(dto);
            driver.setId(id);

            driver = service.salvar(driver);

            return ResponseEntity.ok(driver);

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {

        Optional<Driver> driver = service.getDriverById(id);

        if (!driver.isPresent()) {
            return new ResponseEntity<>("Driver não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            service.excluir(driver.get());
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Driver converter(DriverDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Driver.class);
    }
}