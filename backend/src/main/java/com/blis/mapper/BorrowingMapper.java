package com.blis.mapper;

import org.springframework.stereotype.Component;
import com.blis.dto.BorrowingResponseDTO;
import com.blis.dto.CreateBorrowingRequestDTO;
import com.blis.dto.UpdateBorrowingRequestDTO;
import com.blis.model.Book;
import com.blis.model.Borrowing;
import com.blis.model.User;

import java.time.LocalDateTime;

@Component
public class BorrowingMapper {
    
    public BorrowingResponseDTO toResponseDTO(Borrowing borrowing) {
        if (borrowing == null) {
            return null;
        }

        BorrowingResponseDTO dto = new BorrowingResponseDTO();
        dto.setId(borrowing.getId());
        
        User user = borrowing.getUser();
        if (user != null) {
            dto.setUserId(user.getId());
            dto.setUserName(user.getName());
        }
        
        Book book = borrowing.getBook();
        if (book != null) {
            dto.setBookId(book.getId());
            dto.setBookTitle(book.getTitle());
        }
        
        dto.setBorrowDate(borrowing.getBorrowDate());
        dto.setDueDate(borrowing.getDueDate());
        dto.setReturnDate(borrowing.getReturnDate());
        dto.setStatus(borrowing.getStatus());
        dto.setRemarks(borrowing.getRemarks());
        
        return dto;
    }

    public Borrowing toEntity(CreateBorrowingRequestDTO dto, User user, Book book, User issuedBy) {
        if (dto == null) {
            return null;
        }

        Borrowing borrowing = new Borrowing();
        borrowing.setUser(user);
        borrowing.setBook(book);
        borrowing.setIssuedBy(issuedBy);
        borrowing.setBorrowDate(LocalDateTime.now());
        borrowing.setDueDate(LocalDateTime.now().plusWeeks(2)); // Set due date to 2 weeks from now
        borrowing.setStatus("BORROWED");
        borrowing.setRemarks(dto.getRemarks());
        
        return borrowing;
    }

    public void updateEntityFromDTO(Borrowing borrowing, UpdateBorrowingRequestDTO dto) {
        if (dto == null || borrowing == null) {
            return;
        }

        if (dto.getReturnDate() != null) {
            borrowing.setReturnDate(dto.getReturnDate());
        }
        if (dto.getStatus() != null) {
            borrowing.setStatus(dto.getStatus());
        }
        if (dto.getRemarks() != null) {
            borrowing.setRemarks(dto.getRemarks());
        }
    }
}