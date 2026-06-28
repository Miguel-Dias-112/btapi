package com.example.btapi.model.repository;
import com.example.btapi.model.entity.Usr;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Usr, Long> {

    Optional<Usr> findByLogin(String login);
}