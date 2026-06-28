package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.model.entity.Schedule;
import com.example.btapi.model.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ScheduleService {

    private final ScheduleRepository repository;

    public ScheduleService(ScheduleRepository repository) {
        this.repository = repository;
    }

    public List<Schedule> getSchedules() {
        return repository.findAll();
    }

    public Optional<Schedule> getScheduleById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Schedule save(Schedule schedule) {
        validate(schedule);
        return repository.save(schedule);
    }

    @Transactional
    public void delete(Schedule schedule) {
        Objects.requireNonNull(schedule.getId());
        repository.delete(schedule);
    }

    public List<Schedule> getSchedulesByRouteId(Long routeId) {
        return repository.findByRouteId(routeId);
    }

    public void validate(Schedule schedule) {

        if (schedule.getDate() == null) {
            throw new RegraNegocioException("Invalid date");
        }

        if (schedule.getDepartureTime() == null) {
            throw new RegraNegocioException("Invalid departure time");
        }

        if (schedule.getArrivalTime() == null) {
            throw new RegraNegocioException("Invalid arrival time");
        }

        if (schedule.getRoute() == null || schedule.getRoute().getId() == null) {
            throw new RegraNegocioException("Invalid route");
        }
    }
}