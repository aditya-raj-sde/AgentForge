package com.adityaraj.distributed_lovable.account_service.service.contract;


import com.adityaraj.distributed_lovable.account_service.dto.auth.AuthResponse;
import com.adityaraj.distributed_lovable.account_service.dto.auth.LoginRequest;
import com.adityaraj.distributed_lovable.account_service.dto.auth.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);
    AuthResponse login(LoginRequest request);

}
