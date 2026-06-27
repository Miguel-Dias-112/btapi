package com.example.btapi.api.controller;

import com.example.btapi.api.dto.ManagerDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Manager;
import com.example.btapi.service.ManagerService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/managers")
@RequiredArgsConstructor
@CrossOrigin
public class ManagerController {

    private final ManagerService service;

    @GetMapping
    public ResponseEntity get() {
        List<Manager> managers = service.getManagers();
        return ResponseEntity.ok(
                managers.stream()
                        .map(ManagerDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Manager> manager = service.getManagerById(id);

        if (!manager.isPresent()) {
            return new ResponseEntity<>("Manager não encontrado", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(manager.map(ManagerDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody ManagerDTO dto) {
        try {
            Manager manager = converter(dto);
            manager = service.salvar(manager);
            return new ResponseEntity<>(manager, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id,
                                    @RequestBody ManagerDTO dto) {

        if (!service.getManagerById(id).isPresent()) {
            return new ResponseEntity<>("Manager não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            Manager manager = converter(dto);
            manager.setId(id);
            manager = service.salvar(manager);
            return ResponseEntity.ok(manager);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Manager> manager = service.getManagerById(id);

        if (!manager.isPresent()) {
            return new ResponseEntity<>("Manager não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            service.excluir(manager.get());
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Manager converter(ManagerDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Manager.class);
    }
}