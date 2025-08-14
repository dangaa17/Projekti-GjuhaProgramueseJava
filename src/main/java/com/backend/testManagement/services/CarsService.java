package com.backend.testManagement.services;

import com.backend.testManagement.dto.CarsDTO;
import com.backend.testManagement.dto.CarsDTOSave;
import com.backend.testManagement.dto.CommonResponseDTO;
import com.backend.testManagement.model.Cars;

public interface CarsService {
    CommonResponseDTO<CarsDTO> getAllCarss(int pageNo, int pageSize, String sortBy, String sortDirection);
    CarsDTO saveCars(CarsDTOSave CarsDTO);
    Cars findCarsById(String id);
    Cars deleteCars(String id);
    CarsDTO updateCars(String id,CarsDTOSave CarsDTO);


}
