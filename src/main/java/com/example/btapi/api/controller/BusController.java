package com.example.btapi.api.controller;
import com.example.btapi.api.dto.BusDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Bus;
import com.example.btapi.model.entity.BusStatus;
import com.example.btapi.model.entity.Garage;
import com.example.btapi.model.entity.Route;
import com.example.btapi.service.*;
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
    private final DriverService driverService;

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
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<BusDTO>> getByDriver(@PathVariable Long driverId) {
        List<Bus> buses = service.getBusesByDriver(driverId);
        return ResponseEntity.ok(buses.stream().map(BusDTO::create).toList());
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
            bus = service.salvar(bus); // atribuir o retorno!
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
    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<BusDTO>> getByRoute(@PathVariable Long routeId) {
        List<Bus> buses = service.getBusesByRoute(routeId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }
    @GetMapping("/garage/{garageId}")
    public ResponseEntity<List<BusDTO>> getByGarage(@PathVariable Long garageId) {
        List<Bus> buses = service.getBusesByRoute(garageId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }
    @GetMapping("/status/{statusId}")
    public ResponseEntity<List<BusDTO>> getByStatus(@PathVariable Long statusId) {
        List<Bus> buses = service.getBusesByStatus(statusId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }
    public Bus converter(BusDTO dto) {
        Bus bus = new Bus();
        bus.setPlate(dto.getPlate());
        bus.setModel(dto.getModel());
        bus.setCapacity(dto.getCapacity());
        bus.setLatitude(dto.getLatitude());
        bus.setLongitude(dto.getLongitude());
        if (dto.getGarageId() != null) {
            garageService.getGarageById(dto.getGarageId())
                    .ifPresent(bus::setGarage);
        }
        if (dto.getRouteId() != null) {
            routeService.getRouteById(dto.getRouteId())
                    .ifPresent(bus::setRoute);
        }
        if (dto.getStatusId() != null) {
            busStatusService.getBusStatusById(dto.getStatusId())
                    .ifPresent(bus::setStatus);
        }
        if (dto.getDriverId() != null) {
            driverService.getDriverById(dto.getDriverId())
                    .ifPresent(bus::setDriver);
        }
        return bus;
    }
}