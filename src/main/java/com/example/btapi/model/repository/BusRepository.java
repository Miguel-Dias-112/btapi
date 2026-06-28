package com.example.btapi.model.repository;
import com.example.btapi.model.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {
    List<Bus> findByDriverId(Long driverId);
    List<Bus> findByRouteId(Long routeId);
    List<Bus> findByGarageId(Long routeId);
    List<Bus> findByStatusId(Long statusId);
}