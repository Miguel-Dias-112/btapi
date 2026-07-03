package com.example.btapi.api.controller;

import com.example.btapi.api.dto.ManagerDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Manager;
import com.example.btapi.service.ManagerService;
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
@RequestMapping("/api/v1/managers")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Managers", description = "Endpoints para gerenciamento dos gerentes")
public class ManagerController {

    private final ManagerService service;

    @Operation(
            summary = "Listar gerentes",
            description = "Retorna todos os gerentes cadastrados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<ManagerDTO>> get() {

        List<Manager> managers = service.getManagers();

        return ResponseEntity.ok(
                managers.stream()
                        .map(ManagerDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar gerente por ID",
            description = "Retorna um gerente a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Gerente encontrado"),
            @ApiResponse(responseCode = "404", description = "Gerente não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Manager> manager = service.getManagerById(id);

        if (manager.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Manager não encontrado");
        }

        return ResponseEntity.ok(ManagerDTO.create(manager.get()));
    }

    @Operation(
            summary = "Cadastrar gerente",
            description = "Cadastra um novo gerente no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Gerente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody ManagerDTO dto) {

        try {

            Manager manager = converter(dto);
            manager = service.salvar(manager);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ManagerDTO.create(manager));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar gerente",
            description = "Atualiza os dados de um gerente existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Gerente atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Gerente não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable("id") Long id,
                                       @RequestBody ManagerDTO dto) {

        if (service.getManagerById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Manager não encontrado");
        }

        try {

            Manager manager = converter(dto);
            manager.setId(id);

            manager = service.salvar(manager);

            return ResponseEntity.ok(ManagerDTO.create(manager));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir gerente",
            description = "Remove um gerente do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Gerente removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Gerente não encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable("id") Long id) {

        Optional<Manager> manager = service.getManagerById(id);

        if (manager.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Manager não encontrado");
        }

        try {

            service.excluir(manager.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Manager converter(ManagerDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Manager.class);
    }
}