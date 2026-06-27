package com.example.btapi.api.controller;

import com.example.btapi.api.dto.BusStatusDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.BusStatus;
import com.example.btapi.service.BusStatusService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/bus-status")
@RequiredArgsConstructor
@CrossOrigin
public class BusStatusController {

    private final BusStatusService service;

    @GetMapping
    public ResponseEntity get() {

        List<BusStatus> statuses = service.getBusStatuses();

        return ResponseEntity.ok(
                statuses.stream()
                        .map(BusStatusDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {

        Optional<BusStatus> status = service.getBusStatusById(id);

        if (!status.isPresent()) {
            return new ResponseEntity("Status não encontrado", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(status.map(BusStatusDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody BusStatusDTO dto) {

        try {

            BusStatus status = converter(dto);

            status = service.salvar(status);

            return new ResponseEntity(status, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id,
                                    @RequestBody BusStatusDTO dto) {

        if (!service.getBusStatusById(id).isPresent()) {
            return new ResponseEntity("Status não encontrado", HttpStatus.NOT_FOUND);
        }

        try {

            BusStatus status = converter(dto);

            status.setId(id);

            status = service.salvar(status);

            return ResponseEntity.ok(status);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {

        Optional<BusStatus> status = service.getBusStatusById(id);

        if (!status.isPresent()) {
            return new ResponseEntity("Status não encontrado", HttpStatus.NOT_FOUND);
        }

        try {

            service.excluir(status.get());

            return new ResponseEntity(HttpStatus.NO_CONTENT);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public BusStatus converter(BusStatusDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, BusStatus.class);
    }
}