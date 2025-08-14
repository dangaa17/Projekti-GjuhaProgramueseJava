package com.backend.testManagement.repository;

import com.backend.testManagement.model.Cars;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarsRepository extends JpaRepository<Cars, String> {

}
