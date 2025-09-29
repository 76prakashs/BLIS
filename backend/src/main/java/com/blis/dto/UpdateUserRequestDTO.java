package com.blis.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import com.blis.model.UserRole;

@Data
public class UpdateUserRequestDTO {
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;
    
    @NotNull(message = "Age is required")
    @Min(value = 13, message = "User must be at least 13 years old")
    @Max(value = 120, message = "Invalid age")
    private Integer age;
    
    @NotBlank(message = "Contact details are required")
    @Pattern(regexp = "^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,6}$|^\\+?[1-9][0-9]{7,14}$", 
             message = "Must be a valid email or phone number")
    private String contactDetails;
    
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$",
             message = "Password must contain at least one digit, one lowercase, one uppercase, and one special character")
    private String password; // Optional for updates
    
    @NotNull(message = "User role is required")
    private UserRole role;
    
    private boolean active = true;
}
