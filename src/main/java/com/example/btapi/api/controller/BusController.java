package com.example.btapi.api.controller;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.dto.BusDTO;
import com.example.btapi.model.entity.Bus;
import com.example.btapi.model.entity.BusStatus;
import com.example.btapi.model.entity.Garage;
import com.example.btapi.model.entity.Route;
import com.example.btapi.service.BusService;
import com.example.btapi.service.BusStatusService;
import com.example.btapi.service.GarageService;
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
@RequestMapping("/api/v1/buses")
@RequiredArgsConstructor
@CrossOrigin
public class BusController {

    private final BusService service;
    private final GarageService garageService;
    private final RouteService routeService;
    private final BusStatusService busStatusService;

    @GetMapping
    public ResponseEntity get() {
        List<Bus> buses = service.getBuses();

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {

        Optional<Bus> bus = service.getBusById(id);

        if (!bus.isPresent()) {
            return new ResponseEntity("Bus not found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(bus.map(BusDTO::create));
    }

    @PostMapping
    public ResponseEntity post(@RequestBody BusDTO dto) {

        try {

            Bus bus = converter(dto);

            bus = service.salvar(bus);

            return new ResponseEntity(bus, HttpStatus.CREATED);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id,
                                    @RequestBody BusDTO dto) {

        if (!service.getBusById(id).isPresent()) {
            return new ResponseEntity("Bus not found", HttpStatus.NOT_FOUND);
        }

        try {

            Bus bus = converter(dto);

            bus.setId(id);

            service.salvar(bus);

            return ResponseEntity.ok(bus);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {

        Optional<Bus> bus = service.getBusById(id);

        if (!bus.isPresent()) {
            return new ResponseEntity("Bus not found", HttpStatus.NOT_FOUND);
        }

        try {

            service.excluir(bus.get());

            return new ResponseEntity(HttpStatus.NO_CONTENT);

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }
    }

    public Bus converter(BusDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        Bus bus = modelMapper.map(dto, Bus.class);

        if (dto.getGarageId() != null) {

            Optional<Garage> garage = garageService.getGarageById(dto.getGarageId());

            garage.ifPresent(bus::setGarage);

        }

        if (dto.getRouteId() != null) {

            Optional<Route> route = routeService.getRouteById(dto.getRouteId());

            route.ifPresent(bus::setRoute);

        }

        if (dto.getStatusId() != null) {

            Optional<BusStatus> status = busStatusService.getBusStatusById(dto.getStatusId());

            status.ifPresent(bus::setStatus);

        }

        return bus;
    }

}