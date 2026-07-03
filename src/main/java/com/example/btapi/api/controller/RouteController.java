package com.example.btapi.api.controller;

import com.example.btapi.api.dto.RouteDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Routes", description = "Endpoints para gerenciamento das rotas")
public class RouteController {

    private final RouteService service;

    @Operation(
            summary = "Listar rotas",
            description = "Retorna todas as rotas cadastradas no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de rotas retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<RouteDTO>> get() {

        List<Route> routes = service.getRoutes();

        return ResponseEntity.ok(
                routes.stream()
                        .map(RouteDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar rota por ID",
            description = "Retorna uma rota específica a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rota encontrada"),
            @ApiResponse(responseCode = "404", description = "Rota não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Route> route = service.getRouteById(id);

        if (route.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Route não encontrada");
        }

        return ResponseEntity.ok(RouteDTO.create(route.get()));
    }

    @Operation(
            summary = "Cadastrar rota",
            description = "Cadastra uma nova rota no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Rota cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody RouteDTO dto) {

        try {

            Route route = converter(dto);

            route = service.salvar(route);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(RouteDTO.create(route));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar rota",
            description = "Atualiza os dados de uma rota existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rota atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Rota não encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable("id") Long id,
                                       @RequestBody RouteDTO dto) {

        if (service.getRouteById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Route não encontrada");
        }

        try {

            Route route = converter(dto);

            route.setId(id);

            route = service.salvar(route);

            return ResponseEntity.ok(RouteDTO.create(route));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir rota",
            description = "Remove uma rota cadastrada no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Rota removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Rota não encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable("id") Long id) {

        Optional<Route> route = service.getRouteById(id);

        if (route.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Route não encontrada");
        }

        try {

            service.excluir(route.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Route converter(RouteDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Route.class);
    }
}