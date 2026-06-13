package org.example.okanetransfert.service;



import org.example.okanetransfert.dto.request.AdminCreateUserRequestDTO;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.UserResponseDTO;
import org.example.okanetransfert.enums.RoleUser;

import java.util.List;

public interface AdminService {

    UserResponseDTO createUser(AdminCreateUserRequestDTO request);

    List<UserResponseDTO> getAllUsers();

    List<UserResponseDTO> getUsersByRole(RoleUser role);

    UserResponseDTO getUserById(Long id);

    UserResponseDTO updateUser(Long id, UpdateUserRequestDTO request);

    void deleteUser(Long id);

    void activateUser(Long id);

    void deactivateUser(Long id);
}
