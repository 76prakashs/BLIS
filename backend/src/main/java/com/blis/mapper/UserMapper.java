package com.blis.mapper;

import com.blis.dto.CreateUserRequestDTO;
import com.blis.dto.UpdateUserRequestDTO;
import com.blis.dto.UserResponseDTO;
import com.blis.model.User;
import com.blis.repository.BorrowingRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class UserMapper {
    
    private final BorrowingRepository borrowingRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserMapper(BorrowingRepository borrowingRepository, PasswordEncoder passwordEncoder) {
        this.borrowingRepository = borrowingRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public User toEntity(CreateUserRequestDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setAge(dto.getAge());
        user.setContactDetails(dto.getContactDetails());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // Always encode passwords
        user.setRole(dto.getRole());
        user.setActive(true);
        return user;
    }
    
    public User updateEntityFromDTO(User user, UpdateUserRequestDTO dto) {
        user.setName(dto.getName());
        user.setAge(dto.getAge());
        user.setContactDetails(dto.getContactDetails());
        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        user.setRole(dto.getRole());
        user.setActive(dto.isActive());
        return user;
    }
    
    public UserResponseDTO toDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setAge(user.getAge());
        dto.setContactDetails(user.getContactDetails());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        
        // Add borrowing statistics
        LocalDateTime now = LocalDateTime.now();
        dto.setTotalBorrowings(borrowingRepository.countByUserId(user.getId()));
        dto.setCurrentBorrowings(borrowingRepository.countByUserIdAndStatus(user.getId(), "BORROWED"));
        dto.setOverdueBorrowings(borrowingRepository.countByUserIdAndStatusAndDueDateBefore(
            user.getId(), "BORROWED", now));
        
        return dto;
    }
}
