package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ChangePasswordRequestDTO;
import org.example.okanetransfert.entity.User;
import org.example.okanetransfert.repository.UserRepository;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.AccountService;
import org.example.okanetransfert.service.RefreshTokenService;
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
    private final RefreshTokenService refreshTokenService;

    @Override
    public void changePassword(
            CustomUserDetails currentUser,
            ChangePasswordRequestDTO request
    ) {
        /*
         * The user must be authenticated to change their password.
         */
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }

        /*
         * The new password and confirmation password must match.
         */
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("New password and confirmation password do not match");
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        /*
         * Check if the old password is correct.
         */
        boolean currentPasswordValid = passwordEncoder.matches(
                request.getOldPassword(),
                user.getPassword()
        );

        if (!currentPasswordValid) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        /*
         * Prevent using the same password again.
         */
        boolean samePassword = passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword()
        );

        if (samePassword) {
            throw new RuntimeException("New password must be different from the old password");
        }

        /*
         * Save the new encoded password.
         */
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        /*
         * Security rule:
         * after changing password, revoke all refresh tokens.
         * The user will have to log in again.
         */
        refreshTokenService.revokeAllUserRefreshTokens(user);
    }
}