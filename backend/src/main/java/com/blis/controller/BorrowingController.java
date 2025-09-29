package com.blis.controller;

import com.blis.dto.BorrowingResponseDTO;
import com.blis.dto.CreateBorrowingRequestDTO;
import com.blis.dto.UpdateBorrowingRequestDTO;
import com.blis.model.Borrowing;
import com.blis.mapper.BorrowingMapper;
import com.blis.service.BorrowingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/borrowings")
@CrossOrigin(origins = "http://localhost:4200")
public class BorrowingController {
    
    private final BorrowingService borrowingService;
    private final BorrowingMapper borrowingMapper;

    public BorrowingController(BorrowingService borrowingService, BorrowingMapper borrowingMapper) {
        this.borrowingService = borrowingService;
        this.borrowingMapper = borrowingMapper;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<BorrowingResponseDTO> getAllBorrowings() {
        //Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityContextHolder.getContext().getAuthentication();
        return borrowingService.getAllBorrowings().stream()
                .map(borrowingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<BorrowingResponseDTO> getBorrowingById(@PathVariable Long id) {
        return borrowingService.getBorrowingById(id)
                .map(borrowingMapper::toResponseDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public List<BorrowingResponseDTO> getActiveBorrowings() {
        return borrowingService.getActiveBorrowings().stream()
                .map(borrowingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/overdue")
    public List<BorrowingResponseDTO> getOverdueBorrowings() {
        return borrowingService.getOverdueBorrowings().stream()
                .map(borrowingMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<List<BorrowingResponseDTO>> createBorrowing(@Valid @RequestBody CreateBorrowingRequestDTO request) {
        List<Borrowing> borrowings = borrowingService.createBorrowing(request);
        List<BorrowingResponseDTO> response = borrowings.stream()
            .map(borrowingMapper::toResponseDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BorrowingResponseDTO> updateBorrowing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBorrowingRequestDTO request) {
        return ResponseEntity.ok(
            borrowingMapper.toResponseDTO(
                borrowingService.updateBorrowing(id, request)
            )
        );
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<BorrowingResponseDTO> returnBook(
            @PathVariable Long id,
            @RequestParam Long staffId) {
        return ResponseEntity.ok(
            borrowingMapper.toResponseDTO(
                borrowingService.returnBook(id, staffId)
            )
        );
    }

    @PostMapping("/{id}/extend")
    public ResponseEntity<BorrowingResponseDTO> extendDueDate(
            @PathVariable Long id,
            @RequestParam Integer days) {
        return ResponseEntity.ok(
            borrowingMapper.toResponseDTO(
                borrowingService.extendDueDate(id, days)
            )
        );
    }
}
