import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { 
    path: 'dashboard', 
    loadComponent: () => import('./components/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  { 
    path: 'sign-in', 
    loadComponent: () => import('./components/sign-in/sign-in.component').then(m => m.SignInComponent)
  },
  { 
    path: 'view-books', 
    loadComponent: () => import('./components/view-books/view-books.component').then(m => m.ViewBooksComponent)
  },
  { 
    path: 'view-publishers', 
    loadComponent: () => import('./components/view-publishers/view-publishers.component').then(m => m.ViewPublishersComponent)
  },
  { 
    path: 'borrow-book', 
    loadComponent: () => import('./components/borrow-book/borrow-book.component').then(m => m.BorrowBookComponent)
  },
  { path: '**', redirectTo: '/dashboard' }
];