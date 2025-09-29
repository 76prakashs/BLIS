package com.blis.controller;

import com.blis.dto.*;
import com.blis.mapper.UserMapper;
import com.blis.model.User;
import com.blis.model.UserRole;
import com.blis.security.JwtUtil;
import com.blis.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, UserMapper userMapper, JwtUtil jwtUtil) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        System.out.println("==== getAllUsers endpoint called ====");
        try {
            System.out.println("Security context: " + SecurityContextHolder.getContext().getAuthentication());
            List<User> users = userService.getAllUsers();
            System.out.println("Found " + users.size() + " users from service");
            List<UserResponseDTO> dtos = users.stream()
                    .map(userMapper::toDTO)
                    .toList();
            System.out.println("Mapped to " + dtos.size() + " DTOs");
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            System.out.println("Error in getAllUsers: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(userMapper.toDTO(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public List<UserResponseDTO> getActiveUsers() {
        return userService.getActiveUsers().stream()
                .map(userMapper::toDTO)
                .toList();
    }

    @GetMapping("/role/{role}")
    public List<UserResponseDTO> getUsersByRole(@PathVariable UserRole role) {
        return userService.getUsersByRole(role).stream()
                .map(userMapper::toDTO)
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequestDTO dto){
        try{
            System.out.println("==== Creating new user ====");
            System.out.println("Received DTO: " + dto);
            User user = userMapper.toEntity(dto);
            System.out.println("Mapped to entity: " + user);
            User createdUser = userService.createUser(user);
            UserResponseDTO userDTO = userMapper.toDTO(createdUser);
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {    
            System.out.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error creating user: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequestDTO dto) {
        try {
            System.out.println("==== updateUser endpoint called ====");
            System.out.println("Updating user with ID: " + id);
            System.out.println("Security context: " + SecurityContextHolder.getContext().getAuthentication());
            System.out.println("Update DTO: " + dto);
            return userService.getUserById(id)
                .map(existingUser -> {
                    System.out.println("Existing user found: " + existingUser);
                    var updatedUser = userMapper.updateEntityFromDTO(existingUser, dto);
                    return ResponseEntity.ok(userMapper.toDTO(userService.updateUser(id, updatedUser)));
                })
                .orElse(ResponseEntity.notFound().build());
            }catch (Exception e) {
                System.out.println("Error updating user: " + e.getMessage());
                e.printStackTrace();
                return ResponseEntity.internalServerError().body("Error updating user: " + e.getMessage()); 
            }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody UserLoginRequestDTO dto) {
        return userService.getUserByContactDetails(dto.getContactDetails())
                .filter(user -> userService.isValidCredentials(dto.getContactDetails(), dto.getPassword()))
                .map(user -> {
                    UserResponseDTO userDTO = userMapper.toDTO(user);
                    String token = jwtUtil.generateToken(user.getContactDetails(), user.getRole().toString());
                    return ResponseEntity.ok(new LoginResponseDTO(token, userDTO));
                })
                .orElse(ResponseEntity.badRequest().build());
    }
}
