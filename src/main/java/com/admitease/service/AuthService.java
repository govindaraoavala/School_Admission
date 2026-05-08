package com.admitease.service;

import com.admitease.dto.AuthResponse;
import com.admitease.dto.LoginRequest;
import com.admitease.dto.RegisterRequest;
import com.admitease.enums.Role;
import com.admitease.model.School;
import com.admitease.model.User;
import com.admitease.repository.SchoolRepository;
import com.admitease.repository.UserRepository;
import com.admitease.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        String jwtToken = jwtUtil.generateToken(user);
        
        return buildAuthResponse(user, jwtToken);
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        School school = null;
        boolean isNewSchool = false;
        
        if (request.getSchoolId() != null) {
            school = schoolRepository.findById(request.getSchoolId())
                    .orElseThrow(() -> new RuntimeException("School not found"));
        } else if (request.getSchoolName() != null && !request.getSchoolName().trim().isEmpty()) {
            school = School.builder()
                    .name(request.getSchoolName())
                    .city(request.getCity())
                    .build();
            school = schoolRepository.save(school);
            isNewSchool = true;
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .school(school)
                .role(isNewSchool ? Role.SCHOOL_ADMIN : Role.COUNSELOR)
                .isActive(true)
                .build();
                
        user = userRepository.save(user);
        String jwtToken = jwtUtil.generateToken(user);
        
        return buildAuthResponse(user, jwtToken);
    }
    
    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .schoolId(user.getSchool() != null ? user.getSchool().getId() : null)
                .schoolName(user.getSchool() != null ? user.getSchool().getName() : null)
                .build();
    }
}
