
package com.klu.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klu.entity.User;
import com.klu.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@gmail.com");
        user.setPassword("password123");
        user.setRole("USER");
    }

    // Test 1: Successful registration
    @Test
    void testCreateUser() {
        when(repository.existsByEmail("test@gmail.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("password123"))
                .thenReturn("encryptedPassword");
        when(repository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("test@gmail.com");
        assertThat(result.getPassword()).isEqualTo("encryptedPassword");
        assertThat(result.getRole()).isEqualTo("USER");

        verify(repository).save(user);
    }

    // Test 2: Duplicate email
    @Test
    void testDuplicateEmail() {
        when(repository.existsByEmail("test@gmail.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(user))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Email already registered");

        verify(repository, never()).save(any(User.class));
    }

    // Test 3: Successful login
    @Test
    void testSuccessfulLogin() {
        user.setPassword("encryptedPassword");

        when(repository.findByEmail("test@gmail.com"))
                .thenReturn(user);
        when(passwordEncoder.matches("password123", "encryptedPassword"))
                .thenReturn(true);
        when(jwtService.generateToken("test@gmail.com", "USER"))
                .thenReturn("test.jwt.token");

        String token = userService.loginUser(
                "test@gmail.com", "password123");

        assertThat(token).isEqualTo("test.jwt.token");
    }

    // Test 4: Invalid login
    @Test
    void testInvalidLogin() {
        when(repository.findByEmail("test@gmail.com"))
                .thenReturn(user);
        when(passwordEncoder.matches("wrongPassword", "password123"))
                .thenReturn(false);

        assertThatThrownBy(() ->
                userService.loginUser("test@gmail.com", "wrongPassword"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid email or password");
    }

    // Test 5: Get all users
    @Test
    void testGetAllUsers() {
        when(repository.findAll())
                .thenReturn(Arrays.asList(user));

        assertThat(userService.getAllUsers())
                .hasSize(1)
                .contains(user);
    }

    // Test 6: Get user by ID
    @Test
    void testGetUserById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThat(userService.getUserById(1L))
                .isEqualTo(user);
    }

    // Test 7: Update user
    @Test
    void testUpdateUser() {
        User updatedUser = new User();
        updatedUser.setName("Updated User");
        updatedUser.setEmail("updated@gmail.com");

        when(repository.findById(1L))
                .thenReturn(Optional.of(user));
        when(repository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(1L, updatedUser);

        assertThat(result.getName()).isEqualTo("Updated User");
        assertThat(result.getEmail()).isEqualTo("updated@gmail.com");

        verify(repository).save(user);
    }

    // Test 8: Delete user
    @Test
    void testDeleteUser() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean result = userService.deleteUser(1L);

        assertThat(result).isTrue();
        verify(repository).deleteById(1L);
    }

    // Test 9: Delete nonexistent user
    @Test
    void testDeleteNonexistentUser() {
        when(repository.existsById(10L)).thenReturn(false);

        boolean result = userService.deleteUser(10L);

        assertThat(result).isFalse();
        verify(repository, never()).deleteById(10L);
    }
}
