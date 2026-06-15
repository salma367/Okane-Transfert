package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.request.AdminCreateUserRequestDTO;
import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.response.AdminResponseDTO;
import org.example.okanetransfert.dto.response.AgentResponseDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.UserResponseDTO;
import org.example.okanetransfert.entity.*;
import org.example.okanetransfert.enums.RoleUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {


    // converting Entity to Response DTO


    public UserResponseDTO toUserResponseDTO(User user) {
        if (user == null) {
            return null;
        }

        if (user instanceof Agent) {
            return toAgentResponseDTO((Agent) user);
        }

        if (user instanceof Client) {
            return toClientResponseDTO((Client) user);
        }

        if (user instanceof Admin) {
            return toAdminResponseDTO((Admin) user);
        }

        UserResponseDTO dto = new UserResponseDTO();
        mapBaseUserFieldsToResponse(user, dto);

        return dto;
    }

    public AgentResponseDTO toAgentResponseDTO(Agent agent) {
        if (agent == null) {
            return null;
        }

        AgentResponseDTO dto = new AgentResponseDTO();
        mapBaseUserFieldsToResponse(agent, dto);
        dto.setAgentCode(agent.getAgentCode());
        if (agent.getAgency() != null) {
            dto.setAgencyId(agent.getAgency().getId());
            dto.setAgencyName(agent.getAgency().getName());
            dto.setAgencyActive(agent.getAgency().isActive());
        }

        return dto;
    }

    public ClientResponseDTO toClientResponseDTO(Client client) {
        if (client == null) {
            return null;
        }

        ClientResponseDTO dto = new ClientResponseDTO();
        mapBaseUserFieldsToResponse(client, dto);
        dto.setCin(client.getCin());

        return dto;
    }

    public AdminResponseDTO toAdminResponseDTO(Admin admin) {
        if (admin == null) {
            return null;
        }

        AdminResponseDTO dto = new AdminResponseDTO();
        mapBaseUserFieldsToResponse(admin, dto);

        return dto;
    }

    private void mapBaseUserFieldsToResponse(User user, UserResponseDTO dto) {
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setStatus(user.getStatus());

        if (user.getRole() != null) {
            dto.setRole(user.getRole().name());
        }

        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
    }


     //converting  Request DTO to Entity


    public Agent toAgentEntityFromAdminRequest(
            AdminCreateUserRequestDTO request,
            String encodedPassword,
            Agency agency
    ) {
        Agent agent = new Agent();

        mapBaseRequestFieldsToEntity(agent, request, encodedPassword);

        agent.setRole(RoleUser.AGENT);
        agent.setAgentCode(request.getAgentCode());
        agent.setAgency(agency);

        return agent;
    }

    public Client toClientEntityFromAdminRequest(
            AdminCreateUserRequestDTO request,
            String encodedPassword
    ) {
        Client client = new Client();

        mapBaseRequestFieldsToEntity(client, request, encodedPassword);
        client.setRole(RoleUser.CLIENT);
        client.setCin(request.getCin());

        return client;
    }

    public Admin toAdminEntityFromAdminRequest(
            AdminCreateUserRequestDTO request,
            String encodedPassword
    ) {
        Admin admin = new Admin();

        mapBaseRequestFieldsToEntity(admin, request, encodedPassword);
        admin.setRole(RoleUser.ADMIN);

        return admin;
    }

    public Client toClientEntityFromRegisterRequest(
            ClientRegisterRequestDTO request,
            String encodedPassword
    ) {
        Client client = new Client();

        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setEmail(request.getEmail());
        client.setPassword(encodedPassword);
        client.setPhoneNumber(request.getPhoneNumber());
        client.setStatus(true);
        client.setRole(RoleUser.CLIENT);
        client.setCin(request.getCin());

        return client;
    }

    private void mapBaseRequestFieldsToEntity(
            User user,
            AdminCreateUserRequestDTO request,
            String encodedPassword
    ) {
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setPhoneNumber(request.getPhoneNumber());
        user.setStatus(request.getStatus() != null ? request.getStatus() : true);
    }
}
