import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-sign-in',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="sign-in-container">
      <div class="sign-in-card">
        <h2>BLIS - Library Management System</h2>
        <h3>Sign In</h3>
        
        <form (ngSubmit)="onSubmit()" class="sign-in-form">
          <div class="form-group">
            <label for="email">Email:</label>
            <input 
              type="email" 
              id="email" 
              [(ngModel)]="loginData.username" 
              name="email" 
              required 
              placeholder="Enter your email"
            >
          </div>
          
          <div class="form-group">
            <label for="password">Password:</label>
            <input 
              type="password" 
              id="password" 
              [(ngModel)]="loginData.password" 
              name="password" 
              required 
              placeholder="Enter your password"
            >
          </div>
          
          <button type="submit" class="sign-in-btn" [disabled]="isLoading">
            {{ isLoading ? 'Signing In...' : 'Sign In' }}
          </button>
          
          <div *ngIf="errorMessage" class="error-message">
            {{ errorMessage }}
          </div>
        </form>
        
        <div class="demo-credentials">
          <h4>Demo Credentials:</h4>
          <p><strong>Admin:</strong> admin&#64;blis.com / admin123</p>
          <p><strong>Staff:</strong> staff&#64;blis.com / staff123</p>
          <p><strong>Borrower:</strong> alice&#64;email.com / alice123</p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .sign-in-container {
      display: flex;
      justify-content: center;
      align-items: center;
      min-height: 100vh;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      padding: 20px;
    }
    
    .sign-in-card {
      background: white;
      padding: 2rem;
      border-radius: 10px;
      box-shadow: 0 10px 25px rgba(0,0,0,0.1);
      width: 100%;
      max-width: 400px;
    }
    
    h2 {
      color: #333;
      text-align: center;
      margin-bottom: 0.5rem;
      font-size: 1.5rem;
    }
    
    h3 {
      color: #666;
      text-align: center;
      margin-bottom: 2rem;
      font-weight: 400;
    }
    
    .form-group {
      margin-bottom: 1.5rem;
    }
    
    label {
      display: block;
      margin-bottom: 0.5rem;
      color: #333;
      font-weight: 500;
    }
    
    input {
      width: 100%;
      padding: 0.75rem;
      border: 2px solid #ddd;
      border-radius: 5px;
      font-size: 1rem;
      box-sizing: border-box;
    }
    
    input:focus {
      outline: none;
      border-color: #667eea;
    }
    
    .sign-in-btn {
      width: 100%;
      padding: 0.75rem;
      background: #667eea;
      color: white;
      border: none;
      border-radius: 5px;
      font-size: 1rem;
      cursor: pointer;
      transition: background 0.3s;
    }
    
    .sign-in-btn:hover:not(:disabled) {
      background: #5a6fd8;
    }
    
    .sign-in-btn:disabled {
      background: #ccc;
      cursor: not-allowed;
    }
    
    .error-message {
      color: #dc3545;
      text-align: center;
      margin-top: 1rem;
      padding: 0.5rem;
      background: #f8d7da;
      border-radius: 5px;
    }
    
    .demo-credentials {
      margin-top: 2rem;
      padding: 1rem;
      background: #f8f9fa;
      border-radius: 5px;
      font-size: 0.9rem;
    }
    
    .demo-credentials h4 {
      margin: 0 0 0.5rem 0;
      color: #333;
    }
    
    .demo-credentials p {
      margin: 0.25rem 0;
      color: #666;
    }
  `]
})
export class SignInComponent {
  loginData = {
    username: '',
    password: ''
  };
  
  isLoading = false;
  errorMessage = '';

  constructor(
    private userService: UserService,
    private router: Router
  ) {}

  onSubmit() {
    if (!this.loginData.username || !this.loginData.password) {
      this.errorMessage = 'Please fill in all fields';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.userService.login(this.loginData).subscribe({
      next: (response: any) => {
        console.log('Login successful:', response);
        // Store token in localStorage
        if (response.token) {
          localStorage.setItem('authToken', response.token);
          localStorage.setItem('userRole', response.role);
          localStorage.setItem('userName', response.name);
        }
        this.router.navigate(['/dashboard']);
      },
      error: (error: any) => {
        console.error('Login failed:', error);
        this.errorMessage = 'Invalid email or password. Please try again.';
        this.isLoading = false;
      },
      complete: () => {
        this.isLoading = false;
      }
    });
  }
}