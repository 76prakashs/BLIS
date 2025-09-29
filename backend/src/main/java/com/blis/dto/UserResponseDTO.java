package com.blis.dto;

import com.blis.model.UserRole;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
public class UserResponseDTO {
    private Long id;
    private String name;
    private Integer age;
    private String contactDetails;
    private UserRole role;
    private boolean active;
    
    // Additional fields for user statistics
    private int totalBorrowings;
    private int currentBorrowings;
    private int overdueBorrowings;
    
    @JsonIgnore // Never send password in response
    private String password;
}
