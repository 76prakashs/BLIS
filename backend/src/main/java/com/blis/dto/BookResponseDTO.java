package com.blis.dto;

import lombok.Data;

@Data
public class BookResponseDTO {
    private Long id;
    private String title;
    private String catName;
    private String catDesc;
    private String authName;
    private String authInfo;
    private Integer totalCopies;
    private Integer availableCopies;
    private String publisherName;
    private boolean available;
    private boolean active;
}
