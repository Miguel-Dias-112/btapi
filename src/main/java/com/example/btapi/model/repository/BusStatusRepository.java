package com.example.btapi.model.repository;
import com.example.btapi.model.entity.BusStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusStatusRepository extends JpaRepository<BusStatus, Long> {
}