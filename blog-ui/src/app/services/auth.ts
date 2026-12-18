import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthResponse, LoginRequest, RegisterRequest, User } from '../models/models';
import { GATEWAY_URL } from './api.config';

const STORAGE_KEY = 'blogSiteUser';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  private apiUrl = `${GATEWAY_URL}/auth`;

  register(userData: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, userData);
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials);
  }

  // --- Demo session handling: the logged-in user is kept in localStorage. ---
  // NOTE: this is not secure identity proof (no JWT yet); see README "Known limitations".

  saveUser(user: User): void {
    const { userId, username, email } = user;
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ userId, username, email }));
  }

  getUser(): User | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as User) : null;
  }

  getUserId(): number | null {
    return this.getUser()?.userId ?? null;
  }

  isLoggedIn(): boolean {
    return this.getUser() !== null;
  }

  logout(): void {
    localStorage.removeItem(STORAGE_KEY);
  }
}
