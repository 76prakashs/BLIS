import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Borrowing, CreateBorrowingRequest, UpdateBorrowingRequest } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class BorrowingService {
  private apiUrl = 'http://localhost:8083/api/borrowings';

  constructor(private http: HttpClient) {}

  getAllBorrowings(): Observable<Borrowing[]> {
    return this.http.get<Borrowing[]>(this.apiUrl);
  }

  getBorrowingById(id: number): Observable<Borrowing> {
    return this.http.get<Borrowing>(`${this.apiUrl}/${id}`);
  }

  createBorrowing(borrowing: CreateBorrowingRequest): Observable<Borrowing> {
    return this.http.post<Borrowing>(this.apiUrl, borrowing);
  }

  updateBorrowing(id: number, borrowing: UpdateBorrowingRequest): Observable<Borrowing> {
    return this.http.put<Borrowing>(`${this.apiUrl}/${id}`, borrowing);
  }

  deleteBorrowing(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  returnBook(id: number): Observable<Borrowing> {
    const returnDate = new Date().toISOString().split('T')[0];
    return this.updateBorrowing(id, { returnDate });
  }

  getUserBorrowings(userId: number): Observable<Borrowing[]> {
    return this.http.get<Borrowing[]>(`${this.apiUrl}/user/${userId}`);
  }
}