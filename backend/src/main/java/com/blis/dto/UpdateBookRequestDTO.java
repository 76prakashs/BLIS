package com.blis.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateBookRequestDTO {
    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be less than 100 characters")
    private String title;
    
    @Size(max = 50, message = "Category name must be less than 50 characters")
    private String catName;
    
    @Size(max = 200, message = "Category description must be less than 200 characters")
    private String catDesc;
    
    @Size(max = 50, message = "Author name must be less than 50 characters")
    private String authName;
    
    @Size(max = 200, message = "Author info must be less than 200 characters")
    private String authInfo;
    
    @NotNull(message = "Total copies is required")
    @Min(value = 1, message = "Must have at least 1 copy")
    private Integer totalCopies;
    
    @NotNull(message = "Publisher ID is required")
    private Long publisherId;
    
    private boolean active = true;
}
