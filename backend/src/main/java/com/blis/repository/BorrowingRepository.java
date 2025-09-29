package com.blis.repository;

import com.blis.model.Borrowing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    List<Borrowing> findByUserId(Long userId);
    List<Borrowing> findByStatus(String status);
    List<Borrowing> findByDueDateBeforeAndStatus(LocalDateTime date, String status);
    
    // Count methods for user statistics
    int countByUserId(Long userId);
    int countByUserIdAndStatus(Long userId, String status);
    int countByUserIdAndStatusAndDueDateBefore(Long userId, String status, LocalDateTime date);
}
