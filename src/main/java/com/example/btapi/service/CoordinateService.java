package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Coordinate;
import com.example.btapi.model.repository.CoordinateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CoordinateService {

    private final CoordinateRepository repository;

    public CoordinateService(CoordinateRepository repository) {
        this.repository = repository;
    }

        public List<Coordinate> getCoordinates() {
        return repository.findAll();
    }

    public Optional<Coordinate> getCoordinateById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Coordinate salvar(Coordinate coordinate) {
        validar(coordinate);
        return repository.save(coordinate);
    }

    @Transactional
    public void excluir(Coordinate coordinate) {
        Objects.requireNonNull(coordinate.getId());
        repository.delete(coordinate);
    }
    @Transactional
    public void deleteByRouteId(Long routeId) {
        if (routeId == null) {
            throw new RegraNegocioException("Route inválida");
        }

        repository.deleteByRouteId(routeId);
    }
    @Transactional
    public List<Coordinate> getCoordinatesByRouteId(Long routeId) {
        return repository.findByRouteId(routeId);
    }
    public void validar(Coordinate coordinate) {


        if (coordinate.getLatitude() == null) {
            throw new RegraNegocioException("Latitude inválida");
        }

        if (coordinate.getLongitude() == null) {
            throw new RegraNegocioException("Longitude inválida");
        }

        if (coordinate.getRoute() == null || coordinate.getRoute().getId() == null) {
            throw new RegraNegocioException("Route inválida");
        }
    }
}