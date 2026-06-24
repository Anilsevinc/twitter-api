package com.twitter.api.service;

import com.twitter.api.dto.request.LoginRequest;
import com.twitter.api.dto.request.RegisterRequest;
import com.twitter.api.dto.response.UserResponse;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ConflictException;
import com.twitter.api.exception.ResourceNotFoundException;
import com.twitter.api.exception.UnauthorizedException;
import com.twitter.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_shouldCreateUser_whenCredentialsAreValid() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("anil");
        request.setEmail("anil@test.com");
        request.setPassword("password123");

        when(userRepository.existsByUsername("anil")).thenReturn(false);
        when(userRepository.existsByEmail("anil@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.register(request);

        assertThat(response.getUsername()).isEqualTo("anil");
        assertThat(response.getEmail()).isEqualTo("anil@test.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowConflict_whenUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("anil");
        request.setEmail("anil@test.com");
        request.setPassword("password123");

        when(userRepository.existsByUsername("anil")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Username already exists");
    }

    @Test
    void authenticate_shouldReturnUser_whenCredentialsAreValid() {
        LoginRequest request = new LoginRequest();
        request.setUsername("anil");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("anil");
        user.setPassword("encoded-password");

        when(userRepository.findByUsername("anil")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);

        User result = userService.authenticate(request);

        assertThat(result.getUsername()).isEqualTo("anil");
    }

    @Test
    void authenticate_shouldThrowUnauthorized_whenPasswordIsInvalid() {
        LoginRequest request = new LoginRequest();
        request.setUsername("anil");
        request.setPassword("wrong");

        User user = new User();
        user.setUsername("anil");
        user.setPassword("encoded-password");

        when(userRepository.findByUsername("anil")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> userService.authenticate(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid username or password");
    }

    @Test
    void findUserById_shouldThrowNotFound_whenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }
}
