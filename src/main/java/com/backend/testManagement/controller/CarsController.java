package com.backend.testManagement.controller;

import com.backend.testManagement.dto.CarsDTO;
import com.backend.testManagement.dto.CarsDTOSave;
import com.backend.testManagement.dto.CommonResponseDTO;
import com.backend.testManagement.model.Cars;
import com.backend.testManagement.services.CarsService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/Cars")
@Validated
public class CarsController {
    private final CarsService CarsService;

    @Autowired
    public CarsController(CarsService CarsService) {
        this.CarsService = CarsService;
    }

    @GetMapping(value = "/getAll")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all Carss")
    @ApiResponse(responseCode = "404", description = "No Carss found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<CommonResponseDTO<CarsDTO>> getAllCarss(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortProperty,
            @RequestParam(defaultValue = "asc") String order) {

        CommonResponseDTO<CarsDTO> responseDTO = CarsService.getAllCarss(page, size, sortProperty, order);
        return ResponseEntity.ok(responseDTO);

    }

    @PostMapping(value = "/save")
    @ApiResponse(responseCode = "201", description = "Cars created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<CarsDTO> saveCars(@RequestBody CarsDTOSave CarsDTO) {

        CarsDTO savedCarsDTO = CarsService.saveCars(CarsDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCarsDTO);

    }

    @PutMapping("/{id}")
    @ApiResponse(responseCode = "200", description = "Cars updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Cars not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<CarsDTO> updateCars(@PathVariable String id, @RequestBody CarsDTOSave CarsDTO) {

        CarsDTO updatedCarsDTO = CarsService.updateCars(id, CarsDTO);
        return ResponseEntity.ok(updatedCarsDTO);

    }

    @GetMapping("/{id}")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved Cars by ID")
    @ApiResponse(responseCode = "404", description = "Cars not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<Cars> findById(@PathVariable String id) {
        Cars CarsDTO = CarsService.findCarsById(id);
        return ResponseEntity.ok(CarsDTO);
    }
    @DeleteMapping(value = "/{id}")
    @ApiResponse(responseCode = "404", description = "Cars not found")
    @ApiResponse(responseCode = "200", description = "Successfully deleted Cars")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<Cars> deteleteCars(@PathVariable String id) {
        Cars CarsDTO = CarsService.deleteCars(id);
        return ResponseEntity.ok(CarsDTO);
    }
}