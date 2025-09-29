package com.blis.service;

import com.blis.dto.CreateBorrowingRequestDTO;
import com.blis.dto.UpdateBorrowingRequestDTO;
import com.blis.model.Borrowing;
import java.util.List;
import java.util.Optional;

public interface BorrowingService {
    List<Borrowing> getAllBorrowings();
    Optional<Borrowing> getBorrowingById(Long id);
    List<Borrowing> getBorrowingsByUserId(Long userId);
    List<Borrowing> getActiveBorrowings();
    List<Borrowing> getOverdueBorrowings();
    List<Borrowing> createBorrowing(CreateBorrowingRequestDTO requestDTO);
    Borrowing updateBorrowing(Long id, UpdateBorrowingRequestDTO requestDTO);
    Borrowing returnBook(Long borrowingId, Long staffId);
    Borrowing extendDueDate(Long borrowingId, Integer days);
}
