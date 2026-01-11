package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final UserRepository userRepository;

    public EmployeeService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Add employee - only sellers can add employees
    public User addEmployee(Long sellerId, String email, String password, String name, String employeeRole, String phone) {
        // Validate seller exists and is a seller
        Optional<User> sellerOpt = userRepository.findById(sellerId);
        if (sellerOpt.isEmpty()) {
            throw new RuntimeException("Seller not found");
        }

        User seller = sellerOpt.get();
        if (!"SELLER".equals(seller.getRole())) {
            throw new RuntimeException("Only sellers can add employees");
        }

        // Validate employee role
        List<String> validEmployeeRoles = List.of("OWNER", "MANAGER", "STAFF");
        if (employeeRole == null || employeeRole.trim().isEmpty()) {
            employeeRole = "STAFF"; // Default to STAFF
        } else {
            employeeRole = employeeRole.toUpperCase();
            if (!validEmployeeRoles.contains(employeeRole)) {
                throw new RuntimeException("Invalid employee role. Must be one of: " + String.join(", ", validEmployeeRoles));
            }
        }

        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        // Validate inputs
        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Name is required");
        }

        // Create employee user
        User employee = new User(email.trim().toLowerCase(), password.trim(), name.trim(), "SELLER");
        employee.setEmployer(seller);
        employee.setEmployeeRole(employeeRole);
        employee.setPhone(phone);

        return userRepository.save(employee);
    }

    // Get all employees of a seller
    public List<User> getEmployees(Long sellerId) {
        // Validate seller exists
        Optional<User> sellerOpt = userRepository.findById(sellerId);
        if (sellerOpt.isEmpty()) {
            throw new RuntimeException("Seller not found");
        }

        User seller = sellerOpt.get();
        
        // Get actual seller ID (if user is an employee, get their employer's ID)
        Long actualSellerId;
        if (seller.isEmployee()) {
            if (seller.getEmployer() == null) {
                throw new RuntimeException("Invalid employee data: employer not found");
            }
            actualSellerId = seller.getEmployer().getId();
        } else if ("SELLER".equals(seller.getRole())) {
            actualSellerId = sellerId;
        } else {
            throw new RuntimeException("Only sellers or employees can view employees");
        }

        return userRepository.findByEmployerId(actualSellerId);
    }

    // Update employee
    public User updateEmployee(Long sellerId, Long employeeId, String name, String employeeRole, String phone) {
        // Validate seller exists
        Optional<User> sellerOpt = userRepository.findById(sellerId);
        if (sellerOpt.isEmpty()) {
            throw new RuntimeException("Seller not found");
        }

        User seller = sellerOpt.get();
        
        // Get actual seller ID (if user is an employee, get their employer's ID)
        Long actualSellerId;
        if (seller.isEmployee()) {
            if (seller.getEmployer() == null) {
                throw new RuntimeException("Invalid employee data: employer not found");
            }
            actualSellerId = seller.getEmployer().getId();
        } else if ("SELLER".equals(seller.getRole())) {
            actualSellerId = sellerId;
        } else {
            throw new RuntimeException("Only sellers or employees can update employees");
        }

        // Validate employee exists and belongs to seller
        Optional<User> employeeOpt = userRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            throw new RuntimeException("Employee not found");
        }

        User employee = employeeOpt.get();
        if (employee.getEmployer() == null || !employee.getEmployer().getId().equals(actualSellerId)) {
            throw new RuntimeException("Employee does not belong to this seller");
        }

        // Validate employee role if provided
        if (employeeRole != null && !employeeRole.trim().isEmpty()) {
            List<String> validEmployeeRoles = List.of("OWNER", "MANAGER", "STAFF");
            employeeRole = employeeRole.toUpperCase();
            if (!validEmployeeRoles.contains(employeeRole)) {
                throw new RuntimeException("Invalid employee role. Must be one of: " + String.join(", ", validEmployeeRoles));
            }
            employee.setEmployeeRole(employeeRole);
        }

        // Update fields
        if (name != null && !name.trim().isEmpty()) {
            employee.setName(name.trim());
        }
        if (phone != null) {
            employee.setPhone(phone);
        }

        return userRepository.save(employee);
    }

    // Update employee password
    public User updateEmployeePassword(Long sellerId, Long employeeId, String newPassword) {
        // Validate seller exists
        Optional<User> sellerOpt = userRepository.findById(sellerId);
        if (sellerOpt.isEmpty()) {
            throw new RuntimeException("Seller not found");
        }

        User seller = sellerOpt.get();
        
        // Get actual seller ID (if user is an employee, get their employer's ID)
        Long actualSellerId;
        if (seller.isEmployee()) {
            if (seller.getEmployer() == null) {
                throw new RuntimeException("Invalid employee data: employer not found");
            }
            actualSellerId = seller.getEmployer().getId();
        } else if ("SELLER".equals(seller.getRole())) {
            actualSellerId = sellerId;
        } else {
            throw new RuntimeException("Only sellers or employees can update employee passwords");
        }

        // Validate employee exists and belongs to seller
        Optional<User> employeeOpt = userRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            throw new RuntimeException("Employee not found");
        }

        User employee = employeeOpt.get();
        if (employee.getEmployer() == null || !employee.getEmployer().getId().equals(actualSellerId)) {
            throw new RuntimeException("Employee does not belong to this seller");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }

        employee.setPassword(newPassword.trim());
        return userRepository.save(employee);
    }

    // Delete employee
    public void deleteEmployee(Long sellerId, Long employeeId) {
        // Validate seller exists and is a seller
        Optional<User> sellerOpt = userRepository.findById(sellerId);
        if (sellerOpt.isEmpty()) {
            throw new RuntimeException("Seller not found");
        }

        User seller = sellerOpt.get();
        if (!"SELLER".equals(seller.getRole())) {
            throw new RuntimeException("Only sellers can delete employees");
        }

        // Validate employee exists and belongs to seller
        Optional<User> employeeOpt = userRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            throw new RuntimeException("Employee not found");
        }

        User employee = employeeOpt.get();
        if (employee.getEmployer() == null || !employee.getEmployer().getId().equals(sellerId)) {
            throw new RuntimeException("Employee does not belong to this seller");
        }

        // Cannot delete yourself if you're the owner
        if (employee.getId().equals(sellerId)) {
            throw new RuntimeException("Cannot delete yourself");
        }

        userRepository.delete(employee);
    }

    // Get employee by ID (for validation)
    public Optional<User> getEmployeeById(Long employeeId) {
        return userRepository.findById(employeeId);
    }
}

