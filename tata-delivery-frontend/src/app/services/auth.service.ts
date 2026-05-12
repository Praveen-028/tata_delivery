import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';

export interface User {
  userId: string;
  name: string;
  email: string;
  role: string;
}

export interface LoginResponse {
  token: string;
  refreshToken: string;
  type: string;
  userId: string;
  name: string;
  email: string;
  role: string;
  expiresIn: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = '/api/auth';
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    const token = localStorage.getItem('token');
    if (token) {
      this.validateToken(token);
    }
  }

  login(userId: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, { userId, password })
      .pipe(
        tap(response => {
          localStorage.setItem('token', response.token);
          localStorage.setItem('refreshToken', response.refreshToken);
          this.currentUserSubject.next({
            userId: response.userId,
            name: response.name,
            email: response.email,
            role: response.role
          });
        })
      );
  }

  register(user: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, user);
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    this.currentUserSubject.next(null);
    this.router.navigate(['/landing']);
  }

  refreshToken(): Observable<LoginResponse> {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) {
      this.logout();
      throw new Error('No refresh token available');
    }

    return this.http.post<LoginResponse>(`${this.apiUrl}/refresh`, { refreshToken })
      .pipe(
        tap(response => {
          localStorage.setItem('token', response.token);
          localStorage.setItem('refreshToken', response.refreshToken);
          this.currentUserSubject.next({
            userId: response.userId,
            name: response.name,
            email: response.email,
            role: response.role
          });
        })
      );
  }

  forgotPassword(userId: string, email: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/forgot-password`, { userId, email });
  }

  resetPassword(userId: string, newPassword: string, resetToken: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/reset-password`, { userId, newPassword, resetToken });
  }

  changePassword(oldPassword: string, newPassword: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/change-password`, { oldPassword, newPassword });
  }

  validateToken(token: string): void {
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    this.http.get(`${this.apiUrl}/validate`, { headers }).subscribe({
      next: (response: any) => {
        if (response.valid) {
          // Token is valid, user info will be loaded from localStorage
          const user = this.getUserFromToken();
          if (user) {
            this.currentUserSubject.next(user);
          }
        } else {
          this.logout();
        }
      },
      error: () => {
        this.logout();
      }
    });
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  isCustomer(): boolean {
    return this.currentUserSubject.value?.role === 'CUSTOMER';
  }

  isAdmin(): boolean {
    return this.currentUserSubject.value?.role === 'ADMIN';
  }

  private getUserFromToken(): User | null {
    const token = this.getToken();
    if (!token) return null;

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return {
        userId: payload.sub,
        name: payload.name || '',
        email: payload.email || '',
        role: payload.role || ''
      };
    } catch {
      return null;
    }
  }
}
