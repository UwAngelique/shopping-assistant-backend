package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.repository.UserRepository;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(String email, String password, String name) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Name is required");
        }

        User user = new User(email.trim().toLowerCase(), password.trim(), name.trim());
        return userRepository.save(user);
    }

    public User loginUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase());
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }

        User user = userOpt.get();
        
        // Simple password check (in production, use password hashing)
        if (!user.getPassword().equals(password.trim())) {
            throw new RuntimeException("Invalid email or password");
        }

        return user;
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
}

