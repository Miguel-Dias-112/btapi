package com.example.btapi.service;
import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Bus;
import com.example.btapi.model.repository.BusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class BusService {

    private final BusRepository repository;

    public BusService(BusRepository repository) {
        this.repository = repository;
    }

    public List<Bus> getBuses() {
        return repository.findAll();
    }

    public Optional<Bus> getBusById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Bus salvar(Bus bus) {
        validar(bus);
        return repository.save(bus);
    }

    @Transactional
    public void excluir(Bus bus) {
        Objects.requireNonNull(bus.getId());
        repository.delete(bus);
    }

    public List<Bus> getBusesByDriver(Long driverId) {
        if (driverId == null || driverId == 0) {
            throw new RegraNegocioException("Driver inválido");
        }
        return repository.findByDriverId(driverId);
    }
    public List<Bus> getBusesByRoute(Long scheduleId) {
        return repository.findByRouteId(scheduleId);
    }
    public List<Bus> getBusesByGarage(Long garageId) {
        return repository.findByGarageId(garageId);
    }
    public List<Bus> getBusesByStatus(Long statusId) {
        return repository.findByStatusId(statusId);
    }
    public void validar(Bus bus) {

        if (bus.getPlate() == null || bus.getPlate().trim().isEmpty()) {
            throw new RegraNegocioException("Plate inválida");
        }

        if (bus.getModel() == null || bus.getModel().trim().isEmpty()) {
            throw new RegraNegocioException("Model inválido");
        }

        if (bus.getCapacity() == null || bus.getCapacity() <= 0) {
            throw new RegraNegocioException("Capacity inválida");
        }

        if (bus.getGarage() == null || bus.getGarage().getId() == null || bus.getGarage().getId() == 0) {
            throw new RegraNegocioException("Garage inválida");
        }

        if (bus.getRoute() == null || bus.getRoute().getId() == null || bus.getRoute().getId() == 0) {
            throw new RegraNegocioException("Route inválida");
        }

        if (bus.getDriver() == null || bus.getDriver().getId() == null || bus.getDriver().getId() == 0) {
            throw new RegraNegocioException("Motorista inválido");
        }

        if (bus.getStatus() == null || bus.getStatus().getId() == null || bus.getStatus().getId() == 0) {
            throw new RegraNegocioException("Status inválido");
        }
    }
}