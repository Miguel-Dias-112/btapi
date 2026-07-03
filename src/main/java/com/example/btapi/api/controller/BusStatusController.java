package com.example.btapi.api.controller;

import com.example.btapi.api.dto.BusStatusDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.BusStatus;
import com.example.btapi.service.BusStatusService;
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
@RequestMapping("/api/v1/bus-status")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Bus Status", description = "Endpoints para gerenciamento dos status dos ônibus")
public class BusStatusController {

    private final BusStatusService service;

    @Operation(
            summary = "Listar status dos ônibus",
            description = "Retorna todos os status de ônibus cadastrados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<BusStatusDTO>> get() {

        List<BusStatus> statuses = service.getBusStatuses();

        return ResponseEntity.ok(
                statuses.stream()
                        .map(BusStatusDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar status por ID",
            description = "Retorna um status de ônibus a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status encontrado"),
            @ApiResponse(responseCode = "404", description = "Status não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<BusStatus> status = service.getBusStatusById(id);

        if (status.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Status não encontrado");
        }

        return ResponseEntity.ok(BusStatusDTO.create(status.get()));
    }

    @Operation(
            summary = "Cadastrar status",
            description = "Cadastra um novo status de ônibus."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Status cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody BusStatusDTO dto) {

        try {

            BusStatus status = converter(dto);
            status = service.salvar(status);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BusStatusDTO.create(status));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar status",
            description = "Atualiza um status de ônibus existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Status não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable("id") Long id,
                                       @RequestBody BusStatusDTO dto) {

        if (service.getBusStatusById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Status não encontrado");
        }

        try {

            BusStatus status = converter(dto);
            status.setId(id);

            status = service.salvar(status);

            return ResponseEntity.ok(BusStatusDTO.create(status));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir status",
            description = "Remove um status de ônibus do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Status removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Status não encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable("id") Long id) {

        Optional<BusStatus> status = service.getBusStatusById(id);

        if (status.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Status não encontrado");
        }

        try {

            service.excluir(status.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private BusStatus converter(BusStatusDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, BusStatus.class);
    }
}