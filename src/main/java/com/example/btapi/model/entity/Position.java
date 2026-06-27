package com.example.btapi.model.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

public class Position {
    private double latitude;
    private double longitude;
    @ManyToOne
    private Passenger passenger;
  
}
