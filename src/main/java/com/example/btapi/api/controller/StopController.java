package com.example.btapi.api.controller;

import com.example.btapi.api.dto.StopDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.model.entity.Stop;
import com.example.btapi.service.RouteService;
import com.example.btapi.service.StopService;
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
@RequestMapping("/api/v1/stops")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Stops", description = "Endpoints para gerenciamento das paradas")
public class StopController {

    private final StopService service;
    private final RouteService routeService;

    @Operation(
            summary = "Listar paradas",
            description = "Retorna todas as paradas cadastradas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<StopDTO>> get() {

        List<Stop> stops = service.getStops();

        return ResponseEntity.ok(
                stops.stream()
                        .map(StopDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar parada por ID",
            description = "Retorna uma parada a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Parada encontrada"),
            @ApiResponse(responseCode = "404", description = "Parada não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {

        Optional<Stop> stop = service.getStopById(id);

        if (stop.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Stop não encontrada");
        }

        return ResponseEntity.ok(StopDTO.create(stop.get()));
    }

    @Operation(
            summary = "Cadastrar parada",
            description = "Cadastra uma nova parada no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Parada cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody StopDTO dto) {

        try {

            Stop stop = converter(dto);

            stop = service.salvar(stop);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(StopDTO.create(stop));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar parada",
            description = "Atualiza os dados de uma parada existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Parada atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Parada não encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable Long id,
                                 @RequestBody StopDTO dto) {

        if (service.getStopById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Stop não encontrada");
        }

        try {

            Stop stop = converter(dto);

            stop.setId(id);

            stop = service.salvar(stop);

            return ResponseEntity.ok(StopDTO.create(stop));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir parada",
            description = "Remove uma parada do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Parada removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Parada não encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        Optional<Stop> stop = service.getStopById(id);

        if (stop.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Stop não encontrada");
        }

        service.excluir(stop.get());

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar paradas por rota",
            description = "Retorna todas as paradas associadas a uma rota."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Nenhuma parada encontrada para a rota")
    })
    @GetMapping("/route/{routeId}")
    public ResponseEntity<?> getByRoute(@PathVariable Long routeId) {

        List<Stop> stops = service.getStopsByRouteId(routeId);

        if (stops.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhuma stop encontrada para essa rota");
        }

        return ResponseEntity.ok(
                stops.stream()
                        .map(StopDTO::create)
                        .collect(Collectors.toList())
        );
    }

    private Stop converter(StopDTO dto) {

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