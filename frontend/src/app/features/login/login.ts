import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { MockUser } from '../../shared/models/auth.model';
import { getApiErrorMessage } from '../../shared/utils/api-error';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly users = signal<MockUser[]>([]);
  readonly selectedUsername = signal('');
  readonly loadingUsers = signal(true);
  readonly submitting = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    if (this.auth.isAuthenticated()) {
      void this.router.navigate(['/applications']);
      return;
    }
    this.auth.getUsers().subscribe({
      next: (users) => {
        this.users.set(users);
        this.selectedUsername.set(users[0]?.username ?? '');
        this.loadingUsers.set(false);
      },
      error: (err: unknown) => {
        this.error.set(getApiErrorMessage(err, 'Could not load available users.'));
        this.loadingUsers.set(false);
      },
    });
  }

  selectedUser(): MockUser | undefined {
    return this.users().find((user) => user.username === this.selectedUsername());
  }

  login(): void {
    const user = this.users().find((item) => item.username === this.selectedUsername());
    if (!user || this.submitting()) return;
    this.submitting.set(true);
    this.error.set('');
    this.auth.login(user).subscribe({
      next: () => void this.router.navigate(['/applications']),
      error: (err: unknown) => {
        this.error.set(getApiErrorMessage(err, 'Login failed. Please try again.'));
        this.submitting.set(false);
      },
    });
  }
}
