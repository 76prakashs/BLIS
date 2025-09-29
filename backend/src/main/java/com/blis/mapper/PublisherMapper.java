package com.blis.mapper;

import org.springframework.stereotype.Component;
import com.blis.dto.CreatePublisherRequestDTO;
import com.blis.dto.PublisherResponseDTO;
import com.blis.dto.UpdatePublisherRequestDTO;
import com.blis.model.Publisher;

@Component
public class PublisherMapper {
    
    public PublisherResponseDTO toResponseDTO(Publisher publisher) {
        if (publisher == null) {
            return null;
        }

        PublisherResponseDTO dto = new PublisherResponseDTO();
        dto.setId(publisher.getId());
        dto.setName(publisher.getName());
        dto.setLocation(publisher.getLocation());
        dto.setContactDetails(publisher.getContactDetails());
        dto.setActive(publisher.isActive());
        dto.setTotalBooks(publisher.getBooks() != null ? publisher.getBooks().size() : 0);
        
        return dto;
    }

    public Publisher toEntity(CreatePublisherRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Publisher publisher = new Publisher();
        publisher.setName(dto.getName());
        publisher.setLocation(dto.getLocation());
        publisher.setContactDetails(dto.getContactDetails());
        publisher.setActive(true);
        
        return publisher;
    }

    public void updateEntityFromDTO(Publisher publisher, UpdatePublisherRequestDTO dto) {
        if (dto == null || publisher == null) {
            return;
        }

        publisher.setName(dto.getName());
        publisher.setLocation(dto.getLocation());
        publisher.setContactDetails(dto.getContactDetails());
        publisher.setActive(dto.isActive());
    }
}