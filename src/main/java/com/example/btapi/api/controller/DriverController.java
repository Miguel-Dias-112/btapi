package com.example.btapi.api.controller;

import com.example.btapi.api.dto.DriverDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Driver;
import com.example.btapi.service.DriverService;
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
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Drivers", description = "Endpoints para gerenciamento dos motoristas")
public class DriverController {

    private final DriverService service;

    @Operation(
            summary = "Listar motoristas",
            description = "Retorna todos os motoristas cadastrados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<DriverDTO>> get() {

        List<Driver> drivers = service.getDrivers();

        return ResponseEntity.ok(
                drivers.stream()
                        .map(DriverDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar motorista por ID",
            description = "Retorna um motorista a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Motorista encontrado"),
            @ApiResponse(responseCode = "404", description = "Motorista não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Driver> driver = service.getDriverById(id);

        if (driver.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Driver não encontrado");
        }

        return ResponseEntity.ok(DriverDTO.create(driver.get()));
    }

    @Operation(
            summary = "Cadastrar motorista",
            description = "Cadastra um novo motorista no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Motorista cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody DriverDTO dto) {

        try {

            Driver driver = converter(dto);
            driver = service.salvar(driver);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(DriverDTO.create(driver));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar motorista",
            description = "Atualiza os dados de um motorista existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Motorista atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Motorista não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable("id") Long id,
                                       @RequestBody DriverDTO dto) {

        if (service.getDriverById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Driver não encontrado");
        }

        try {

            Driver driver = converter(dto);
            driver.setId(id);

            driver = service.salvar(driver);

            return ResponseEntity.ok(DriverDTO.create(driver));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir motorista",
            description = "Remove um motorista do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Motorista removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Motorista não encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable("id") Long id) {

        Optional<Driver> driver = service.getDriverById(id);

        if (driver.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Driver não encontrado");
        }

        try {

            service.excluir(driver.get());

            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Driver converter(DriverDTO dto) {

        ModelMapper modelMapper = new ModelMapper();

        return modelMapper.map(dto, Driver.class);
    }
}