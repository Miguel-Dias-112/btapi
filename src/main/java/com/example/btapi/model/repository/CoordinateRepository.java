package com.example.btapi.model.repository;

import com.example.btapi.model.entity.Coordinate;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoordinateRepository extends JpaRepository<Coordinate, Long> {
    List<Coordinate> findByRouteId(Long routeId);
    @Transactional
    void deleteByRouteId(Long routeId);
}