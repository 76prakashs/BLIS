export interface Book {
  id?: number;
  title: string;
  author: string;
  isbn: string;
  totalCopies: number;
  availableCopies: number;
  publisherId: number;
  publisher?: Publisher;
}

export interface CreateBookRequest {
  title: string;
  author: string;
  isbn: string;
  totalCopies: number;
  publisherId: number;
}

export interface UpdateBookRequest {
  title: string;
  author: string;
  isbn: string;
  totalCopies: number;
  publisherId: number;
}

export interface Publisher {
  id?: number;
  name: string;
  location: string;
  contactDetails: string;
  active: boolean;
  totalBooks?: number;
}

export interface CreatePublisherRequest {
  name: string;
  location: string;
  contactDetails: string;
}

export interface UpdatePublisherRequest {
  name: string;
  location: string;
  contactDetails: string;
}

export interface User {
  id?: number;
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  role: UserRole;
}

export interface CreateUserRequest {
  username: string;
  password: string;
  firstName: string;
  lastName: string;
  email: string;
  role: UserRole;
}

export interface UpdateUserRequest {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  role: UserRole;
}

export interface Borrowing {
  id?: number;
  userId: number;
  bookId: number;
  borrowDate: string;
  dueDate: string;
  returnDate?: string;
  user?: User;
  book?: Book;
}

export interface CreateBorrowingRequest {
  userId: number;
  bookId: number;
  dueDate: string;
}

export interface UpdateBorrowingRequest {
  returnDate?: string;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  USER = 'USER'
}