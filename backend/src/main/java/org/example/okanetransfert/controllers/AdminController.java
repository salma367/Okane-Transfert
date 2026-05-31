package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.AdminCreateUserRequestDTO;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.UserResponseDTO;
import org.example.okanetransfert.enums.RoleUser;
import org.example.okanetransfert.services.interfaces.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(
            AdminService adminService
    ) {
        this.adminService = adminService;
    }

    /*
     * Admin creates AGENT / CLIENT / ADMIN from the same endpoint.
     *
     * Example:
     * POST /api/admin/users
     */
    @PostMapping("/users")
    public UserResponseDTO createUser(
            @Valid @RequestBody AdminCreateUserRequestDTO request
    ) {
        return adminService.createUser(request);
    }

    /*
     * Admin gets all users.
     *
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public List<UserResponseDTO> getAllUsers() {
        return adminService.getAllUsers();
    }

    /*
     * Admin gets users by role.
     *
     * Example:
     * GET /api/admin/users/by-role?role=AGENT
     * GET /api/admin/users/by-role?role=CLIENT
     */
    @GetMapping("/users/by-role")
    public List<UserResponseDTO> getUsersByRole(
            @RequestParam RoleUser role
    ) {
        return adminService.getUsersByRole(role);
    }

    /*
     * Admin gets one user by id.
     *
     * GET /api/admin/users/{id}
     */
    @GetMapping("/users/{id}")
    public UserResponseDTO getUserById(
            @PathVariable Long id
    ) {
        return adminService.getUserById(id);
    }

    /*
     * Admin updates common fields and specific fields:
     * - firstName
     * - lastName
     * - email
     * - phoneNumber
     * - status
     * - agentCode, agencyId if user is Agent
     * - cin if user is Client
     *
     * PUT /api/admin/users/{id}
     */
    @PutMapping("/users/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequestDTO request
    ) {
        return adminService.updateUser(id, request);
    }

    /*
     * Admin activates user.
     *
     * PATCH /api/admin/users/{id}/activate
     */
    @PatchMapping("/users/{id}/activate")
    public void activateUser(
            @PathVariable Long id
    ) {
        adminService.activateUser(id);
    }

    /*
     * Admin deactivates user.
     *
     * PATCH /api/admin/users/{id}/deactivate
     */
    @PatchMapping("/users/{id}/deactivate")
    public void deactivateUser(
            @PathVariable Long id
    ) {
        adminService.deactivateUser(id);
    }
}
