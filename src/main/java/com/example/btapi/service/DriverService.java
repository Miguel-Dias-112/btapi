package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Driver;
import com.example.btapi.model.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DriverService {

    private final DriverRepository repository;

    public DriverService(DriverRepository repository) {
        this.repository = repository;
    }

    public List<Driver> getDrivers() {
        return repository.findAll();
    }

    public Optional<Driver> getDriverById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Driver salvar(Driver driver) {
        validar(driver);
        return repository.save(driver);
    }

    @Transactional
    public void excluir(Driver driver) {
        Objects.requireNonNull(driver.getId());
        repository.delete(driver);
    }

    public void validar(Driver driver) {

        if (driver.getNome() == null || driver.getNome().trim().isEmpty()) {
            throw new RegraNegocioException("Nome inválido");
        }

        if (driver.getCpf() == null || driver.getCpf().trim().isEmpty()) {
            throw new RegraNegocioException("CPF inválido");
        }

        if (driver.getEmail() == null || driver.getEmail().trim().isEmpty()) {
            throw new RegraNegocioException("Email inválido");
        }

        if (driver.getCnh() == null || driver.getCnh().trim().isEmpty()) {
            throw new RegraNegocioException("CNH inválida");
        }
    }
}