package com.blis.service.impl;

import com.blis.model.Book;
import com.blis.model.Publisher;
import com.blis.repository.BookRepository;
import com.blis.service.BookService;
import com.blis.service.PublisherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookServiceImpl implements BookService {
    
    private final BookRepository bookRepository;
    
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    @Override
    public List<Book> getActiveBooks() {
        return bookRepository.findByActiveTrue();
    }
    
    @Override
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }
    
    @Autowired
    private PublisherService publisherService;

    @Override
    public Book createBook(Book book) {
        // Get publisher
        Long publisherId = book.getPublisher().getId();
        Publisher publisher = publisherService.getPublisherById(publisherId)
            .orElseThrow(() -> new RuntimeException("Publisher not found with id: " + publisherId));
        
        book.setPublisher(publisher);
        book.setActive(true);
        book.setAvailable(true);
        return bookRepository.save(book);
    }
    
    @Override
    public Book updateBook(Long id, Book book) {
        if (!id.equals(book.getId())) {
            throw new IllegalArgumentException("ID mismatch");
        }
        return bookRepository.save(book);
    }
    
    @Override
    public void deactivateBook(Long id) {
        bookRepository.findById(id).ifPresent(book -> {
            book.setActive(false);
            bookRepository.save(book);
        });
    }
    
    @Override
    public List<Book> getBooksByPublisher(Long publisherId) {
        return bookRepository.findByPublisherId(publisherId);
    }
    
    @Override
    public List<Book> searchBooks(String keyword) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthNameContainingIgnoreCaseOrCatNameContainingIgnoreCase(
            keyword, keyword, keyword);
    }
    
    @Override
    public boolean isBookAvailable(Long bookId) {
        return bookRepository.findById(bookId)
            .map(Book::isAvailable)
            .orElse(false);
    }
    
    @Override
    public int getAvailableCopies(Long bookId) {
        return bookRepository.findById(bookId)
            .map(book -> book.isAvailable() ? 1 : 0)
            .orElse(0);
    }
}
