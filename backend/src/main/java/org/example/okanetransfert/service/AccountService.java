package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.ChangePasswordRequestDTO;
import org.example.okanetransfert.security.CustomUserDetails;

public interface AccountService {

    void changePassword(CustomUserDetails currentUser, ChangePasswordRequestDTO request);
}
