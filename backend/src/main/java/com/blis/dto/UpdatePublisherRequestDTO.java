package com.blis.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdatePublisherRequestDTO {
    @NotBlank(message = "Publisher name is required")
    private String name;
    
    private String location;
    private String contactDetails;
    private boolean active;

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}