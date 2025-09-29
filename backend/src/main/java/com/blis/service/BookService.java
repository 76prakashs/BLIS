package com.blis.service;

import com.blis.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookService {
    List<Book> getAllBooks();
    List<Book> getActiveBooks();
    Optional<Book> getBookById(Long id);
    Book createBook(Book book);
    Book updateBook(Long id, Book book);
    void deactivateBook(Long id);
    List<Book> getBooksByPublisher(Long publisherId);
    List<Book> searchBooks(String keyword);
    boolean isBookAvailable(Long bookId);
    int getAvailableCopies(Long bookId);
}
