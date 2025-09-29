package com.blis.mapper;

import com.blis.dto.BookResponseDTO;
import com.blis.dto.CreateBookRequestDTO;
import com.blis.dto.UpdateBookRequestDTO;
import com.blis.model.Book;
import com.blis.model.Publisher;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {
    
    public Book toEntity(CreateBookRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setCatName(dto.getCatName());
        book.setCatDesc(dto.getCatDesc());
        book.setAuthName(dto.getAuthName());
        book.setAuthInfo(dto.getAuthInfo());
        book.setAvailable(true);
        book.setActive(true);
        // Initialize with total copies if provided
        if (dto.getTotalCopies() != null) {
            book.setTotalCopies(dto.getTotalCopies());
            book.setAvailableCopies(dto.getTotalCopies()); // Initially all copies are available
        }
        // Set the publisher reference
        Publisher publisher = new Publisher();
        publisher.setId(dto.getPublisherId());
        book.setPublisher(publisher);
        return book;
    }
    
    public Book updateEntityFromDTO(Book book, UpdateBookRequestDTO dto) {
        if (book == null || dto == null) {
            return book;
        }
        
        book.setTitle(dto.getTitle());
        book.setCatName(dto.getCatName());
        book.setCatDesc(dto.getCatDesc());
        book.setAuthName(dto.getAuthName());
        book.setAuthInfo(dto.getAuthInfo());
        book.setActive(dto.isActive());
        return book;
    }
    
    public BookResponseDTO toDTO(Book book) {
        if (book == null) {
            return null;
        }
        
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setCatName(book.getCatName());
        dto.setCatDesc(book.getCatDesc());
        dto.setAuthName(book.getAuthName());
        dto.setAuthInfo(book.getAuthInfo());
        Publisher publisher = book.getPublisher();
        dto.setPublisherName(publisher != null ? publisher.getName() : null);
        dto.setAvailable(book.isAvailable());
        dto.setActive(book.isActive());
        return dto;
    }
}
