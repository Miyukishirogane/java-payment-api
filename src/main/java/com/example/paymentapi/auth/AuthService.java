package com.example.paymentapi.auth;

import com.example.paymentapi.auth.dto.*;
import com.example.paymentapi.common.exception.BadRequestException;
import com.example.paymentapi.user.*;
import com.example.paymentapi.wallet.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("EMAIL_ALREADY_EXISTS", "Email already exists");
        }
        OffsetDateTime now = OffsetDateTime.now();
        User user = userRepository.save(User.builder().email(request.email()).passwordHash(passwordEncoder.encode(request.password())).fullName(request.fullName()).role(UserRole.USER).status(UserStatus.ACTIVE).createdAt(now).updatedAt(now).build());
        walletRepository.save(Wallet.builder().userId(user.getId()).currency("VND").balance(BigDecimal.ZERO).createdAt(now).updatedAt(now).build());
        return new RegisterResponse(user.getId(), user.getEmail(), user.getFullName());
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseThrow(() -> new BadRequestException("INVALID_CREDENTIALS", "Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadRequestException("INVALID_CREDENTIALS", "Invalid credentials");
        }
        return new LoginResponse(jwtService.generate(user), "Bearer", jwtService.expirationSeconds());
    }
}
