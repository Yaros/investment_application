import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApplicationService } from '../application.service';
import { ApplicationResponse, ApplicationStatus, PageResponse } from '../../../shared/models/application.model';
import { AuthService } from '../../../core/auth/auth.service';
import { getApiErrorMessage } from '../../../shared/utils/api-error';

@Component({
  selector: 'app-application-list',
  imports: [DatePipe, DecimalPipe, CurrencyPipe, RouterLink],
  templateUrl: './application-list.html',
  styleUrl: './application-list.scss',
})
export class ApplicationList implements OnInit {
  private readonly applications = inject(ApplicationService);
  readonly auth = inject(AuthService);

  readonly result = signal<PageResponse<ApplicationResponse> | null>(null);
  readonly statusFilter = signal<ApplicationStatus | ''>('');
  readonly page = signal(0);
  readonly pageSize = 10;
  readonly loading = signal(true);
  readonly error = signal('');

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.applications.getApplications(this.page(), this.pageSize, this.statusFilter()).subscribe({
      next: (result) => { this.result.set(result); this.loading.set(false); },
      error: (err: unknown) => { this.error.set(getApiErrorMessage(err)); this.loading.set(false); },
    });
  }

  setStatus(value: string): void {
    this.statusFilter.set(value as ApplicationStatus | '');
    this.page.set(0);
    this.load();
  }

  previousPage(): void { if (this.page() > 0) { this.page.update((p) => p - 1); this.load(); } }
  nextPage(): void { if (this.result() && !this.result()!.last) { this.page.update((p) => p + 1); this.load(); } }

  statusLabel(status: ApplicationStatus): string {
    return status.charAt(0) + status.slice(1).toLowerCase();
  }

  trackApplication(_index: number, item: ApplicationResponse): string { return item.id; }
}
