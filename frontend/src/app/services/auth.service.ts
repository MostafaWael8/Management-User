import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { getAuthLoginUrl, getSpringBackendBaseUrl } from '../components/auth/spring.config';

interface LoginRequest {
  username: string;
  password: string;
}

interface LoginResponse {
  token?: string;
  accessToken?: string;
  jwt?: string;
  access_token?: string;
  roles?: string[];
  authorities?: string[];
  role?: string;
  username?: string;
  user?: { username?: string };
  message?: string;
}

interface MeResponse {
  username?: string;
  roles?: string[];
  name?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly accessTokenKey = 'spring_access_token';
  private readonly userRolesKey = 'spring_user_roles';
  private readonly currentUserKey = 'spring_current_user';
  private readonly authStateSubject = new BehaviorSubject<boolean>(this.hasStoredToken());
  readonly authState$ = this.authStateSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {}

  login(username: string, password: string): Observable<LoginResponse> {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    const body: LoginRequest = { username, password };

    return this.http.post<LoginResponse>(getAuthLoginUrl(), body, { headers }).pipe(
      tap((response) => {
        const token = this.extractToken(response);
        const roles = this.extractRoles(response);
        const resolvedUsername = this.extractUsername(response, username);

        if (token) {
          this.storeAuth(token, roles, resolvedUsername);
          this.authStateSubject.next(true);
        } else {
          this.clearAuth();
          this.authStateSubject.next(false);
        }
      })
    );
  }

  logout(): void {
    this.clearAuth();
    this.authStateSubject.next(false);
    this.router.navigate(['/login']);
  }

  getToken(): string {
    return localStorage.getItem(this.accessTokenKey) ?? '';
  }

  private clearAuth(): void {
    localStorage.removeItem(this.accessTokenKey);
    localStorage.removeItem(this.userRolesKey);
    localStorage.removeItem(this.currentUserKey);
  }

  private hasStoredToken(): boolean {
    return !!localStorage.getItem(this.accessTokenKey);
  }

  getRoles(): string[] {
    const storedRoles = localStorage.getItem(this.userRolesKey);
    if (!storedRoles) {
      return [];
    }

    try {
      const parsed = JSON.parse(storedRoles) as unknown;
      return Array.isArray(parsed) ? parsed.filter((role): role is string => typeof role === 'string') : [];
    } catch {
      return [];
    }
  }

  getCurrentUser(): string {
    return localStorage.getItem(this.currentUserKey) ?? '';
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  hasRole(role: string): boolean {
    const normalizedRole = role.toUpperCase();
    return this.getRoles().some((item) => item.replace(/^ROLE_/, '').toUpperCase() === normalizedRole);
  }

  isAdmin(): boolean {
    const roles = this.getRoles();
    return roles.includes('ROLE_ADMIN') || roles.includes('ADMIN');
  }

  isUser(): boolean {
    const roles = this.getRoles();
    return roles.includes('ROLE_USER') || roles.includes('USER');
  }

  getMe(): Observable<MeResponse> {
    return this.http.get<MeResponse>(`${getSpringBackendBaseUrl()}/api/user/me`);
  }

  private extractToken(response: LoginResponse): string {
    return response.token ?? response.accessToken ?? response.jwt ?? response.access_token ?? '';
  }

  private extractRoles(response: LoginResponse): string[] {
    const rawRoles = response.roles ?? response.authorities ?? response.role ?? [];
    const values = Array.isArray(rawRoles) ? rawRoles : [rawRoles];

    return values
      .filter((entry): entry is string => typeof entry === 'string')
      .map((role) => role.replace(/^ROLE_/, '').toUpperCase())
      .filter((role, index, all) => role && all.indexOf(role) === index);
  }

  public extractUsername(response: LoginResponse, fallback: string): string {
    return response.username ?? response.user?.username ?? fallback;
  }

  private storeAuth(token: string, roles: string[], username: string): void {
    localStorage.setItem(this.accessTokenKey, token);
    localStorage.setItem(this.userRolesKey, JSON.stringify(roles));
    localStorage.setItem(this.currentUserKey, username);
  }
}
