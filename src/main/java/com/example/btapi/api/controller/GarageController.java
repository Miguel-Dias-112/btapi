package com.example.btapi.api.controller;

import com.example.btapi.api.dto.GarageDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Garage;
import com.example.btapi.service.GarageService;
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
@RequestMapping("/api/v1/garages")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Garages", description = "Endpoints para gerenciamento das garagens")
public class GarageController {

    private final GarageService service;

    @Operation(
            summary = "Listar garagens",
            description = "Retorna todas as garagens cadastradas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<GarageDTO>> get() {

        List<Garage> garages = service.getGarages();

        return ResponseEntity.ok(
                garages.stream()
                        .map(GarageDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar garagem por ID",
            description = "Retorna uma garagem a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garagem encontrada"),
            @ApiResponse(responseCode = "404", description = "Garagem não encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Garage> garage = service.getGarageById(id);

        if (garage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Garage não encontrada");
        }

        return ResponseEntity.ok(GarageDTO.create(garage.get()));
    }

    @Operation(
            summary = "Cadastrar garagem",
            description = "Cadastra uma nova garagem no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Garagem cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody GarageDTO dto) {

        try {

            Garage garage = converter(dto);
            garage = service.salvar(garage);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(GarageDTO.create(garage));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar garagem",
            description = "Atualiza os dados de uma garagem existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garagem atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Garagem não encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable("id") Long id,
                                       @RequestBody GarageDTO dto) {

        if (service.getGarageById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Garage não encontrada");
        }

        try {

            Garage garage = converter(dto);
            garage.setId(id);

            garage = service.salvar(garage);

            return ResponseEntity.ok(GarageDTO.create(garage));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir garagem",
            description = "Remove uma garagem do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Garagem removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Garagem não encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable("id") Long id) {

        Optional<Garage> garage = service.getGarageById(id);

        if (garage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Garage não encontrada");
        }

        try {

            service.excluir(garage.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Garage converter(GarageDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Garage.class);
    }
}