package com.example.btapi.api.controller;

import com.example.btapi.api.dto.CoordinateDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Coordinate;
import com.example.btapi.model.entity.Route;
import com.example.btapi.service.CoordinateService;
import com.example.btapi.service.RouteService;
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
@RequestMapping("/api/v1/coordinates")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Coordinates", description = "Endpoints para gerenciamento das coordenadas das rotas")
public class CoordinateController {

    private final CoordinateService service;
    private final RouteService routeService;

    @Operation(
            summary = "Listar coordenadas",
            description = "Retorna todas as coordenadas cadastradas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<CoordinateDTO>> get() {

        List<Coordinate> coordinates = service.getCoordinates();

        return ResponseEntity.ok(
                coordinates.stream()
                        .map(CoordinateDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar coordenada por ID",
            description = "Retorna uma coordenada a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coordenada encontrada"),
            @ApiResponse(responseCode = "404", description = "Coordenada não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {

        Optional<Coordinate> coordinate = service.getCoordinateById(id);

        if (coordinate.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Coordinate não encontrada");
        }

        return ResponseEntity.ok(CoordinateDTO.create(coordinate.get()));
    }

    @Operation(
            summary = "Cadastrar coordenada",
            description = "Cadastra uma nova coordenada vinculada a uma rota."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Coordenada cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody CoordinateDTO dto) {

        try {

            Coordinate coordinate = converter(dto);
            coordinate = service.salvar(coordinate);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(CoordinateDTO.create(coordinate));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar coordenada",
            description = "Atualiza uma coordenada existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coordenada atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Coordenada não encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable Long id,
                                 @RequestBody CoordinateDTO dto) {

        if (service.getCoordinateById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Coordinate não encontrada");
        }

        try {

            Coordinate coordinate = converter(dto);
            coordinate.setId(id);

            coordinate = service.salvar(coordinate);

            return ResponseEntity.ok(CoordinateDTO.create(coordinate));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir coordenada",
            description = "Remove uma coordenada pelo seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Coordenada removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Coordenada não encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        Optional<Coordinate> coordinate = service.getCoordinateById(id);

        if (coordinate.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Coordinate não encontrada");
        }

        service.excluir(coordinate.get());

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar coordenadas por rota",
            description = "Retorna todas as coordenadas pertencentes a uma rota."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Nenhuma coordenada encontrada")
    })
    @GetMapping("/route/{routeId}")
    public ResponseEntity<?> getByRoute(@PathVariable Long routeId) {

        List<Coordinate> coordinates = service.getCoordinatesByRouteId(routeId);

        if (coordinates.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhuma coordenada encontrada para essa rota");
        }

        return ResponseEntity.ok(
                coordinates.stream()
                        .map(CoordinateDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Excluir coordenadas por rota",
            description = "Remove todas as coordenadas associadas a uma rota."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Coordenadas removidas com sucesso"),
            @ApiResponse(responseCode = "404", description = "Nenhuma coordenada encontrada")
    })
    @DeleteMapping("/route/{routeId}")
    public ResponseEntity<?> deleteByRoute(@PathVariable Long routeId) {

        List<Coordinate> coordinates = service.getCoordinatesByRouteId(routeId);

        if (coordinates.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Nenhuma coordenada encontrada para essa rota");
        }

        service.deleteByRouteId(routeId);

        return ResponseEntity.noContent().build();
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