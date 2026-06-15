package org.example.okanetransfert.security;

import org.example.okanetransfert.entity.User;
import org.example.okanetransfert.repository.ClientRepository;
import org.example.okanetransfert.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository clientRepository;

    public CurrentUserService(UserRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public User getCurrentClient() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated");
        }

        String email = authentication.getName();

        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user is not a client"));
    }

    public Long getCurrentClientId() {
        return getCurrentClient().getId();
    }
}
