package com.zakat.app.service;

import com.zakat.app.dto.request.LoginRequest;
import com.zakat.app.dto.request.RegisterRequest;
import com.zakat.app.dto.response.AuthResponse;
import com.zakat.app.entity.AssetCategory;
import com.zakat.app.entity.User;
import com.zakat.app.exception.BadRequestException;
import com.zakat.app.repository.AssetCategoryRepository;
import com.zakat.app.repository.UserRepository;
import com.zakat.app.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AssetCategoryRepository assetCategoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Attempting to register user with email: {}", request.getEmail());
        
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: email already exists: {}", request.getEmail());
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);
        log.info("User saved with ID: {}", user.getId());
        
        seedDefaultCategories(user);
        log.info("Default categories seeded for user: {}", user.getId());

        String token = jwtTokenProvider.generateToken(user.getEmail());
        log.info("Generated JWT token for user: {}", user.getEmail());

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
                
        log.info("User registration completed successfully for: {}", request.getEmail());
        return response;
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Attempting login for email: {}", request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: user not found with email: {}", request.getEmail());
                    return new BadRequestException("Invalid email or password");
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Login failed: invalid password for email: {}", request.getEmail());
            throw new BadRequestException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(user.getEmail());
        log.info("Login successful for user: {} (ID: {})", user.getEmail(), user.getId());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }

    private void seedDefaultCategories(User user) {
        List<AssetCategory> defaults = List.of(
                AssetCategory.builder().user(user).name("Cash & Bank").description("Cash, savings, bank accounts").zakatable(true).build(),
                AssetCategory.builder().user(user).name("Gold & Silver").description("Gold and silver jewelry, coins, bars").zakatable(true).build(),
                AssetCategory.builder().user(user).name("Stocks & Investments").description("Shares, mutual funds, ETFs").zakatable(true).build(),
                AssetCategory.builder().user(user).name("Business Inventory").description("Goods held for sale").zakatable(true).build(),
                AssetCategory.builder().user(user).name("Receivables").description("Money owed to you").zakatable(true).build(),
                AssetCategory.builder().user(user).name("Agricultural Produce").description("Crops and agricultural output").zakatable(true).build(),
                AssetCategory.builder().user(user).name("Livestock").description("Animals owned for trade or milk").zakatable(true).build()
        );

        assetCategoryRepository.saveAll(defaults);
    }
}
