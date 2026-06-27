package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Stop;
import com.example.btapi.model.repository.StopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class StopService {

    private final StopRepository repository;

    public StopService(StopRepository repository) {
        this.repository = repository;
    }

    public List<Stop> getStops() {
        return repository.findAll();
    }

    public Optional<Stop> getStopById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Stop salvar(Stop stop) {
        validar(stop);
        return repository.save(stop);
    }

    @Transactional
    public void excluir(Stop stop) {
        Objects.requireNonNull(stop.getId());
        repository.delete(stop);
    }
    @Transactional
    public List<Stop> getStopsByRouteId(Long routeId) {
        return repository.findByRouteId(routeId);
    }
    public void validar(Stop stop) {

        if (stop.getName() == null || stop.getName().trim().isEmpty()) {
            throw new RegraNegocioException("Nome inválido");
        }

        if (stop.getLatitude() == null) {
            throw new RegraNegocioException("Latitude inválida");
        }

        if (stop.getLongitude() == null) {
            throw new RegraNegocioException("Longitude inválida");
        }

        if (stop.getRoute() == null || stop.getRoute().getId() == null) {
            throw new RegraNegocioException("Route inválida");
        }
    }
}