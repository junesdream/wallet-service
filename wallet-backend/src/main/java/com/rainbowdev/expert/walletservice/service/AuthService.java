package com.rainbowdev.expert.walletservice.service;

import com.rainbowdev.expert.walletservice.dto.*;
import com.rainbowdev.expert.walletservice.model.User;
import com.rainbowdev.expert.walletservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final WalletService walletService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        userRepository.save(new User(request.username(), passwordEncoder.encode(request.password())));
        walletService.createDemoWallet(request.username());
        return new AuthResponse(jwtService.generateToken(request.username()));
    }

    // Same answer for unknown user and wrong password, so nobody can probe for usernames.
    public AuthResponse login(LoginRequest request) {
        return userRepository.findByUsername(request.username())
                .filter(user -> passwordEncoder.matches(request.password(), user.getPasswordHash()))
                .map(user -> new AuthResponse(jwtService.generateToken(user.getUsername())))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));
    }
}
