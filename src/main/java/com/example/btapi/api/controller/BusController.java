package com.example.btapi.api.controller;

import com.example.btapi.api.dto.BusDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Bus;
import com.example.btapi.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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
@Tag(name = "Bus", description = "Endpoints para gerenciamento de ônibus")
public class BusController {

    private final BusService service;
    private final GarageService garageService;
    private final RouteService routeService;
    private final BusStatusService busStatusService;
    private final DriverService driverService;

    @Operation(
            summary = "Listar todos os ônibus",
            description = "Retorna uma lista com todos os ônibus cadastrados no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<BusDTO>> get() {
        List<Bus> buses = service.getBuses();

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar ônibus por ID",
            description = "Retorna um ônibus a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ônibus encontrado"),
            @ApiResponse(responseCode = "404", description = "Ônibus não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Bus> bus = service.getBusById(id);

        if (bus.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Bus not found");
        }

        return ResponseEntity.ok(BusDTO.create(bus.get()));
    }

    @Operation(
            summary = "Buscar ônibus por motorista",
            description = "Retorna todos os ônibus associados a um motorista."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    })
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<BusDTO>> getByDriver(@PathVariable Long driverId) {
        List<Bus> buses = service.getBusesByDriver(driverId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }

    @Operation(
            summary = "Cadastrar ônibus",
            description = "Cadastra um novo ônibus no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ônibus cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody BusDTO dto) {
        try {
            Bus bus = converter(dto);
            bus = service.salvar(bus);

            return ResponseEntity.status(HttpStatus.CREATED).body(BusDTO.create(bus));

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar ônibus",
            description = "Atualiza os dados de um ônibus existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ônibus atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Ônibus não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable("id") Long id,
                                       @RequestBody BusDTO dto) {

        if (service.getBusById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Bus not found");
        }

        try {
            Bus bus = converter(dto);
            bus.setId(id);

            bus = service.salvar(bus);

            return ResponseEntity.ok(BusDTO.create(bus));

        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir ônibus",
            description = "Remove um ônibus do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ônibus removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Ônibus não encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable("id") Long id) {

        Optional<Bus> bus = service.getBusById(id);

        if (bus.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Bus not found");
        }

        try {

            service.excluir(bus.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());

        }
    }

    @Operation(
            summary = "Buscar ônibus por rota",
            description = "Retorna todos os ônibus associados a uma rota."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    })
    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<BusDTO>> getByRoute(@PathVariable Long routeId) {

        List<Bus> buses = service.getBusesByRoute(routeId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }

    @Operation(
            summary = "Buscar ônibus por garagem",
            description = "Retorna todos os ônibus pertencentes a uma garagem."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    })
    @GetMapping("/garage/{garageId}")
    public ResponseEntity<List<BusDTO>> getByGarage(@PathVariable Long garageId) {

        // Corrija este método no service caso ainda não exista
        List<Bus> buses = service.getBusesByGarage(garageId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }

    @Operation(
            summary = "Buscar ônibus por status",
            description = "Retorna todos os ônibus com um determinado status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    })
    @GetMapping("/status/{statusId}")
    public ResponseEntity<List<BusDTO>> getByStatus(@PathVariable Long statusId) {

        List<Bus> buses = service.getBusesByStatus(statusId);

        return ResponseEntity.ok(
                buses.stream()
                        .map(BusDTO::create)
                        .toList()
        );
    }

    private Bus converter(BusDTO dto) {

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