package com.adityaraj.distributed_lovable.account_service.service.implementation;


import com.adityaraj.distributed_lovable.account_service.dto.auth.AuthResponse;
import com.adityaraj.distributed_lovable.account_service.dto.auth.LoginRequest;
import com.adityaraj.distributed_lovable.account_service.dto.auth.SignupRequest;
import com.adityaraj.distributed_lovable.account_service.entity.AppUser;
import com.adityaraj.distributed_lovable.account_service.mapper.AppUserMapper;
import com.adityaraj.distributed_lovable.account_service.repository.AppUserRepository;
import com.adityaraj.distributed_lovable.account_service.service.contract.AuthService;
import com.adityaraj.distributed_lovable.common_lib.error.AppBadRequestException;
import com.adityaraj.distributed_lovable.common_lib.security.AuthUtil;
import com.adityaraj.distributed_lovable.common_lib.security.JwtUserPrincipal;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthServiceImpl implements AuthService {
    // =====================================================================================================================
    AppUserRepository appUserRepository;
    AppUserMapper appUserMapper;
    PasswordEncoder passwordEncoder;
    AuthenticationManager authenticationManager;
    AuthUtil authUtil;
    // =====================================================================================================================

    @Override
    public AuthResponse signup(SignupRequest request) {
        if(appUserRepository.existsByUsername(request.username())) {
            log.info("Signup failed: Username {} already exists", request.username());
            throw new AppBadRequestException("Username already exists with username: " + request.username());
        }
        AppUser appUser = appUserMapper.toEntity(request);
        appUser.setPassword(passwordEncoder.encode(request.password()));
        AppUser savedAppUser = appUserRepository.save(appUser);
        JwtUserPrincipal jwtUserPrincipal = new JwtUserPrincipal(savedAppUser.getId(), savedAppUser.getName(),
                savedAppUser.getUsername(), savedAppUser.getPassword(), new ArrayList<>());
        String token = authUtil.generateAccessToken(jwtUserPrincipal);
        return new AuthResponse(token, appUserMapper.toAppUserProfileResponse(jwtUserPrincipal));

    }
    //-x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x--x-x-x-x-x-x-x-x-x-x-x-x-x-
    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        JwtUserPrincipal user = (JwtUserPrincipal) authentication.getPrincipal();
        String token = authUtil.generateAccessToken(user);
        return new AuthResponse(token, appUserMapper.toAppUserProfileResponse(user));
    }

    // =====================================================================================================================
}
