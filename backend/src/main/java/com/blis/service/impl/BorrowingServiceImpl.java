package com.blis.service.impl;

import com.blis.dto.CreateBorrowingRequestDTO;
import com.blis.dto.UpdateBorrowingRequestDTO;
import com.blis.mapper.BorrowingMapper;
import com.blis.model.Book;
import com.blis.model.Borrowing;
import com.blis.model.User;
import com.blis.repository.BookRepository;
import com.blis.repository.BorrowingRepository;
import com.blis.repository.UserRepository;
import com.blis.service.BorrowingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
@Transactional
public class BorrowingServiceImpl implements BorrowingService {

    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BorrowingMapper borrowingMapper;

    public BorrowingServiceImpl(BorrowingRepository borrowingRepository, 
                               BookRepository bookRepository,
                               UserRepository userRepository,
                               BorrowingMapper borrowingMapper) {
        this.borrowingRepository = borrowingRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.borrowingMapper = borrowingMapper;
    }

    @Override
    public List<Borrowing> getAllBorrowings() {
        return borrowingRepository.findAll();
    }

    @Override
    public Optional<Borrowing> getBorrowingById(Long id) {
        return borrowingRepository.findById(id);
    }

    @Override
    public List<Borrowing> getBorrowingsByUserId(Long userId) {
        return borrowingRepository.findByUserId(userId);
    }

    @Override
    public List<Borrowing> getActiveBorrowings() {
        return borrowingRepository.findByStatus("BORROWED");
    }

    @Override
    public List<Borrowing> getOverdueBorrowings() {
        LocalDateTime now = LocalDateTime.now();
        return borrowingRepository.findByDueDateBeforeAndStatus(now, "BORROWED");
    }

    @Override
    @Transactional
    public List<Borrowing> createBorrowing(CreateBorrowingRequestDTO requestDTO) {
        User user = userRepository.findById(requestDTO.getUserId())
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Check if number of books requested exceeds the maximum limit
        if (requestDTO.getBookIds().length > 2) {
            throw new IllegalStateException("Cannot borrow more than 2 books at once");
        }

        // Check current active borrowings for the user
        int currentBorrowings = borrowingRepository.countByUserIdAndStatus(user.getId(), "BORROWED");
        int totalBooksAfterBorrowing = currentBorrowings + requestDTO.getBookIds().length;
        
        if (totalBooksAfterBorrowing > 2) {
            throw new IllegalStateException("User has reached the maximum limit of 2 borrowed books. Current borrowings: " + currentBorrowings);
        }

        User issuingStaff = userRepository.findById(requestDTO.getIssuedById())
            .orElseThrow(() -> new EntityNotFoundException("Staff member not found"));

        List<Borrowing> borrowings = new ArrayList<>();
        
        for (Long bookId : requestDTO.getBookIds()) {
            Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + bookId));

            if (book.getAvailableCopies() == 0) {
                throw new IllegalStateException("No copies available for book: " + book.getTitle());
            }

            Borrowing borrowing = borrowingMapper.toEntity(requestDTO, user, book, issuingStaff);
            
            // Update book availability and decrease available copies
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            book.setAvailable(book.getAvailableCopies() > 0);
            bookRepository.save(book);

            borrowings.add(borrowingRepository.save(borrowing));
        }

        return borrowings;
    }

    @Override
    @Transactional
    public Borrowing returnBook(Long borrowingId, Long staffId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
            .orElseThrow(() -> new EntityNotFoundException("Borrowing record not found"));
        
        User staff = userRepository.findById(staffId)
            .orElseThrow(() -> new EntityNotFoundException("Staff member not found"));

        if (!"BORROWED".equals(borrowing.getStatus())) {
            throw new IllegalStateException("Book has already been returned");
        }

        borrowing.setReturnDate(LocalDateTime.now());
        borrowing.setStatus("RETURNED");
        borrowing.setReturnedTo(staff);

        Book book = borrowing.getBook();
        // Increment available copies and update availability
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        book.setAvailable(true);
        bookRepository.save(book);

        return borrowingRepository.save(borrowing);
    }

    @Override
    @Transactional
    public Borrowing updateBorrowing(Long id, UpdateBorrowingRequestDTO requestDTO) {
        Borrowing borrowing = borrowingRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Borrowing record not found"));
            
        borrowingMapper.updateEntityFromDTO(borrowing, requestDTO);
        return borrowingRepository.save(borrowing);
    }

    @Override
    @Transactional
    public Borrowing extendDueDate(Long borrowingId, Integer days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Extension days must be positive");
        }

        Borrowing borrowing = borrowingRepository.findById(borrowingId)
            .orElseThrow(() -> new EntityNotFoundException("Borrowing record not found"));

        if (!"BORROWED".equals(borrowing.getStatus())) {
            throw new IllegalStateException("Can only extend due date for borrowed books");
        }

        LocalDateTime currentDueDate = borrowing.getDueDate();
        borrowing.setDueDate(currentDueDate.plusDays(days));

        return borrowingRepository.save(borrowing);
    }
}
