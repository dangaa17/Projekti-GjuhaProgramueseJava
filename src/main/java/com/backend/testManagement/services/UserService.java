package com.backend.testManagement.services;

import com.backend.testManagement.dto.CommonResponseDTO;
import com.backend.testManagement.dto.UserDTO;
import com.backend.testManagement.dto.UserDTOSave;
import com.backend.testManagement.model.User;

import java.util.List;
import java.util.Map;

public interface UserService {
    CommonResponseDTO<UserDTO> getAllUsers(int pageNo, int pageSize, String sortBy, String sortDirection);
    UserDTO saveUser(UserDTOSave UserDTO);
    User findUserById(String id);
    User deleteUser(String id);
    UserDTO updateUser(String id,UserDTOSave UserDTO);


}
