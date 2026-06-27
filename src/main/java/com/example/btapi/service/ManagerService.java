package com.example.btapi.service;

import com.example.btapi.exception.RegraNegocioException;
import com.example.btapi.model.entity.Manager;
import com.example.btapi.model.repository.ManagerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ManagerService {

    private final ManagerRepository repository;

    public ManagerService(ManagerRepository repository) {
        this.repository = repository;
    }

    public List<Manager> getManagers() {
        return repository.findAll();
    }

    public Optional<Manager> getManagerById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Manager salvar(Manager manager) {
        validar(manager);
        return repository.save(manager);
    }

    @Transactional
    public void excluir(Manager manager) {
        Objects.requireNonNull(manager.getId());
        repository.delete(manager);
    }

    public void validar(Manager manager) {
        if (manager.getNome() == null || manager.getNome().trim().isEmpty()) {
            throw new RegraNegocioException("Nome inválido");
        }

        if (manager.getCpf() == null || manager.getCpf().trim().isEmpty()) {
            throw new RegraNegocioException("CPF inválido");
        }

        if (manager.getEmail() == null || manager.getEmail().trim().isEmpty()) {
            throw new RegraNegocioException("Email inválido");
        }
    }
}