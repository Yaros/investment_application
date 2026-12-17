import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthenticatedUser, LoginResponse, MockUser } from '../../shared/models/auth.model';

const TOKEN_KEY = 'investment_access_token';
const USER_KEY = 'investment_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private readonly http = inject(HttpClient);
    private readonly baseUrl = environment.apiBaseUrl;

    private readonly tokenState = signal<string | null>(
        sessionStorage.getItem(TOKEN_KEY)
    );

    private readonly userState = signal<AuthenticatedUser | null>(this.readUser());
    readonly currentUser = this.userState.asReadonly();
    readonly isAuthenticated = computed(() => !!this.tokenState() && !!this.userState());

    getUsers(): Observable<MockUser[]> {
        return this.http.get<MockUser[]>(`${this.baseUrl}/api/auth/users`);
    }

    login(user: MockUser): Observable<void> {
        return this.http.post<LoginResponse>(`${this.baseUrl}/api/auth/login`, {
            username: user.username,
        }).pipe(
            tap((response) => {
                sessionStorage.setItem(TOKEN_KEY, response.accessToken);
                sessionStorage.setItem(USER_KEY, JSON.stringify(user));
                this.tokenState.set(response.accessToken);
                this.userState.set(user);
            }),
            map(() => undefined),
        );
    }

    logout(): void {
        sessionStorage.removeItem(TOKEN_KEY);
        sessionStorage.removeItem(USER_KEY);
        this.tokenState.set(null);
        this.userState.set(null);
    }

    getToken(): string | null {
        return sessionStorage.getItem(TOKEN_KEY);
    }

    hasRole(roles: string[]): boolean {
        const user = this.userState();
        return !!user && roles.includes(user.role);
    }

    private readUser(): AuthenticatedUser | null {
        try {
            const value = sessionStorage.getItem(USER_KEY);
            return value ? JSON.parse(value) as AuthenticatedUser : null;
        } catch {
            return null;
        }
    }
}
