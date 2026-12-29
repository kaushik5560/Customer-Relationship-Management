package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.auth.AuthResponse;
import com.skybrisk.crm.dto.auth.LoginRequest;
import com.skybrisk.crm.dto.auth.RegisterRequest;
import com.skybrisk.crm.exception.BadRequestException;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test Admin");
        req.setEmail("ADMIN@example.com");
        req.setPassword("secret123");
        req.setRole(Role.ADMIN);

        User saved = new User("Test Admin", "admin@example.com", "encoded", Role.ADMIN);
        saved.setId(1L);

        when(userRepository.existsByEmailIgnoreCase("admin@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(jwtService.generateToken(any(), eq(1L), eq("ADMIN"))).thenReturn("jwt-token");

        AuthResponse response = authService.register(req);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("admin@example.com", response.getUser().getEmail());
        assertEquals(Role.ADMIN, response.getUser().getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmailThrows() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Duplicate User");
        req.setEmail("dup@example.com");
        req.setPassword("secret123");
        req.setRole(Role.SALES);

        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_success() {
        LoginRequest req = new LoginRequest();
        req.setEmail("sales@example.com");
        req.setPassword("sales123");

        User user = new User("Sales User", "sales@example.com", "encoded", Role.SALES);
        user.setId(2L);

        when(userRepository.findByEmailIgnoreCase("sales@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(), eq(2L), eq("SALES"))).thenReturn("login-jwt");

        AuthResponse response = authService.login(req);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertEquals("login-jwt", response.getToken());
        assertEquals(Role.SALES, response.getUser().getRole());
    }
}
