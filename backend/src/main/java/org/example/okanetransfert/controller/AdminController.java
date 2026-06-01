package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.AdminCreateUserRequestDTO;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.UserResponseDTO;
import org.example.okanetransfert.enums.RoleUser;
import org.example.okanetransfert.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/users")
    public UserResponseDTO createUser(
            @Valid @RequestBody AdminCreateUserRequestDTO request
    ) {
        return adminService.createUser(request);
    }

    @GetMapping("/users")
    public List<UserResponseDTO> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping("/users/by-role")
    public List<UserResponseDTO> getUsersByRole(
            @RequestParam("role") RoleUser role
    ) {
        return adminService.getUsersByRole(role);
    }

    @GetMapping("/users/{id}")
    public UserResponseDTO getUserById(
            @PathVariable("id") Long id
    ) {
        return adminService.getUserById(id);
    }

    @PutMapping("/users/{id}")
    public UserResponseDTO updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateUserRequestDTO request
    ) {
        return adminService.updateUser(id, request);
    }

    @PatchMapping("/users/{id}/activate")
    public void activateUser(
            @PathVariable("id") Long id
    ) {
        adminService.activateUser(id);
    }

    @PatchMapping("/users/{id}/deactivate")
    public void deactivateUser(
            @PathVariable("id") Long id
    ) {
        adminService.deactivateUser(id);
    }


}