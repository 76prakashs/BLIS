package com.blis.dto;

import jakarta.validation.constraints.NotNull;

public class CreateBorrowingRequestDTO {
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotNull(message = "Book IDs are required")
    private Long[] bookIds;
    
    @NotNull(message = "Staff ID who is issuing the books is required")
    private Long issuedById;
    
    private String remarks;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long[] getBookIds() {
        return bookIds;
    }

    public void setBookIds(Long[] bookIds) {
        this.bookIds = bookIds;
    }

    public Long getIssuedById() {
        return issuedById;
    }

    public void setIssuedById(Long issuedById) {
        this.issuedById = issuedById;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}