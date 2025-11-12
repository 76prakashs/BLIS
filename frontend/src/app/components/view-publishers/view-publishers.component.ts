import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PublisherService } from '../../services/publisher.service';

interface Publisher {
  id: number;
  name: string;
  location: string;
  contactDetails: string;
  active: boolean;
  totalBooks?: number;
}

@Component({
  selector: 'app-view-publishers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="publishers-container">
      <header class="page-header">
        <h1>🏢 Publishers Directory</h1>
        <button class="back-btn" (click)="goBack()">← Back to Dashboard</button>
      </header>

      <!-- Search Section -->
      <div class="search-section">
        <div class="search-bar">
          <input 
            type="text" 
            [(ngModel)]="searchTerm" 
            (input)="filterPublishers()"
            placeholder="Search publishers by name, email, or phone..."
            class="search-input"
          >
        </div>
        
        <div class="filter-section">
          <label>
            <input type="checkbox" [(ngModel)]="showActiveOnly" (change)="filterPublishers()">
            Show Active Only
          </label>
        </div>
      </div>

      <!-- Loading State -->
      <div *ngIf="isLoading" class="loading">
        <p>Loading publishers...</p>
      </div>

      <!-- Error State -->
      <div *ngIf="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>

      <!-- Publishers Grid -->
      <div *ngIf="!isLoading && filteredPublishers.length > 0" class="publishers-grid">
        <div *ngFor="let publisher of filteredPublishers" class="publisher-card">
          <div class="publisher-header">
            <h3>{{ publisher.name }}</h3>
            <div class="publisher-status">
              <span class="status-badge" [class.active]="publisher.active" [class.inactive]="!publisher.active">
                {{ publisher.active ? 'Active' : 'Inactive' }}
              </span>
            </div>
          </div>
          
          <div class="publisher-details">
            <div class="contact-info">
              <p *ngIf="publisher.contactDetails" class="contact">
                <strong>� Contact:</strong> 
                {{ publisher.contactDetails }}
              </p>
              <p *ngIf="publisher.location" class="location">
                <strong>� Location:</strong> 
                {{ publisher.location }}
              </p>
            </div>
          </div>
          
          <div class="publisher-info" *ngIf="publisher.totalBooks !== undefined">
            <p><strong>📚 Total Books:</strong> {{ publisher.totalBooks }}</p>
          </div>
          
          <div class="publisher-actions">
            <button 
              class="view-books-btn"
              (click)="viewPublisherBooks(publisher)"
            >
              View Books by This Publisher
            </button>
          </div>
        </div>
      </div>

      <!-- No Publishers Found -->
      <div *ngIf="!isLoading && filteredPublishers.length === 0 && publishers.length > 0" class="no-results">
        <p>No publishers found matching your search criteria.</p>
      </div>

      <!-- No Publishers at All -->
      <div *ngIf="!isLoading && publishers.length === 0" class="no-publishers">
        <p>No publishers available in the directory.</p>
      </div>

      <!-- Statistics -->
      <div *ngIf="publishers.length > 0" class="stats-section">
        <div class="stats-card">
          <h3>Publisher Statistics</h3>
          <p>Total Publishers: {{ publishers.length }}</p>
          <p>Active Publishers: {{ activePublishersCount }}</p>
          <p>Inactive Publishers: {{ inactivePublishersCount }}</p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .publishers-container {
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
    
    .filter-section label {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      cursor: pointer;
    }
    
    .loading, .error-message, .no-results, .no-publishers {
      text-align: center;
      padding: 2rem;
      margin: 2rem 0;
    }
    
    .error-message {
      color: #dc3545;
      background: #f8d7da;
      border-radius: 5px;
    }
    
    .publishers-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
      gap: 1.5rem;
      margin-bottom: 2rem;
    }
    
    .publisher-card {
      background: white;
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      padding: 1.5rem;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
      transition: transform 0.2s, box-shadow 0.2s;
    }
    
    .publisher-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(0,0,0,0.15);
    }
    
    .publisher-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 1rem;
    }
    
    .publisher-header h3 {
      margin: 0;
      color: #333;
      flex: 1;
      margin-right: 1rem;
    }
    
    .status-badge {
      padding: 0.25rem 0.5rem;
      border-radius: 12px;
      font-size: 0.8rem;
      font-weight: bold;
      text-align: center;
    }
    
    .status-badge.active {
      background: #d4edda;
      color: #155724;
    }
    
    .status-badge.inactive {
      background: #f8d7da;
      color: #721c24;
    }
    
    .publisher-details {
      margin-bottom: 1rem;
    }
    
    .contact-info p {
      margin: 0.5rem 0;
      color: #555;
    }
    
    .contact-info a {
      color: #007bff;
      text-decoration: none;
    }
    
    .contact-info a:hover {
      text-decoration: underline;
    }
    
    .publisher-description {
      margin-top: 1rem;
      padding-top: 1rem;
      border-top: 1px solid #e0e0e0;
    }
    
    .description-text {
      color: #666;
      font-style: italic;
      line-height: 1.4;
    }
    
    .publisher-actions {
      margin-top: 1rem;
      padding-top: 1rem;
      border-top: 1px solid #e0e0e0;
    }
    
    .view-books-btn {
      width: 100%;
      padding: 0.75rem;
      background: #007bff;
      color: white;
      border: none;
      border-radius: 5px;
      cursor: pointer;
      font-size: 1rem;
      transition: background 0.3s;
    }
    
    .view-books-btn:hover {
      background: #0056b3;
    }
    
    .stats-section {
      margin-top: 2rem;
    }
    
    .stats-card {
      background: #f8f9fa;
      padding: 1.5rem;
      border-radius: 8px;
      border-left: 4px solid #28a745;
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
export class ViewPublishersComponent implements OnInit {
  publishers: Publisher[] = [];
  filteredPublishers: Publisher[] = [];
  searchTerm = '';
  showActiveOnly = true;
  isLoading = false;
  errorMessage = '';

  constructor(
    private publisherService: PublisherService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadPublishers();
  }

  loadPublishers() {
    this.isLoading = true;
    this.errorMessage = '';

    this.publisherService.getAllPublishers().subscribe({
      next: (publishers: any) => {
        this.publishers = publishers;
        this.filteredPublishers = publishers;
        this.filterPublishers();
        this.isLoading = false;
      },
      error: (error: any) => {
        console.error('Error loading publishers:', error);
        this.errorMessage = 'Failed to load publishers. Please try again.';
        this.isLoading = false;
      }
    });
  }

  filterPublishers() {
    this.filteredPublishers = this.publishers.filter(publisher => {
      const matchesSearch = !this.searchTerm || 
        publisher.name.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        (publisher.contactDetails && publisher.contactDetails.toLowerCase().includes(this.searchTerm.toLowerCase())) ||
        (publisher.location && publisher.location.toLowerCase().includes(this.searchTerm.toLowerCase()));
      
      const matchesActive = !this.showActiveOnly || publisher.active;
      
      return matchesSearch && matchesActive;
    });
  }

  viewPublisherBooks(publisher: Publisher) {
    // Navigate to view books page with publisher filter
    this.router.navigate(['/view-books'], { queryParams: { publisher: publisher.name } });
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }

  get activePublishersCount(): number {
    return this.publishers.filter(pub => pub.active).length;
  }

  get inactivePublishersCount(): number {
    return this.publishers.filter(pub => !pub.active).length;
  }
}