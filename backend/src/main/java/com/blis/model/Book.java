package com.blis.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(name = "cat_name", length = 50)
    private String catName;
    
    @Column(name = "cat_desc", length = 200)
    private String catDesc;
    
    @Column(name = "auth_name", length = 50)
    private String authName;
    
    @Column(name = "auth_info", length = 200)
    private String authInfo;

    @Column(name = "total_copies")
    private Integer totalCopies;

    @Column(name = "available_copies")
    private Integer availableCopies;
    
    @Column(nullable = false)
    private boolean available = true;
    
    @ManyToOne
    @JoinColumn(name = "publisher_id", nullable = false)
    private Publisher publisher;
    
    @Column(nullable = false)
    private boolean active = true;
}
