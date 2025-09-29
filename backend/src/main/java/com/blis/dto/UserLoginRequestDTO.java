package com.blis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserLoginRequestDTO {
    @NotBlank(message = "Contact details are required")
    @Pattern(regexp = "^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,6}$|^\\+?[1-9][0-9]{7,14}$", 
             message = "Must be a valid email or phone number")
    private String contactDetails;
    
    @NotBlank(message = "Password is required")
    private String password;
}
