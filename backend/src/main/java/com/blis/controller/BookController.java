package com.blis.controller;

import com.blis.dto.BookResponseDTO;
import com.blis.dto.CreateBookRequestDTO;
import com.blis.dto.UpdateBookRequestDTO;
import com.blis.mapper.BookMapper;
import com.blis.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "http://localhost:4200")
public class BookController {
    
    private final BookService bookService;
    private final BookMapper bookMapper;

   public BookController(BookService bookService, BookMapper bookMapper) {
        this.bookService = bookService;
        this.bookMapper = bookMapper;
    }

    @GetMapping
    public List<BookResponseDTO> getAllBooks() {
        return bookService.getAllBooks().stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(book -> ResponseEntity.ok(bookMapper.toDTO(book)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public List<BookResponseDTO> getActiveBooks() {
        return bookService.getActiveBooks().stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    @PostMapping
    public BookResponseDTO createBook(@Valid @RequestBody CreateBookRequestDTO dto) {
        return bookMapper.toDTO(bookService.createBook(bookMapper.toEntity(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponseDTO> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookRequestDTO dto) {
        return bookService.getBookById(id)
                .map(existingBook -> {
                    var updatedBook = bookMapper.updateEntityFromDTO(existingBook, dto);
                    return ResponseEntity.ok(bookMapper.toDTO(bookService.updateBook(id, updatedBook)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateBook(@PathVariable Long id) {
        bookService.deactivateBook(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public List<BookResponseDTO> searchBooks(@RequestParam String keyword) {
        return bookService.searchBooks(keyword).stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    @GetMapping("/publisher/{publisherId}")
    public List<BookResponseDTO> getBooksByPublisher(@PathVariable Long publisherId) {
        return bookService.getBooksByPublisher(publisherId).stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}/available")
    public boolean isBookAvailable(@PathVariable Long id) {
        return bookService.isBookAvailable(id);
    }

    @GetMapping("/{id}/copies")
    public int getAvailableCopies(@PathVariable Long id) {
        return bookService.getAvailableCopies(id);
    }
}