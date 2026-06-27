package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.BusStatus;
import com.example.btapi.model.repository.BusStatusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class BusStatusService {

    private final BusStatusRepository repository;

    public BusStatusService(BusStatusRepository repository) {
        this.repository = repository;
    }

    public List<BusStatus> getBusStatuses() {
        return repository.findAll();
    }

    public Optional<BusStatus> getBusStatusById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public BusStatus salvar(BusStatus status) {
        validar(status);
        return repository.save(status);
    }

    @Transactional
    public void excluir(BusStatus status) {
        Objects.requireNonNull(status.getId());
        repository.delete(status);
    }

    public void validar(BusStatus status) {

        if (status.getDescription() == null || status.getDescription().trim().isEmpty()) {
            throw new RegraNegocioException("Descrição do status inválida");
        }
    }
}