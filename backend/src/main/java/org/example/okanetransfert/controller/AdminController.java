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

    // create a user by explicitely providing the role
    @PostMapping("/users")
    public UserResponseDTO createUser(
            @Valid @RequestBody AdminCreateUserRequestDTO request
    ) {
        return adminService.createUser(request);
    }

    // display all users
    @GetMapping("/users")
    public List<UserResponseDTO> getAllUsers() {
        return adminService.getAllUsers();
    }
    // display users by role
    @GetMapping("/users/by-role")
    public List<UserResponseDTO> getUsersByRole(
            @RequestParam("role") RoleUser role
    ) {
        return adminService.getUsersByRole(role);
    }

    // get a specific user by their id
    @GetMapping("/users/{id}")
    public UserResponseDTO getUserById(
            @PathVariable("id") Long id
    ) {
        return adminService.getUserById(id);
    }

    // update a user
    @PutMapping("/users/{id}")
    public UserResponseDTO updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateUserRequestDTO request
    ) {
        return adminService.updateUser(id, request);
    }

    // delete a user
    @DeleteMapping("/users/{id}")
    public void deleteUser(
            @PathVariable("id") Long id
    ) {
        adminService.deleteUser(id);
    }

    // set a user's staatus as true
    @PatchMapping("/users/{id}/activate")
    public void activateUser(
            @PathVariable("id") Long id
    ) {
        adminService.activateUser(id);
    }

    //set a user s status as false
    @PatchMapping("/users/{id}/deactivate")
    public void deactivateUser(
            @PathVariable("id") Long id
    ) {
        adminService.deactivateUser(id);
    }


}

//all tested
