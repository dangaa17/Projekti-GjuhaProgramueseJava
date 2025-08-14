package com.backend.testManagement.services.Impl;

import com.backend.testManagement.dto.CommonResponseDTO;
import com.backend.testManagement.dto.UserDTO;
import com.backend.testManagement.dto.UserDTOSave;
import com.backend.testManagement.dto.ValidationUtilsDTO;
import com.backend.testManagement.exceptions.BadRequestException;
import com.backend.testManagement.exceptions.EntityNotFoundException;
import com.backend.testManagement.exceptions.InternalServerErrorException;
import com.backend.testManagement.mapper.UserMapper;
import com.backend.testManagement.model.User;
import com.backend.testManagement.repository.UserRepository;
import com.backend.testManagement.services.UserService;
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
public class UserServiceImpl implements UserService {
    private static final Logger logger = Logger.getLogger(UserServiceImpl.class.getName());

    private final UserRepository UserRepository;
    private final UserMapper UserMapper;

    @Autowired
    public UserServiceImpl(UserRepository UserRepository, UserMapper UserMapper) {
        this.UserRepository = UserRepository;
        this.UserMapper = UserMapper;
    }

    @Override
    @Transactional
    public UserDTO saveUser(UserDTOSave UserDTO) {
        try {
            User User = UserMapper.mapToEntity(UserDTO);
            User savedUser = UserRepository.save(User);
            return UserMapper.mapToDTO(savedUser);
        } catch (DataAccessException ex) {
            logAndThrowInternalServerError("Error saving User", ex);
            return null;
        } catch (BadRequestException ex) {
            logAndThrowBadRequest("Invalid request: " + ex.getMessage());
            return null;
        }
    }

    @Override
    @Transactional
    public UserDTO updateUser(String id, UserDTOSave UserDTO) {
        User existingUser = findUserById(id);
        existingUser.setName(UserDTO.getName());
        existingUser.setLastname(UserDTO.getLastname());
        User updatedUser = UserRepository.save(existingUser);
        logger.info("User updated successfully: " + id);
        return UserMapper.mapToDTO(updatedUser);
    }


    @Override
    @Transactional
    public User deleteUser(String id) {
        try {
            // Find the existing User by id
            User existingUser = findUserById(id);

            // Delete the User from the repository
            UserRepository.delete(existingUser);

            // Log the successful deletion
            logger.info("User deleted successfully: " + id);
            return existingUser;
        } catch (DataAccessException ex) {
            logAndThrowInternalServerError("Error deleting User", ex);
        } catch (EntityNotFoundException ex) {
            logAndThrowEntityNotFoundException("User not found: " + id);
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public CommonResponseDTO<UserDTO> getAllUsers(int pageNo, int pageSize, String sortBy, String sortDirection) {
        ValidationUtilsDTO.validatePageParameters(pageNo, pageSize);
        Sort sort = Sort.by(sortBy);
        if ("desc".equalsIgnoreCase(sortDirection)) {
            sort = sort.descending();
        }
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<User> UserPage = UserRepository.findAll(pageable);
        if (UserPage.isEmpty()) {
            logAndThrowEntityNotFoundException("No Users found");
        }
        List<UserDTO> UserDTOs = UserPage.getContent().stream()
                .map(UserMapper::mapToDTO)
                .collect(Collectors.toList());
        return buildCommonResponse(UserDTOs, UserPage);
    }

    @Override
    public User findUserById(String id) {
        return UserRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warning("User not found: " + id);
                    return new EntityNotFoundException("User not found");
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

    private CommonResponseDTO<UserDTO> buildCommonResponse(List<UserDTO> UserDTOs, Page<User> UserPage) {

        return CommonResponseDTO.<UserDTO>builder()
                .list(UserDTOs)
                .totalItems(UserPage.getTotalElements())
                .currentPage(UserPage.getNumber())
                .pageNumber(UserPage.getNumber())
                .pageSize(UserPage.getSize())
                .build();

    }

}
