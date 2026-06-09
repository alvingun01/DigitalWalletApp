package com.wallet.digitalwallet.service;

import com.wallet.digitalwallet.dto.RegisterRequest;
import com.wallet.digitalwallet.dto.RegisterResponse;
import com.wallet.digitalwallet.dto.UserResponse;
import com.wallet.digitalwallet.dto.ProfileUpdateRequest;
import com.wallet.digitalwallet.model.User;

public interface UserService {
    RegisterResponse registerUser(RegisterRequest request);
    UserResponse getProfile(User currentUser);
    UserResponse updateProfile(User currentUser, ProfileUpdateRequest updatedData);
}
