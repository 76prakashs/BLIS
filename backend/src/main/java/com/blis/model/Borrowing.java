package com.blis.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "borrowings")
public class Borrowing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    
    @Column(nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime borrowDate = LocalDateTime.now();
    
    @Column(nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime dueDate = LocalDateTime.now().plusDays(14);
    
    private LocalDateTime returnDate;
    
    @Column(nullable = false)
    private String status;
    
    private String remarks;
    
    @ManyToOne
    @JoinColumn(name = "issued_by")
    private User issuedBy;
    
    @ManyToOne
    @JoinColumn(name = "returned_to")
    private User returnedTo;
}
