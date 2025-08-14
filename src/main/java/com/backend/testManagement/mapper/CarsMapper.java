package com.backend.testManagement.mapper;

import com.backend.testManagement.dto.CarsDTO;
import com.backend.testManagement.dto.CarsDTOSave;
import com.backend.testManagement.model.Cars;
import org.springframework.stereotype.Component;

@Component
public class CarsMapper {

    public CarsDTO mapToDTO(Cars Cars) {
        return CarsDTO.builder()
                .id(Cars.getId())
                .name(Cars.getName())
                .lastname(Cars.getLastname())
                .build();
    }

    public Cars mapToEntity(CarsDTOSave CarsDTO) {
        return Cars.builder()
                .name(CarsDTO.getName())
                .lastname(CarsDTO.getLastname())
                .build();
    }
}