package com.example.btapi.api.controller;

import com.example.btapi.api.dto.ScheduleDTO;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.model.entity.Schedule;
import com.example.btapi.service.RouteService;
import com.example.btapi.service.ScheduleService;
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
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@CrossOrigin
@Tag(name = "Schedules", description = "Endpoints para gerenciamento dos horários")
public class ScheduleController {

    private final ScheduleService service;
    private final RouteService routeService;

    @Operation(
            summary = "Listar horários",
            description = "Retorna todos os horários cadastrados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<ScheduleDTO>> get() {

        List<Schedule> schedules = service.getSchedules();

        return ResponseEntity.ok(
                schedules.stream()
                        .map(ScheduleDTO::create)
                        .collect(Collectors.toList())
        );
    }

    @Operation(
            summary = "Buscar horário por ID",
            description = "Retorna um horário a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horário encontrado"),
            @ApiResponse(responseCode = "404", description = "Horário não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {

        Optional<Schedule> schedule = service.getScheduleById(id);

        if (schedule.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Schedule not found");
        }

        return ResponseEntity.ok(ScheduleDTO.create(schedule.get()));
    }

    @Operation(
            summary = "Cadastrar horário",
            description = "Cadastra um novo horário no sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Horário cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    @PostMapping
    public ResponseEntity<?> post(@RequestBody ScheduleDTO dto) {

        try {

            Schedule schedule = converter(dto);
            schedule = service.save(schedule);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ScheduleDTO.create(schedule));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Atualizar horário",
            description = "Atualiza os dados de um horário existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Horário não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable Long id,
                                 @RequestBody ScheduleDTO dto) {

        if (service.getScheduleById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Schedule not found");
        }

        try {

            Schedule schedule = converter(dto);
            schedule.setId(id);

            schedule = service.save(schedule);

            return ResponseEntity.ok(ScheduleDTO.create(schedule));

        } catch (RegraNegocioException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Excluir horário",
            description = "Remove um horário do sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Horário removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Horário não encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        Optional<Schedule> schedule = service.getScheduleById(id);

        if (schedule.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Schedule not found");
        }

        service.delete(schedule.get());

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar horários por rota",
            description = "Retorna todos os horários associados a uma rota."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
    })
    @GetMapping("/route/{routeId}")
    public ResponseEntity<List<ScheduleDTO>> getByRoute(@PathVariable Long routeId) {

        List<Schedule> schedules = service.getSchedulesByRouteId(routeId);

        return ResponseEntity.ok(
                schedules.stream()
                        .map(ScheduleDTO::create)
                        .collect(Collectors.toList())
        );
    }

    private Schedule converter(ScheduleDTO dto) {

        Schedule schedule = new Schedule();

        schedule.setDate(dto.getDate());
        schedule.setDepartureTime(dto.getDepartureTime());
        schedule.setArrivalTime(dto.getArrivalTime());

        if (dto.getRouteId() != null) {

            Optional<Route> route = routeService.getRouteById(dto.getRouteId());

            if (route.isPresent()) {
                schedule.setRoute(route.get());
            } else {
                throw new RegraNegocioException("Route not found.");
            }
        }

        return schedule;
    }
}