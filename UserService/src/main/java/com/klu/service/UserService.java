
package com.klu.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klu.entity.User;
import com.klu.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            UserRepository repository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Register user
    public User createUser(User user) {

        if (repository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // New registrations get USER role
        user.setRole("USER");

        return repository.save(user);
    }

    // Login user and generate JWT token
    public String loginUser(String email, String password) {

        User user = repository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("Invalid email or password");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return jwtService.generateToken(
            user.getEmail(),
            user.getRole()
        );
    }

    // Get all users
    public List<User> getAllUsers() {
        return repository.findAll();
    }

    // Get user by ID
    public User getUserById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Find user by email
    public User getUserByEmail(String email) {
        return repository.findByEmail(email);
    }

    // Update user
    public User updateUser(Long id, User user) {

        User existing = repository.findById(id).orElse(null);

        if (existing == null) {
            return null;
        }

        existing.setName(user.getName());
        existing.setEmail(user.getEmail());

        // Encrypt password if a new password is provided
        if (user.getPassword() != null &&
                !user.getPassword().isBlank()) {

            existing.setPassword(
                passwordEncoder.encode(user.getPassword())
            );
        }

        // Do not allow normal updates to change roles
        return repository.save(existing);
    }

    // Delete user
    public boolean deleteUser(Long id) {

        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}
