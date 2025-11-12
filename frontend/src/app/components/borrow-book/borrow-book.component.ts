import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { BorrowingService } from '../../services/borrowing.service';
import { BookService } from '../../services/book.service';
import { UserService } from '../../services/user.service';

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

interface User {
  id: number;
  userName: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  active: boolean;
}

interface BorrowingRequest {
  userId: number;
  bookId: number;
  borrowDate: string;
  dueDate: string;
}

@Component({
  selector: 'app-borrow-book',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  template: `
    <div class="borrow-container">
      <header class="page-header">
        <h1>📖 Borrow a Book</h1>
        <button class="back-btn" (click)="goBack()">← Back to Dashboard</button>
      </header>

      <!-- Loading State -->
      <div *ngIf="isLoading" class="loading">
        <p>Loading...</p>
      </div>

      <!-- Error State -->
      <div *ngIf="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>

      <!-- Success State -->
      <div *ngIf="successMessage" class="success-message">
        {{ successMessage }}
      </div>

      <!-- Borrow Form -->
      <div *ngIf="!isLoading" class="borrow-form-container">
        <form [formGroup]="borrowForm" (ngSubmit)="onSubmit()" class="borrow-form">
          
          <!-- User Selection -->
          <div class="form-group">
            <label for="userId">Select User *</label>
            <select id="userId" formControlName="userId" class="form-control">
              <option value="">Choose a user...</option>
              <option *ngFor="let user of users" [value]="user.id">
                {{ user.firstName }} {{ user.lastName }} ({{ user.userName }})
              </option>
            </select>
            <div *ngIf="borrowForm.get('userId')?.invalid && borrowForm.get('userId')?.touched" class="error-text">
              Please select a user
            </div>
          </div>

          <!-- Book Selection -->
          <div class="form-group">
            <label for="bookId">Select Book *</label>
            <select id="bookId" formControlName="bookId" class="form-control">
              <option value="">Choose a book...</option>
              <option *ngFor="let book of availableBooks" [value]="book.id">
                {{ book.title }} by {{ book.authName }} ({{ book.availableCopies || 0 }} available)
              </option>
            </select>
            <div *ngIf="borrowForm.get('bookId')?.invalid && borrowForm.get('bookId')?.touched" class="error-text">
              Please select a book
            </div>
          </div>

          <!-- Selected Book Details -->
          <div *ngIf="selectedBook" class="selected-book-info">
            <h3>Selected Book Details</h3>
            <div class="book-details-card">
              <h4>{{ selectedBook.title }}</h4>
              <p><strong>Author:</strong> {{ selectedBook.authName }}</p>
              <p><strong>Category:</strong> {{ selectedBook.catName }}</p>
              <p><strong>Publisher:</strong> {{ selectedBook.publisherName }}</p>
              <p><strong>Available Copies:</strong> {{ selectedBook.availableCopies || 0 }}</p>
              <p *ngIf="selectedBook.catDesc"><strong>Description:</strong> {{ selectedBook.catDesc }}</p>
            </div>
          </div>

          <!-- Borrow Date -->
          <div class="form-group">
            <label for="borrowDate">Borrow Date *</label>
            <input 
              type="date" 
              id="borrowDate" 
              formControlName="borrowDate" 
              class="form-control"
              [min]="today"
            >
            <div *ngIf="borrowForm.get('borrowDate')?.invalid && borrowForm.get('borrowDate')?.touched" class="error-text">
              Please select a valid borrow date
            </div>
          </div>

          <!-- Due Date -->
          <div class="form-group">
            <label for="dueDate">Due Date *</label>
            <input 
              type="date" 
              id="dueDate" 
              formControlName="dueDate" 
              class="form-control"
              [min]="minDueDate"
            >
            <div *ngIf="borrowForm.get('dueDate')?.invalid && borrowForm.get('dueDate')?.touched" class="error-text">
              Please select a valid due date (must be after borrow date)
            </div>
          </div>

          <!-- User's Current Borrowings -->
          <div *ngIf="selectedUserId && userBorrowings.length > 0" class="user-borrowings">
            <h3>Current Borrowings for Selected User</h3>
            <div class="borrowings-list">
              <div *ngFor="let borrowing of userBorrowings" class="borrowing-item">
                <p><strong>{{ borrowing.bookTitle }}</strong></p>
                <p>Due: {{ borrowing.dueDate | date }}</p>
                <p class="status" [class.overdue]="isOverdue(borrowing.dueDate)">
                  {{ isOverdue(borrowing.dueDate) ? 'OVERDUE' : 'Active' }}
                </p>
              </div>
            </div>
            <p *ngIf="userBorrowings.length >= 2" class="warning">
              ⚠️ This user already has 2 books borrowed (maximum limit).
            </p>
          </div>

          <!-- Submit Button -->
          <div class="form-actions">
            <button 
              type="submit" 
              class="submit-btn"
              [disabled]="borrowForm.invalid || isSubmitting || (userBorrowings.length >= 2)"
            >
              {{ isSubmitting ? 'Processing...' : 'Borrow Book' }}
            </button>
            <button type="button" class="cancel-btn" (click)="resetForm()">
              Reset Form
            </button>
          </div>
        </form>

        <!-- Borrowing Rules -->
        <div class="borrowing-rules">
          <h3>📋 Borrowing Rules</h3>
          <ul>
            <li>Maximum 2 books per user at any time</li>
            <li>Standard loan period is 14 days</li>
            <li>Books must be returned by the due date</li>
            <li>Overdue books may incur penalties</li>
            <li>Only active users can borrow books</li>
            <li>Only available books can be borrowed</li>
          </ul>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .borrow-container {
      padding: 20px;
      max-width: 800px;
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
    
    .loading, .error-message, .success-message {
      text-align: center;
      padding: 1rem;
      margin: 1rem 0;
      border-radius: 5px;
    }
    
    .error-message {
      color: #dc3545;
      background: #f8d7da;
      border: 1px solid #f5c6cb;
    }
    
    .success-message {
      color: #155724;
      background: #d4edda;
      border: 1px solid #c3e6cb;
    }
    
    .borrow-form-container {
      display: grid;
      grid-template-columns: 1fr auto;
      gap: 2rem;
      align-items: start;
    }
    
    .borrow-form {
      background: white;
      padding: 2rem;
      border-radius: 8px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }
    
    .form-group {
      margin-bottom: 1.5rem;
    }
    
    .form-group label {
      display: block;
      margin-bottom: 0.5rem;
      font-weight: bold;
      color: #333;
    }
    
    .form-control {
      width: 100%;
      padding: 0.75rem;
      border: 2px solid #ddd;
      border-radius: 5px;
      font-size: 1rem;
      transition: border-color 0.3s;
    }
    
    .form-control:focus {
      outline: none;
      border-color: #007bff;
    }
    
    .form-control:invalid {
      border-color: #dc3545;
    }
    
    .error-text {
      color: #dc3545;
      font-size: 0.875rem;
      margin-top: 0.25rem;
    }
    
    .selected-book-info {
      margin: 1.5rem 0;
      padding: 1rem;
      background: #f8f9fa;
      border-radius: 5px;
      border-left: 4px solid #007bff;
    }
    
    .selected-book-info h3 {
      margin: 0 0 1rem 0;
      color: #333;
    }
    
    .book-details-card {
      background: white;
      padding: 1rem;
      border-radius: 5px;
    }
    
    .book-details-card h4 {
      margin: 0 0 0.5rem 0;
      color: #007bff;
    }
    
    .book-details-card p {
      margin: 0.25rem 0;
      color: #555;
    }
    
    .user-borrowings {
      margin: 1.5rem 0;
      padding: 1rem;
      background: #fff3cd;
      border-radius: 5px;
      border-left: 4px solid #ffc107;
    }
    
    .user-borrowings h3 {
      margin: 0 0 1rem 0;
      color: #333;
    }
    
    .borrowings-list {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
    }
    
    .borrowing-item {
      background: white;
      padding: 0.75rem;
      border-radius: 3px;
      border: 1px solid #e0e0e0;
    }
    
    .borrowing-item p {
      margin: 0.25rem 0;
    }
    
    .status.overdue {
      color: #dc3545;
      font-weight: bold;
    }
    
    .warning {
      color: #856404;
      font-weight: bold;
      margin-top: 1rem;
    }
    
    .form-actions {
      display: flex;
      gap: 1rem;
      margin-top: 2rem;
    }
    
    .submit-btn {
      flex: 1;
      padding: 0.75rem;
      background: #28a745;
      color: white;
      border: none;
      border-radius: 5px;
      cursor: pointer;
      font-size: 1rem;
      transition: background 0.3s;
    }
    
    .submit-btn:hover:not(:disabled) {
      background: #218838;
    }
    
    .submit-btn:disabled {
      background: #6c757d;
      cursor: not-allowed;
    }
    
    .cancel-btn {
      padding: 0.75rem 1.5rem;
      background: #6c757d;
      color: white;
      border: none;
      border-radius: 5px;
      cursor: pointer;
      font-size: 1rem;
      transition: background 0.3s;
    }
    
    .cancel-btn:hover {
      background: #5a6268;
    }
    
    .borrowing-rules {
      background: #e9ecef;
      padding: 1.5rem;
      border-radius: 8px;
      min-width: 250px;
    }
    
    .borrowing-rules h3 {
      margin: 0 0 1rem 0;
      color: #333;
    }
    
    .borrowing-rules ul {
      margin: 0;
      padding-left: 1.2rem;
    }
    
    .borrowing-rules li {
      margin-bottom: 0.5rem;
      color: #555;
    }
    
    @media (max-width: 768px) {
      .borrow-form-container {
        grid-template-columns: 1fr;
      }
      
      .form-actions {
        flex-direction: column;
      }
    }
  `]
})
export class BorrowBookComponent implements OnInit {
  borrowForm: FormGroup;
  users: User[] = [];
  availableBooks: Book[] = [];
  selectedBook: Book | null = null;
  userBorrowings: any[] = [];
  isLoading = false;
  isSubmitting = false;
  errorMessage = '';
  successMessage = '';
  today = new Date().toISOString().split('T')[0];

  constructor(
    private fb: FormBuilder,
    private borrowingService: BorrowingService,
    private bookService: BookService,
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.borrowForm = this.fb.group({
      userId: ['', Validators.required],
      bookId: ['', Validators.required],
      borrowDate: [this.today, Validators.required],
      dueDate: ['', Validators.required]
    });
  }

  ngOnInit() {
    this.loadData();
    this.setupFormSubscriptions();
    this.checkForPreselectedBook();
  }

  loadData() {
    this.isLoading = true;
    
    // Load users and books in parallel
    Promise.all([
      this.loadUsers(),
      this.loadAvailableBooks()
    ]).finally(() => {
      this.isLoading = false;
    });
  }

  loadUsers(): Promise<void> {
    return new Promise((resolve, reject) => {
      this.userService.getAllUsers().subscribe({
        next: (users: any) => {
          this.users = users.filter((user: any) => user.active);
          resolve();
        },
        error: (error: any) => {
          console.error('Error loading users:', error);
          this.errorMessage = 'Failed to load users. Please try again.';
          reject(error);
        }
      });
    });
  }

  loadAvailableBooks(): Promise<void> {
    return new Promise((resolve, reject) => {
      this.bookService.getAllBooks().subscribe({
        next: (books: any) => {
          this.availableBooks = books.filter((book: any) => 
            book.available && book.active && (book.availableCopies || 0) > 0
          );
          resolve();
        },
        error: (error: any) => {
          console.error('Error loading books:', error);
          this.errorMessage = 'Failed to load books. Please try again.';
          reject(error);
        }
      });
    });
  }

  setupFormSubscriptions() {
    // Watch for book selection changes
    this.borrowForm.get('bookId')?.valueChanges.subscribe((bookId: any) => {
      if (bookId) {
        this.selectedBook = this.availableBooks.find(book => book.id == bookId) || null;
      } else {
        this.selectedBook = null;
      }
    });

    // Watch for user selection changes
    this.borrowForm.get('userId')?.valueChanges.subscribe((userId: any) => {
      if (userId) {
        this.loadUserBorrowings(userId);
      } else {
        this.userBorrowings = [];
      }
    });

    // Auto-calculate due date when borrow date changes
    this.borrowForm.get('borrowDate')?.valueChanges.subscribe((borrowDate: any) => {
      if (borrowDate) {
        const dueDate = new Date(borrowDate);
        dueDate.setDate(dueDate.getDate() + 14); // 14 days loan period
        this.borrowForm.patchValue({
          dueDate: dueDate.toISOString().split('T')[0]
        });
      }
    });
  }

  checkForPreselectedBook() {
    this.route.queryParams.subscribe((params: any) => {
      if (params['bookId']) {
        this.borrowForm.patchValue({ bookId: params['bookId'] });
      }
    });
  }

  loadUserBorrowings(userId: number) {
    this.borrowingService.getUserBorrowings(userId).subscribe({
      next: (borrowings: any) => {
        this.userBorrowings = borrowings.filter((borrowing: any) => !borrowing.returnDate);
      },
      error: (error: any) => {
        console.error('Error loading user borrowings:', error);
        this.userBorrowings = [];
      }
    });
  }

  onSubmit() {
    if (this.borrowForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      this.errorMessage = '';
      this.successMessage = '';

      const formValue = this.borrowForm.value;
      const borrowingRequest: BorrowingRequest = {
        userId: formValue.userId,
        bookId: formValue.bookId,
        borrowDate: formValue.borrowDate,
        dueDate: formValue.dueDate
      };

      this.borrowingService.createBorrowing(borrowingRequest).subscribe({
        next: (response: any) => {
          this.successMessage = 'Book borrowed successfully!';
          this.resetForm();
          this.loadAvailableBooks(); // Refresh available books
          this.isSubmitting = false;
        },
        error: (error: any) => {
          console.error('Error creating borrowing:', error);
          this.errorMessage = error.error?.message || 'Failed to borrow book. Please try again.';
          this.isSubmitting = false;
        }
      });
    }
  }

  resetForm() {
    this.borrowForm.reset({
      borrowDate: this.today
    });
    this.selectedBook = null;
    this.userBorrowings = [];
    this.successMessage = '';
    this.errorMessage = '';
  }

  isOverdue(dueDate: string): boolean {
    return new Date(dueDate) < new Date();
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }

  get selectedUserId(): number {
    return this.borrowForm.get('userId')?.value;
  }

  get minDueDate(): string {
    const borrowDate = this.borrowForm.get('borrowDate')?.value;
    if (borrowDate) {
      const minDate = new Date(borrowDate);
      minDate.setDate(minDate.getDate() + 1);
      return minDate.toISOString().split('T')[0];
    }
    return this.today;
  }
}