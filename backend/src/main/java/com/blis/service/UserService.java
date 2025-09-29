package com.blis.service;

import com.blis.model.User;
import com.blis.model.UserRole;
import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> getAllUsers();
    List<User> getActiveUsers();
    List<User> getUsersByRole(UserRole role);
    Optional<User> getUserById(Long id);
    User createUser(User user);
    User updateUser(Long id, User user);
    void deactivateUser(Long id);
    boolean isValidCredentials(String contactDetails, String password);
    Optional<User> getUserByContactDetails(String contactDetails);
}
