import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BookService } from '../../services/book.service';

interface Book {
  id: number;
  title: string;
  authName: string;
  authInfo: string;
  catName: string;
  catDesc: string;
  publisherName: string;
  available: boolean;
  active: boolean;
  totalCopies?: number;
  availableCopies?: number;
}

@Component({
  selector: 'app-view-books',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="books-container">
      <header class="page-header">
        <h1>📚 Books Library</h1>
        <button class="back-btn" (click)="goBack()">← Back to Dashboard</button>
      </header>

      <!-- Search and Filter Section -->
      <div class="search-section">
        <div class="search-bar">
          <input 
            type="text" 
            [(ngModel)]="searchTerm" 
            (input)="filterBooks()"
            placeholder="Search books by title, author, or category..."
            class="search-input"
          >
        </div>
        
        <div class="filter-section">
          <label>
            <input type="checkbox" [(ngModel)]="showAvailableOnly" (change)="filterBooks()">
            Show Available Only
          </label>
          <label>
            <input type="checkbox" [(ngModel)]="showActiveOnly" (change)="filterBooks()">
            Show Active Only
          </label>
        </div>
      </div>

      <!-- Loading State -->
      <div *ngIf="isLoading" class="loading">
        <p>Loading books...</p>
      </div>

      <!-- Error State -->
      <div *ngIf="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>

      <!-- Books Grid -->
      <div *ngIf="!isLoading && filteredBooks.length > 0" class="books-grid">
        <div *ngFor="let book of filteredBooks" class="book-card">
          <div class="book-header">
            <h3>{{ book.title }}</h3>
            <div class="book-status">
              <span class="status-badge" [class.available]="book.available" [class.unavailable]="!book.available">
                {{ book.available ? 'Available' : 'Not Available' }}
              </span>
              <span *ngIf="!book.active" class="inactive-badge">Inactive</span>
            </div>
          </div>
          
          <div class="book-details">
            <p><strong>Author:</strong> {{ book.authName }}</p>
            <p><strong>Category:</strong> {{ book.catName }}</p>
            <p><strong>Publisher:</strong> {{ book.publisherName }}</p>
            <p *ngIf="book.totalCopies"><strong>Total Copies:</strong> {{ book.totalCopies }}</p>
            <p *ngIf="book.availableCopies !== undefined"><strong>Available Copies:</strong> {{ book.availableCopies }}</p>
          </div>
          
          <div class="book-description" *ngIf="book.catDesc">
            <p><strong>Description:</strong></p>
            <p class="description-text">{{ book.catDesc }}</p>
          </div>
          
          <div class="book-author-info" *ngIf="book.authInfo">
            <p><strong>Author Info:</strong></p>
            <p class="author-info-text">{{ book.authInfo }}</p>
          </div>
          
          <div class="book-actions">
            <button 
              *ngIf="book.available" 
              class="borrow-btn"
              (click)="borrowBook(book)"
            >
              Borrow Book
            </button>
            <button 
              *ngIf="!book.available" 
              class="unavailable-btn"
              disabled
            >
              Currently Unavailable
            </button>
          </div>
        </div>
      </div>

      <!-- No Books Found -->
      <div *ngIf="!isLoading && filteredBooks.length === 0 && books.length > 0" class="no-results">
        <p>No books found matching your search criteria.</p>
      </div>

      <!-- No Books at All -->
      <div *ngIf="!isLoading && books.length === 0" class="no-books">
        <p>No books available in the library.</p>
      </div>

      <!-- Statistics -->
      <div *ngIf="books.length > 0" class="stats-section">
        <div class="stats-card">
          <h3>Library Statistics</h3>
          <p>Total Books: {{ books.length }}</p>
          <p>Available Books: {{ availableBooksCount }}</p>
          <p>Active Books: {{ activeBooksCount }}</p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .books-container {
      padding: 20px;
      max-width: 1200px;
      margin: 0 auto;
    }
    
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
      padding-bottom: 1rem;
      border-bottom: 2px solid #e0e0e0;
    }
    
    .page-header h1 {
      color: #333;
      margin: 0;
    }
    
    .back-btn {
      padding: 0.5rem 1rem;
      background: #6c757d;
      color: white;
      border: none;
      border-radius: 5px;
      cursor: pointer;
      transition: background 0.3s;
    }
    
    .back-btn:hover {
      background: #5a6268;
    }
    
    .search-section {
      margin-bottom: 2rem;
      padding: 1rem;
      background: #f8f9fa;
      border-radius: 8px;
    }
    
    .search-input {
      width: 100%;
      padding: 0.75rem;
      border: 2px solid #ddd;
      border-radius: 5px;
      font-size: 1rem;
      margin-bottom: 1rem;
    }
    
    .search-input:focus {
      outline: none;
      border-color: #007bff;
    }
    
    .filter-section {
      display: flex;
      gap: 2rem;
    }
    
    .filter-section label {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      cursor: pointer;
    }
    
    .loading, .error-message, .no-results, .no-books {
      text-align: center;
      padding: 2rem;
      margin: 2rem 0;
    }
    
    .error-message {
      color: #dc3545;
      background: #f8d7da;
      border-radius: 5px;
    }
    
    .books-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
      gap: 1.5rem;
      margin-bottom: 2rem;
    }
    
    .book-card {
      background: white;
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      padding: 1.5rem;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
      transition: transform 0.2s, box-shadow 0.2s;
    }
    
    .book-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(0,0,0,0.15);
    }
    
    .book-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 1rem;
    }
    
    .book-header h3 {
      margin: 0;
      color: #333;
      flex: 1;
      margin-right: 1rem;
    }
    
    .book-status {
      display: flex;
      flex-direction: column;
      gap: 0.25rem;
    }
    
    .status-badge {
      padding: 0.25rem 0.5rem;
      border-radius: 12px;
      font-size: 0.8rem;
      font-weight: bold;
      text-align: center;
    }
    
    .status-badge.available {
      background: #d4edda;
      color: #155724;
    }
    
    .status-badge.unavailable {
      background: #f8d7da;
      color: #721c24;
    }
    
    .inactive-badge {
      padding: 0.25rem 0.5rem;
      background: #f0f0f0;
      color: #666;
      border-radius: 12px;
      font-size: 0.8rem;
      text-align: center;
    }
    
    .book-details p {
      margin: 0.5rem 0;
      color: #555;
    }
    
    .book-description, .book-author-info {
      margin-top: 1rem;
      padding-top: 1rem;
      border-top: 1px solid #e0e0e0;
    }
    
    .description-text, .author-info-text {
      color: #666;
      font-style: italic;
      line-height: 1.4;
    }
    
    .book-actions {
      margin-top: 1rem;
      padding-top: 1rem;
      border-top: 1px solid #e0e0e0;
    }
    
    .borrow-btn {
      width: 100%;
      padding: 0.75rem;
      background: #28a745;
      color: white;
      border: none;
      border-radius: 5px;
      cursor: pointer;
      font-size: 1rem;
      transition: background 0.3s;
    }
    
    .borrow-btn:hover {
      background: #218838;
    }
    
    .unavailable-btn {
      width: 100%;
      padding: 0.75rem;
      background: #6c757d;
      color: white;
      border: none;
      border-radius: 5px;
      cursor: not-allowed;
      font-size: 1rem;
    }
    
    .stats-section {
      margin-top: 2rem;
    }
    
    .stats-card {
      background: #f8f9fa;
      padding: 1.5rem;
      border-radius: 8px;
      border-left: 4px solid #007bff;
    }
    
    .stats-card h3 {
      margin: 0 0 1rem 0;
      color: #333;
    }
    
    .stats-card p {
      margin: 0.5rem 0;
      color: #666;
    }
  `]
})
export class ViewBooksComponent implements OnInit {
  books: Book[] = [];
  filteredBooks: Book[] = [];
  searchTerm = '';
  showAvailableOnly = false;
  showActiveOnly = true;
  isLoading = false;
  errorMessage = '';

  constructor(
    private bookService: BookService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadBooks();
  }

  loadBooks() {
    this.isLoading = true;
    this.errorMessage = '';

    this.bookService.getAllBooks().subscribe({
      next: (books: any) => {
        this.books = books;
        this.filteredBooks = books;
        this.filterBooks();
        this.isLoading = false;
      },
      error: (error: any) => {
        console.error('Error loading books:', error);
        this.errorMessage = 'Failed to load books. Please try again.';
        this.isLoading = false;
      }
    });
  }

  filterBooks() {
    this.filteredBooks = this.books.filter(book => {
      const matchesSearch = !this.searchTerm || 
        book.title.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        book.authName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        book.catName.toLowerCase().includes(this.searchTerm.toLowerCase());
      
      const matchesAvailability = !this.showAvailableOnly || book.available;
      const matchesActive = !this.showActiveOnly || book.active;
      
      return matchesSearch && matchesAvailability && matchesActive;
    });
  }

  borrowBook(book: Book) {
    // Navigate to borrow book page with book ID
    this.router.navigate(['/borrow-book'], { queryParams: { bookId: book.id } });
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }

  get availableBooksCount(): number {
    return this.books.filter(book => book.available).length;
  }

  get activeBooksCount(): number {
    return this.books.filter(book => book.active).length;
  }
}