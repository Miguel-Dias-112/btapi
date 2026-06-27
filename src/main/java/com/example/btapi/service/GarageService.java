package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Garage;
import com.example.btapi.model.repository.GarageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class GarageService {

    private final GarageRepository repository;

    public GarageService(GarageRepository repository) {
        this.repository = repository;
    }

    public List<Garage> getGarages() {
        return repository.findAll();
    }

    public Optional<Garage> getGarageById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Garage salvar(Garage garage) {
        validar(garage);
        return repository.save(garage);
    }

    @Transactional
    public void excluir(Garage garage) {
        Objects.requireNonNull(garage.getId());
        repository.delete(garage);
    }

    public void validar(Garage garage) {

        if (garage.getName() == null || garage.getName().trim().isEmpty()) {
            throw new RegraNegocioException("Nome da garagem inválido");
        }

        if (garage.getAddress() == null || garage.getAddress().trim().isEmpty()) {
            throw new RegraNegocioException("Endereço da garagem inválido");
        }
    }
}