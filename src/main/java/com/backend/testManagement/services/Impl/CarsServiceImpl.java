package com.backend.testManagement.services.Impl;

import com.backend.testManagement.dto.CarsDTO;
import com.backend.testManagement.dto.CarsDTOSave;
import com.backend.testManagement.dto.CommonResponseDTO;
import com.backend.testManagement.exceptions.BadRequestException;
import com.backend.testManagement.exceptions.EntityNotFoundException;
import com.backend.testManagement.exceptions.InternalServerErrorException;
import com.backend.testManagement.mapper.CarsMapper;
import com.backend.testManagement.model.Cars;
import com.backend.testManagement.repository.CarsRepository;
import com.backend.testManagement.services.CarsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class CarsServiceImpl implements CarsService {
    private static final Logger logger = Logger.getLogger(CarsServiceImpl.class.getName());

    private final CarsRepository CarsRepository;
    private final CarsMapper CarsMapper;

    @Autowired
    public CarsServiceImpl(CarsRepository CarsRepository, CarsMapper CarsMapper) {
        this.CarsRepository = CarsRepository;
        this.CarsMapper = CarsMapper;
    }


    @Transactional
    public CarsDTO saveCars(CarsDTOSave CarsDTO) {
        try {
            Cars Cars = CarsMapper.mapToEntity(CarsDTO);
            Cars savedCars = CarsRepository.save(Cars);
            return CarsMapper.mapToDTO(savedCars);
        } catch (DataAccessException ex) {
            logAndThrowInternalServerError("Error saving Cars", ex);
            return null;
        } catch (BadRequestException ex) {
            logAndThrowBadRequest("Invalid request: " + ex.getMessage());
            return null;
        }
    }


    @Transactional
    public CarsDTO updateCars(String id, CarsDTOSave CarsDTO) {
        Cars existingCars = findCarsById(id);
        existingCars.setName(CarsDTO.getName());
        existingCars.setLastname(CarsDTO.getLastname());
        Cars updatedCars = CarsRepository.save(existingCars);
        logger.info("Cars updated successfully: " + id);
        return CarsMapper.mapToDTO(updatedCars);
    }


    @Override
    @Transactional
    public Cars deleteCars(String id) {
        try {
            // Find the existing Cars by id
            Cars existingCars = findCarsById(id);

            // Delete the Cars from the repository
            CarsRepository.delete(existingCars);

            // Log the successful deletion
            logger.info("Cars deleted successfully: " + id);
            return existingCars;
        } catch (DataAccessException ex) {
            logAndThrowInternalServerError("Error deleting Cars", ex);
        } catch (EntityNotFoundException ex) {
            logAndThrowEntityNotFoundException("Cars not found: " + id);
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CommonResponseDTO<CarsDTO> getAllCarss(int pageNo, int pageSize, String sortBy, String sortDirection) {
        Sort sort = Sort.by(sortBy);
        if ("desc".equalsIgnoreCase(sortDirection)) {
            sort = sort.descending();
        }
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Cars> CarsPage = CarsRepository.findAll(pageable);
        if (CarsPage.isEmpty()) {
            logAndThrowEntityNotFoundException("No Carss found");
        }
        List<CarsDTO> CarsDTOs = CarsPage.getContent().stream()
                .map(CarsMapper::mapToDTO)
                .collect(Collectors.toList());
        return buildCommonResponse(CarsDTOs, CarsPage);
    }

    @Override
    public Cars findCarsById(String id) {
        return CarsRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warning("Cars not found: " + id);
                    return new EntityNotFoundException("Cars not found");
                });
    }

    private void logAndThrowEntityNotFoundException(String message) {
        logger.warning(message);
        throw new EntityNotFoundException(message);
    }

    private void logAndThrowInternalServerError(String message, Exception ex) {
        logger.severe(message + ": " + ex.getMessage());
        throw new InternalServerErrorException(message);
    }

    private void logAndThrowBadRequest(String message) {
        logger.warning(message);
        throw new BadRequestException(message);
    }

    private CommonResponseDTO<CarsDTO> buildCommonResponse(List<CarsDTO> CarsDTOs, Page<Cars> CarsPage) {

        return CommonResponseDTO.<CarsDTO>builder()
                .list(CarsDTOs)
                .totalItems(CarsPage.getTotalElements())
                .currentPage(CarsPage.getNumber())
                .pageNumber(CarsPage.getNumber())
                .pageSize(CarsPage.getSize())
                .build();

    }

}
