package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Route;
import com.example.btapi.model.repository.RouteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class RouteService {

    private final RouteRepository repository;

    public RouteService(RouteRepository repository) {
        this.repository = repository;
    }

    public List<Route> getRoutes() {
        return repository.findAll();
    }

    public Optional<Route> getRouteById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Route salvar(Route route) {
        validar(route);
        return repository.save(route);
    }

    @Transactional
    public void excluir(Route route) {
        Objects.requireNonNull(route.getId());
        repository.delete(route);
    }

    public void validar(Route route) {

        if (route.getName() == null || route.getName().trim().isEmpty()) {
            throw new RegraNegocioException("Nome da rota inválido");
        }

        if (route.getOrigin() == null || route.getOrigin().trim().isEmpty()) {
            throw new RegraNegocioException("Origem inválida");
        }

        if (route.getDestination() == null || route.getDestination().trim().isEmpty()) {
            throw new RegraNegocioException("Destino inválido");
        }

        if (route.getDistanceKm() == null || route.getDistanceKm() <= 0) {
            throw new RegraNegocioException("Distância inválida");
        }

        if (route.getEstimatedTimeMinutes() == null || route.getEstimatedTimeMinutes() <= 0) {
            throw new RegraNegocioException("Tempo estimado inválido");
        }

        if (route.getOriginLatitude() == null || route.getOriginLongitude() == null) {
            throw new RegraNegocioException("Coordenadas de origem inválidas");
        }

        if (route.getDestinationLatitude() == null || route.getDestinationLongitude() == null) {
            throw new RegraNegocioException("Coordenadas de destino inválidas");
        }
    }
}