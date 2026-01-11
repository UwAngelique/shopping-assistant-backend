package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.service.EmployeeService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Add employee
    @PostMapping
    public ResponseEntity<?> addEmployee(@RequestBody AddEmployeeRequest request) {
        if (request.getSellerId() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Seller ID is required"));
        }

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
            User employee = employeeService.addEmployee(
                    request.getSellerId(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getName(),
                    request.getEmployeeRole(),
                    request.getPhone()
            );

            // Don't send password back
            UserResponse response = createUserResponse(employee);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Employee added successfully",
                            "employee", response
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Get all employees of a seller
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<?> getEmployees(@PathVariable Long sellerId) {
        try {
            List<User> employees = employeeService.getEmployees(sellerId);
            List<UserResponse> response = employees.stream()
                    .map(this::createUserResponse)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Update employee
    @PutMapping("/{employeeId}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable Long employeeId,
            @RequestBody UpdateEmployeeRequest request) {
        if (request.getSellerId() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Seller ID is required"));
        }

        try {
            User employee = employeeService.updateEmployee(
                    request.getSellerId(),
                    employeeId,
                    request.getName(),
                    request.getEmployeeRole(),
                    request.getPhone()
            );

            UserResponse response = createUserResponse(employee);

            return ResponseEntity.ok(Map.of(
                    "message", "Employee updated successfully",
                    "employee", response
            ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Update employee password
    @PutMapping("/{employeeId}/password")
    public ResponseEntity<?> updateEmployeePassword(
            @PathVariable Long employeeId,
            @RequestBody UpdatePasswordRequest request) {
        if (request.getSellerId() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Seller ID is required"));
        }

        if (request.getNewPassword() == null || request.getNewPassword().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "New password is required"));
        }

        try {
            employeeService.updateEmployeePassword(
                    request.getSellerId(),
                    employeeId,
                    request.getNewPassword()
            );

            return ResponseEntity.ok(Map.of("message", "Employee password updated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Delete employee
    @DeleteMapping("/{employeeId}")
    public ResponseEntity<?> deleteEmployee(
            @PathVariable Long employeeId,
            @RequestParam Long sellerId) {
        try {
            employeeService.deleteEmployee(sellerId, employeeId);
            return ResponseEntity.ok(Map.of("message", "Employee deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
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
        if (user.getEmployer() != null) {
            UserResponse employerResponse = new UserResponse();
            employerResponse.setId(user.getEmployer().getId());
            employerResponse.setName(user.getEmployer().getName());
            employerResponse.setEmail(user.getEmployer().getEmail());
            response.setEmployer(employerResponse);
        }
        return response;
    }

    // Request/Response classes
    public static class AddEmployeeRequest {
        private Long sellerId;
        private String email;
        private String password;
        private String name;
        private String employeeRole; // OWNER, MANAGER, STAFF
        private String phone;

        // Getters and setters
        public Long getSellerId() { return sellerId; }
        public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmployeeRole() { return employeeRole; }
        public void setEmployeeRole(String employeeRole) { this.employeeRole = employeeRole; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class UpdateEmployeeRequest {
        private Long sellerId;
        private String name;
        private String employeeRole;
        private String phone;

        // Getters and setters
        public Long getSellerId() { return sellerId; }
        public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmployeeRole() { return employeeRole; }
        public void setEmployeeRole(String employeeRole) { this.employeeRole = employeeRole; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class UpdatePasswordRequest {
        private Long sellerId;
        private String newPassword;

        // Getters and setters
        public Long getSellerId() { return sellerId; }
        public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }

    public static class UserResponse {
        private Long id;
        private String email;
        private String name;
        private String phone;
        private String address;
        private String role;
        private String employeeRole;
        private UserResponse employer;

        // Getters and setters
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
        public UserResponse getEmployer() { return employer; }
        public void setEmployer(UserResponse employer) { this.employer = employer; }
    }
}

