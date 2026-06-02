package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ChangePasswordRequestDTO;
import org.example.okanetransfert.entity.User;
import org.example.okanetransfert.repository.UserRepository;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.AccountService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void changePassword(
            CustomUserDetails currentUser,
            ChangePasswordRequestDTO request
    ) {
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }

        if (!request.getNewPassword().equals(request.getNewPassword())) {
            throw new RuntimeException("New password and confirmation password do not match");
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean currentPasswordValid = passwordEncoder.matches(
                request.getOldPassword(),
                user.getPassword()
        );

        if (!currentPasswordValid) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }
}
