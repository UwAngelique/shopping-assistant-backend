package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.service.UserService;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email is required"));
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Password is required"));
        }

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Name is required"));
        }

        try {
            User user = userService.registerUser(
                    request.getEmail(),
                    request.getPassword(),
                    request.getName(),
                    request.getRole() != null ? request.getRole() : "BUYER",
                    request.getReferralCode()
            );

            // Don't send password back
            UserResponse response = createUserResponse(user);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "User registered successfully",
                            "user", response
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email is required"));
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Password is required"));
        }

        try {
            User user = userService.loginUser(request.getEmail(), request.getPassword());

            // Don't send password back
            UserResponse response = createUserResponse(user);

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "user", response
            ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Request/Response classes
    public static class UserRequest {
        private String email;
        private String password;
        private String name;
        private String phone;
        private String address;
        private String role;
        private String referralCode; // Optional: ref code from link e.g. ?ref=SHOP-ABC123

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getReferralCode() { return referralCode; }
        public void setReferralCode(String referralCode) { this.referralCode = referralCode; }
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class UserResponse {
        private Long id;
        private String email;
        private String name;
        private String phone;
        private String address;
        private String role;
        private String employeeRole;
        private String referralCode;
        private UserResponse employer;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getEmployeeRole() { return employeeRole; }
        public void setEmployeeRole(String employeeRole) { this.employeeRole = employeeRole; }
        public String getReferralCode() { return referralCode; }
        public void setReferralCode(String referralCode) { this.referralCode = referralCode; }
        public UserResponse getEmployer() { return employer; }
        public void setEmployer(UserResponse employer) { this.employer = employer; }
    }

    // Helper method to create user response without sensitive data
    private UserResponse createUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setName(user.getName());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());
        response.setRole(user.getRole());
        response.setEmployeeRole(user.getEmployeeRole());
        response.setReferralCode(user.getReferralCode());
        if (user.getEmployer() != null) {
            UserResponse employerResponse = new UserResponse();
            employerResponse.setId(user.getEmployer().getId());
            employerResponse.setName(user.getEmployer().getName());
            employerResponse.setEmail(user.getEmployer().getEmail());
            response.setEmployer(employerResponse);
        }
        return response;
    }
}

