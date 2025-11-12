import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Publisher, CreatePublisherRequest, UpdatePublisherRequest } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class PublisherService {
  private apiUrl = 'http://localhost:8083/api/publishers';

  constructor(private http: HttpClient) {}

  getAllPublishers(): Observable<Publisher[]> {
    return this.http.get<Publisher[]>(this.apiUrl);
  }

  getPublisherById(id: number): Observable<Publisher> {
    return this.http.get<Publisher>(`${this.apiUrl}/${id}`);
  }

  createPublisher(publisher: CreatePublisherRequest): Observable<Publisher> {
    return this.http.post<Publisher>(this.apiUrl, publisher);
  }

  updatePublisher(id: number, publisher: UpdatePublisherRequest): Observable<Publisher> {
    return this.http.put<Publisher>(`${this.apiUrl}/${id}`, publisher);
  }

  deletePublisher(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}