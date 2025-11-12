import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { RouterModule } from '@angular/router';
import { BookService } from '../../services/book.service';
import { UserService } from '../../services/user.service';
import { PublisherService } from '../../services/publisher.service';
import { BorrowingService } from '../../services/borrowing.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    RouterModule
  ],
  template: `
    <div class="dashboard-container">
      <div class="header">
        <h1>Library Dashboard</h1>
        <p>Manage your library efficiently</p>
      </div>
      
      <!-- Stats Cards -->
      <div class="stats-grid">
        <mat-card class="stat-card" routerLink="/view-books">
          <mat-card-content>
            <mat-icon class="stat-icon">menu_book</mat-icon>
            <div class="stat-number">{{ totalBooks }}</div>
            <div class="stat-label">Books</div>
          </mat-card-content>
        </mat-card>

        <mat-card class="stat-card" routerLink="/sign-in">
          <mat-card-content>
            <mat-icon class="stat-icon">people</mat-icon>
            <div class="stat-number">{{ totalUsers }}</div>
            <div class="stat-label">Users</div>
          </mat-card-content>
        </mat-card>

        <mat-card class="stat-card" routerLink="/view-publishers">
          <mat-card-content>
            <mat-icon class="stat-icon">business</mat-icon>
            <div class="stat-number">{{ totalPublishers }}</div>
            <div class="stat-label">Publishers</div>
          </mat-card-content>
        </mat-card>

        <mat-card class="stat-card" routerLink="/borrow-book">
          <mat-card-content>
            <mat-icon class="stat-icon">assignment</mat-icon>
            <div class="stat-number">{{ activeBorrowings }}</div>
            <div class="stat-label">Active Loans</div>
          </mat-card-content>
        </mat-card>
      </div>

      <!-- Quick Actions -->
      <div class="actions-section">
        <h3>Quick Actions</h3>
        <div class="action-buttons">
          <button mat-stroked-button routerLink="/view-books">
            <mat-icon>search</mat-icon>
            Browse Books
          </button>
          <button mat-stroked-button routerLink="/borrow-book">
            <mat-icon>library_add</mat-icon>
            Borrow Book
          </button>
          <button mat-stroked-button routerLink="/view-publishers">
            <mat-icon>business</mat-icon>
            Publishers
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard-container {
      padding: 24px;
      max-width: 1000px;
      margin: 0 auto;
      background: #fafafa;
      min-height: 100vh;
    }

    /* Header */
    .header {
      text-align: center;
      margin-bottom: 32px;
    }

    .header h1 {
      font-size: 2rem;
      color: #333;
      margin: 0 0 8px 0;
      font-weight: 400;
    }

    .header p {
      color: #666;
      margin: 0;
      font-size: 1rem;
    }

    /* Stats Grid */
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 16px;
      margin-bottom: 32px;
    }

    .stat-card {
      cursor: pointer;
      transition: all 0.2s ease;
      border-radius: 8px;
    }

    .stat-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0,0,0,0.15);
    }

    .stat-card mat-card-content {
      text-align: center;
      padding: 24px 16px;
    }

    .stat-icon {
      font-size: 2.5rem;
      width: 2.5rem;
      height: 2.5rem;
      color: #1976d2;
      margin-bottom: 12px;
    }

    .stat-number {
      font-size: 2rem;
      font-weight: 600;
      color: #333;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 0.9rem;
      color: #666;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    /* Actions Section */
    .actions-section {
      background: white;
      padding: 24px;
      border-radius: 8px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }

    .actions-section h3 {
      margin: 0 0 20px 0;
      color: #333;
      font-weight: 500;
    }

    .action-buttons {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
    }

    .action-buttons button {
      flex: 1;
      min-width: 140px;
      height: 48px;
      border-radius: 6px;
    }

    .action-buttons mat-icon {
      margin-right: 8px;
      font-size: 1.2rem;
    }

    /* Responsive */
    @media (max-width: 600px) {
      .dashboard-container {
        padding: 16px;
      }
      
      .stats-grid {
        grid-template-columns: 1fr 1fr;
        gap: 12px;
      }
      
      .action-buttons {
        flex-direction: column;
      }
      
      .action-buttons button {
        min-width: auto;
      }
    }
  `]
})
export class DashboardComponent implements OnInit {
  totalBooks = 0;
  totalUsers = 0;
  totalPublishers = 0;
  activeBorrowings = 0;

  constructor(
    private bookService: BookService,
    private userService: UserService,
    private publisherService: PublisherService,
    private borrowingService: BorrowingService
  ) {}

  ngOnInit() {
    this.loadStatistics();
  }

  private loadStatistics() {
    console.log('Loading statistics from backend...');
    
    this.bookService.getAllBooks().subscribe({
      next: (books) => {
        console.log('Books loaded:', books);
        this.totalBooks = books.length;
      },
      error: (error) => {
        console.error('Error loading books:', error);
        this.totalBooks = 0;
      }
    });

    this.userService.getAllUsers().subscribe({
      next: (users) => {
        console.log('Users loaded:', users);
        this.totalUsers = users.length;
      },
      error: (error) => {
        console.error('Error loading users:', error);
        this.totalUsers = 0;
      }
    });

    this.publisherService.getAllPublishers().subscribe({
      next: (publishers) => {
        console.log('Publishers loaded:', publishers);
        this.totalPublishers = publishers.length;
      },
      error: (error) => {
        console.error('Error loading publishers:', error);
        this.totalPublishers = 0;
      }
    });

    this.borrowingService.getAllBorrowings().subscribe({
      next: (borrowings) => {
        console.log('Borrowings loaded:', borrowings);
        this.activeBorrowings = borrowings.filter(b => !b.returnDate).length;
      },
      error: (error) => {
        console.error('Error loading borrowings:', error);
        this.activeBorrowings = 0;
      }
    });
  }
}