package com.example.btapi.model.repository;

import com.example.btapi.model.entity.Route;
import com.example.btapi.model.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByRouteId(Long RouteID);
}