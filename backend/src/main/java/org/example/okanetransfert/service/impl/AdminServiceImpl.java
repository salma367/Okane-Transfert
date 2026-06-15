package org.example.okanetransfert.service.impl;



import org.example.okanetransfert.dto.request.AdminCreateUserRequestDTO;
import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.UserResponseDTO;
import org.example.okanetransfert.entity.Admin;
import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.entity.Agency;
import org.example.okanetransfert.entity.Client;
import org.example.okanetransfert.entity.User;
import org.example.okanetransfert.enums.RoleUser;
import org.example.okanetransfert.mapper.UserMapper;
import org.example.okanetransfert.repository.AdminRepository;
import org.example.okanetransfert.repository.AgentRepository;
import org.example.okanetransfert.repository.AgencyRepository;
import org.example.okanetransfert.repository.ClientRepository;
import org.example.okanetransfert.repository.UserRepository;
import org.example.okanetransfert.service.AdminService;
import org.example.okanetransfert.service.RefreshTokenService;
import org.example.okanetransfert.service.CashRegisterService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final AgentRepository agentRepository;
    private final ClientRepository clientRepository;
    private final AgencyRepository agencyRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;;
    private final CashRegisterService cashRegisterService;

    public AdminServiceImpl(
            UserRepository userRepository,
            AdminRepository adminRepository,
            AgentRepository agentRepository,
            ClientRepository clientRepository,
            AgencyRepository agencyRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            CashRegisterService cashRegisterService
    ) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.agentRepository = agentRepository;
        this.clientRepository = clientRepository;
        this.agencyRepository = agencyRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.cashRegisterService = cashRegisterService;
    }

    @Override
    public UserResponseDTO createUser(AdminCreateUserRequestDTO request) {
        validateEmailNotUsed(request.getEmail());

        if (request.getRole() == null) {
            throw new RuntimeException("Role is required");
        }

        if (request.getRole() == RoleUser.AGENT) {
            return createAgentByAdmin(request);
        }

        if (request.getRole() == RoleUser.CLIENT) {
            return createClientByAdmin(request);
        }

        if (request.getRole() == RoleUser.ADMIN) {
            return createAdminByAdmin(request);
        }

        throw new RuntimeException("Unsupported role: " + request.getRole());
    }

    private UserResponseDTO createAgentByAdmin(AdminCreateUserRequestDTO request) {
        validateAgentCreation(request);

        Agency agency = agencyRepository.findById(request.getAgencyId())
                .orElseThrow(() -> new RuntimeException("Agency not found with id: " + request.getAgencyId()));

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Agent agent = userMapper.toAgentEntityFromAdminRequest(
                request,
                encodedPassword,
                agency
        );

        Agent savedAgent = agentRepository.save(agent);

        return userMapper.toAgentResponseDTO(savedAgent);
    }

    private UserResponseDTO createClientByAdmin(AdminCreateUserRequestDTO request) {
        validateClientCreation(request);

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Client client = userMapper.toClientEntityFromAdminRequest(
                request,
                encodedPassword
        );

        Client savedClient = clientRepository.save(client);

        return userMapper.toClientResponseDTO(savedClient);
    }

    private UserResponseDTO createAdminByAdmin(AdminCreateUserRequestDTO request) {
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Admin admin = userMapper.toAdminEntityFromAdminRequest(
                request,
                encodedPassword
        );

        Admin savedAdmin = adminRepository.save(admin);

        return userMapper.toAdminResponseDTO(savedAdmin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toUserResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByRole(RoleUser role) {
        return userRepository.findByRole(role)
                .stream()
                .map(userMapper::toUserResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        User user = findUserOrThrow(id);
        return userMapper.toUserResponseDTO(user);
    }

    @Override
    public UserResponseDTO updateUser(Long id, UpdateUserRequestDTO request) {
        User user = findUserOrThrow(id);

        updateCommonFields(user, request);
        updateSpecificFields(user, request);

        User savedUser = userRepository.save(user);
        handleAgentStatusChange(savedUser);

        return userMapper.toUserResponseDTO(savedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
    }

    @Override
    public void activateUser(Long id) {
        User user = findUserOrThrow(id);

        if (user instanceof Agent agent && agent.getAgency() != null && !agent.getAgency().isActive()) {
            throw new IllegalStateException("Cannot activate an agent whose agency is inactive");
        }

        user.setStatus(true);

        User savedUser = userRepository.save(user);
        reopenAgentCashRegistersIfReactivated(savedUser);
    }

    @Override
    public void deactivateUser(Long id) {
        /*
         * Deactivate the user account.
         * The user should not be able to refresh their session anymore.
         */
        User user = findUserOrThrow(id);

        user.setStatus(false);

        /*
         * Revoke all refresh tokens of this user.
         * This prevents the user from getting a new access token.
         */
        refreshTokenService.revokeAllUserRefreshTokens(user);
        User savedUser = userRepository.save(user);
        closeAgentCashRegistersIfInactive(savedUser);
    }

    private void handleAgentStatusChange(User user) {
        if (user instanceof Agent) {
            if (Boolean.FALSE.equals(user.getStatus())) {
                closeAgentCashRegistersIfInactive(user);
            } else {
                reopenAgentCashRegistersIfReactivated(user);
            }
        }
    }

    private void reopenAgentCashRegistersIfReactivated(User user) {
        if (user instanceof Agent && Boolean.TRUE.equals(user.getStatus())) {
            cashRegisterService.reopenCashRegistersForAgent(user.getId());
        }
    }

    private void closeAgentCashRegistersIfInactive(User user) {
        if (user instanceof Agent && Boolean.FALSE.equals(user.getStatus())) {
            cashRegisterService.closeOpenCashRegistersForAgent(user.getId());
        }
    }

    private void updateCommonFields(User user, UpdateUserRequestDTO request) {
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getStatus() != null) {
            if (Boolean.TRUE.equals(request.getStatus())
                    && user instanceof Agent agent
                    && agent.getAgency() != null
                    && !agent.getAgency().isActive()) {
                throw new IllegalStateException("Cannot activate an agent whose agency is inactive");
            }
            user.setStatus(request.getStatus());
        }

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            validateEmailNotUsed(request.getEmail());
            user.setEmail(request.getEmail());
        }
    }

    private void updateSpecificFields(User user, UpdateUserRequestDTO request) {
        if (user instanceof Agent) {
            Agent agent = (Agent) user;

            if (request.getAgentCode() != null && !request.getAgentCode().isBlank()) {
                if (!request.getAgentCode().equals(agent.getAgentCode())
                        && agentRepository.existsByAgentCode(request.getAgentCode())) {
                    throw new RuntimeException("Agent code already exists");
                }

                agent.setAgentCode(request.getAgentCode());
            }

            if (request.getAgencyId() != null) {
                Agency agency = agencyRepository.findById(request.getAgencyId())
                        .orElseThrow(() -> new RuntimeException("Agency not found with id: " + request.getAgencyId()));

                agent.setAgency(agency);
            }
        }

        if (user instanceof Client) {
            Client client = (Client) user;

            if (request.getCin() != null && !request.getCin().isBlank()) {
                if (!request.getCin().equals(client.getCin())
                        && clientRepository.existsByCin(request.getCin())) {
                    throw new RuntimeException("CIN already exists");
                }

                client.setCin(request.getCin());
            }
        }
    }

    private void validateAgentCreation(AdminCreateUserRequestDTO request) {
        if (request.getAgentCode() == null || request.getAgentCode().isBlank()) {
            request.setAgentCode(generateAgentCode());
        }

        if (agentRepository.existsByAgentCode(request.getAgentCode())) {
            throw new RuntimeException("Agent code already exists");
        }

        if (request.getAgencyId() == null) {
            throw new RuntimeException("Agency is required for agent");
        }
    }

    private String generateAgentCode() {
        long sequence = agentRepository.count() + 1;
        String code;

        do {
            code = String.format("AG-%04d", sequence++);
        } while (agentRepository.existsByAgentCode(code));

        return code;
    }

    private void validateClientCreation(AdminCreateUserRequestDTO request) {
        if (request.getCin() == null || request.getCin().isBlank()) {
            throw new RuntimeException("CIN is required for client");
        }

        if (clientRepository.existsByCin(request.getCin())) {
            throw new RuntimeException("CIN already exists");
        }
    }

    private void validateEmailNotUsed(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
}