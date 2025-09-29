package com.blis.repository;

import com.blis.model.User;
import com.blis.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByActive(boolean active);
    List<User> findByRoleAndActive(UserRole role, boolean active);
    Optional<User> findByContactDetailsAndActive(String contactDetails, boolean active);
}
