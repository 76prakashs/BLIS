package com.blis.repository;

import com.blis.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByActiveTrue();
    List<Book> findByPublisherId(Long publisherId);
    List<Book> findByTitleContainingIgnoreCaseOrAuthNameContainingIgnoreCaseOrCatNameContainingIgnoreCase(
        String title, String authName, String catName);
}
