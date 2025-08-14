package com.backend.testManagement.mapper;

import com.backend.testManagement.dto.UserDTO;
import com.backend.testManagement.dto.UserDTOSave;
import com.backend.testManagement.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDTO mapToDTO(User User) {
        return UserDTO.builder()
                .id(User.getId())
                .name(User.getName())
                .lastname(User.getLastname())
                .build();
    }

    public User mapToEntity(UserDTOSave UserDTO) {
        return User.builder()
                .name(UserDTO.getName())
                .lastname(UserDTO.getLastname())
                .build();
    }
}