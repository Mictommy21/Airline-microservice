
package com.tommy.user_service.service.impl;

import com.tommy.enums.UserRole;
import com.tommy.payload.response.dto.UserDTO;
import com.tommy.payload.response.request.AuthResponse;
import com.tommy.user_service.config.JwtProvider;
import com.tommy.user_service.mapper.UserMapper;
import com.tommy.user_service.model.User;
import com.tommy.user_service.repository.UserRepository;
import com.tommy.user_service.service.AuthService;
import com.tommy.user_service.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtProvider jwtProvider;

    @Override
    public AuthResponse signup(UserDTO req) throws Exception {

        User existingUser = userRepository.findByEmail(req.getEmail());

        if (existingUser != null) {
            throw new Exception("Email already registered");
        }

        if (req.getRole() == UserRole.ROLE_SYSTEM_ADMIN) {
            throw new Exception("You cannot signup system admin");
        }

        User newUser = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(req.getRole())
                .fullName(req.getFullName())
                .lastLogin(req.getLastLogin())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(newUser);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        null,
                        customUserDetailsService
                                .loadUserByUsername(savedUser.getEmail())
                                .getAuthorities()
                );

        String jwt = jwtProvider.generateToken(
                authentication,
                savedUser.getId()
        );

        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setUser(UserMapper.toDTO(savedUser));
        authResponse.setTitle("Welcome " + savedUser.getFullName());
        authResponse.setMessage("Registered Successfully!");

        return authResponse;
    }

    @Override
    public AuthResponse login(String email, String password)
            throws Exception {

        Authentication authentication = authenticate(email, password);

        User user = userRepository.findByEmail(email);

        user.setLastLogin(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        String jwt = jwtProvider.generateToken(
                authentication,
                user.getId()
        );

        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setUser(UserMapper.toDTO(user));
        authResponse.setTitle("Welcome Back" + user.getFullName());
        authResponse.setMessage("Login Successful!");

        return authResponse;
    }

    private Authentication authenticate(
            String email,
            String password
    ) throws Exception {

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(email);

        if (!passwordEncoder.matches(
                password,
                userDetails.getPassword()
        )) {
            throw new Exception("Invalid password!");
        }

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }
}
