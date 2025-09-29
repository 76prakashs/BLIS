package com.blis.dto;

import jakarta.validation.constraints.NotBlank;

public class CreatePublisherRequestDTO {
    @NotBlank(message = "Publisher name is required")
    private String name;
    
    private String location;
    private String contactDetails;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails;
    }
}