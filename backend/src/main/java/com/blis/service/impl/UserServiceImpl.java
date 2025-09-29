package com.blis.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.blis.model.User;
import com.blis.model.UserRole;
import com.blis.repository.UserRepository;
import com.blis.service.UserService;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<User> getAllUsers() {
        System.out.println("==== UserService.getAllUsers called ====");
        List<User> users = userRepository.findAll();
        System.out.println("UserService found " + users.size() + " users");
        return users;
    }

    @Override
    public List<User> getActiveUsers() {
        return userRepository.findByActive(true);
    }

    @Override
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRoleAndActive(role, true);
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User createUser(User user) {
        user.setActive(true);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User updateUser(Long id, User updatedUser) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setName(updatedUser.getName());
            user.setAge(updatedUser.getAge());
            user.setContactDetails(updatedUser.getContactDetails());
            // Only update password if it's provided (not null)
            if (updatedUser.getPassword() != null) {
                user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }
            user.setRole(updatedUser.getRole());
            return userRepository.save(user);
        }
        return null;
    }

    @Override
    public void deactivateUser(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            User existingUser = user.get();
            existingUser.setActive(false);
            userRepository.save(existingUser);
        }
    }

    @Override
    public boolean isValidCredentials(String contactDetails, String password) {
        Optional<User> user = userRepository.findByContactDetailsAndActive(contactDetails, true);
        return user.isPresent() && passwordEncoder.matches(password, user.get().getPassword());
    }

    @Override
    public Optional<User> getUserByContactDetails(String contactDetails) {
        return userRepository.findByContactDetailsAndActive(contactDetails, true);
    }
}
