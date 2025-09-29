package com.blis.config;

import com.blis.model.*;
import com.blis.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;
    private final BorrowingRepository borrowingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            PublisherRepository publisherRepository,
            BookRepository bookRepository,
            BorrowingRepository borrowingRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.publisherRepository = publisherRepository;
        this.bookRepository = bookRepository;
        this.borrowingRepository = borrowingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Only initialize if no data exists
        if (userRepository.count() == 0) {
            // Create Admin
            User admin = new User();
            admin.setName("System Admin");
            admin.setAge(30);
            admin.setContactDetails("admin@blis.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);

            // Create Staff
            User staff = new User();
            staff.setName("John Staff");
            staff.setAge(25);
            staff.setContactDetails("staff@blis.com");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setRole(UserRole.STAFF);
            staff.setActive(true);
            userRepository.save(staff);

            // Create Borrowers
            User borrower1 = new User();
            borrower1.setName("Alice Reader");
            borrower1.setAge(22);
            borrower1.setContactDetails("alice@email.com");
            borrower1.setPassword(passwordEncoder.encode("alice123"));
            borrower1.setRole(UserRole.BORROWER);
            borrower1.setActive(true);
            userRepository.save(borrower1);

            User borrower2 = new User();
            borrower2.setName("Bob Reader");
            borrower2.setAge(28);
            borrower2.setContactDetails("bob@email.com");
            borrower2.setPassword(passwordEncoder.encode("bob123"));
            borrower2.setRole(UserRole.BORROWER);
            borrower2.setActive(true);
            userRepository.save(borrower2);

            User borrower3 = new User();
            borrower3.setName("David Reader");
            borrower3.setAge(24);
            borrower3.setContactDetails("david@email.com");
            borrower3.setPassword(passwordEncoder.encode("david123"));
            borrower3.setRole(UserRole.BORROWER);
            borrower3.setActive(true);
            userRepository.save(borrower3);

            // Create Publishers
            Publisher techPub = new Publisher();
            techPub.setName("Tech Publications");
            techPub.setLocation("San Francisco, CA");
            techPub.setContactDetails("contact@techpub.com");
            techPub.setActive(true);
            publisherRepository.save(techPub);

            Publisher manning = new Publisher();
            manning.setName("Manning Publications");
            manning.setLocation("Shelter Island, NY");
            manning.setContactDetails("contact@manning.com");
            manning.setActive(true);
            publisherRepository.save(manning);

            Publisher classics = new Publisher();
            classics.setName("Literary Classics");
            classics.setLocation("London, UK");
            classics.setContactDetails("info@literaryclassics.com");
            classics.setActive(true);
            publisherRepository.save(classics);

            // Create Books
            Book book1 = new Book();
            book1.setTitle("Effective Java");
            book1.setCatName("Programming");
            book1.setCatDesc("Best practices for the Java platform");
            book1.setAuthName("Joshua Bloch");
            book1.setAuthInfo("Former Chief Java Architect at Google, led the design and implementation of numerous Java platform features");
            book1.setTotalCopies(3);
            book1.setAvailableCopies(3);
            book1.setAvailable(true);
            book1.setPublisher(techPub);
            book1.setActive(true);
            bookRepository.save(book1);

            Book book2 = new Book();
            book2.setTitle("Pride and Prejudice");
            book2.setCatName("Classic Literature");
            book2.setCatDesc("A masterpiece of regency era romance and social commentary");
            book2.setAuthName("Jane Austen");
            book2.setAuthInfo("One of England's most renowned novelists (1775-1817), known for her witty and insightful portrayals of early 19th century British society");
            book2.setTotalCopies(4);
            book2.setAvailableCopies(4);
            book2.setAvailable(true);
            book2.setPublisher(classics);
            book2.setActive(true);
            bookRepository.save(book2);

            Book book3 = new Book();
            book3.setTitle("Clean Code");
            book3.setCatName("Programming");
            book3.setCatDesc("A handbook of agile software craftsmanship");
            book3.setAuthName("Robert C. Martin");
            book3.setAuthInfo("Software consultant and author, founder of Object Mentor, and creator of numerous software design principles including SOLID");
            book3.setTotalCopies(5);
            book3.setAvailableCopies(5);
            book3.setAvailable(true);
            book3.setPublisher(techPub);
            book3.setActive(true);
            bookRepository.save(book3);

            Book book4 = new Book();
            book4.setTitle("1984");
            book4.setCatName("Classic Literature");
            book4.setCatDesc("A dystopian social science fiction novel");
            book4.setAuthName("George Orwell");
            book4.setAuthInfo("English novelist and essayist (1903-1950), known for his awareness of social injustice and opposition to totalitarianism");
            book4.setTotalCopies(3);
            book4.setAvailableCopies(3);
            book4.setAvailable(true);
            book4.setPublisher(classics);
            book4.setActive(true);
            bookRepository.save(book4);

            // Add Manning Publications Books
            Book book5 = new Book();
            book5.setTitle("Spring in Action");
            book5.setCatName("Programming");
            book5.setCatDesc("Comprehensive guide to Spring Framework 6 and Spring Boot 3");
            book5.setAuthName("Craig Walls");
            book5.setAuthInfo("Principal Software Engineer, VMware. Spring Framework expert with over 20 years of experience in Java development");
            book5.setTotalCopies(4);
            book5.setAvailableCopies(4);
            book5.setAvailable(true);
            book5.setPublisher(manning);
            book5.setActive(true);
            bookRepository.save(book5);

            Book book6 = new Book();
            book6.setTitle("Microservices Patterns");
            book6.setCatName("Software Architecture");
            book6.setCatDesc("With examples in Java - Comprehensive guide to building microservice-based applications");
            book6.setAuthName("Chris Richardson");
            book6.setAuthInfo("Java Champion, experienced SOA practitioner and pioneer in microservices. Creator of microservices.io");
            book6.setTotalCopies(3);
            book6.setAvailableCopies(3);
            book6.setAvailable(true);
            book6.setPublisher(manning);
            book6.setActive(true);
            bookRepository.save(book6);

            Book book7 = new Book();
            book7.setTitle("Docker in Practice");
            book7.setCatName("DevOps");
            book7.setCatDesc("A guide to the real-world application of Docker for developers and operations engineers");
            book7.setAuthName("Ian Miell and Aidan Hobson Sayers");
            book7.setAuthInfo("Experienced DevOps engineers and consultants who have worked with containerization technologies since Docker's early days");
            book7.setTotalCopies(3);
            book7.setAvailableCopies(3);
            book7.setAvailable(true);
            book7.setPublisher(manning);
            book7.setActive(true);
            bookRepository.save(book7);

            // Create Borrowing Records
            Borrowing borrowing1 = new Borrowing();
            borrowing1.setBook(book5); // Spring in Action
            borrowing1.setUser(borrower1);
            borrowing1.setIssuedBy(staff);
            borrowing1.setBorrowDate(LocalDateTime.now().minusDays(5));
            borrowing1.setDueDate(LocalDateTime.now().plusDays(10));
            borrowing1.setStatus("BORROWED");
            borrowingRepository.save(borrowing1);

            Borrowing borrowing2 = new Borrowing();
            borrowing2.setBook(book6); // Microservices Patterns
            borrowing2.setUser(borrower2);
            borrowing2.setIssuedBy(staff);
            borrowing2.setBorrowDate(LocalDateTime.now().minusDays(2));
            borrowing2.setDueDate(LocalDateTime.now().plusDays(12));
            borrowing2.setStatus("BORROWED");
            borrowingRepository.save(borrowing2);

            // Update book availability and available copies
            book5.setAvailable(book5.getAvailableCopies() > 1);
            book5.setAvailableCopies(book5.getAvailableCopies() - 1);
            bookRepository.save(book5);
            
            book6.setAvailable(book6.getAvailableCopies() > 1);
            book6.setAvailableCopies(book6.getAvailableCopies() - 1);
            bookRepository.save(book6);

            System.out.println("Sample data has been initialized!");
        }
    }
}
