import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, CurrencyPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApplicationService } from '../application.service';
import { ApplicationDetailsResponse, ApplicationStatus, DecisionType } from '../../../shared/models/application.model';
import { AuthService } from '../../../core/auth/auth.service';
import { getApiErrorMessage } from '../../../shared/utils/api-error';

@Component({
  selector: 'app-application-details',
  imports: [DatePipe, DecimalPipe, CurrencyPipe, RouterLink, ReactiveFormsModule],
  templateUrl: './application-details.html',
  styleUrl: './application-details.scss',
})
export class ApplicationDetails implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly applications = inject(ApplicationService);
  private readonly fb = inject(FormBuilder);
  readonly auth = inject(AuthService);

  readonly application = signal<ApplicationDetailsResponse | null>(null);
  readonly loading = signal(true);
  readonly submitting = signal(false);
  readonly error = signal('');
  readonly actionError = signal('');
  readonly successMessage = signal('');

  readonly decisionForm = this.fb.nonNullable.group({
    comment: ['', Validators.maxLength(1024)],
  });

  private applicationId = '';

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.applicationId = params.get('id') ?? '';
      this.load();
    });
  }

  load(): void {
    if (!this.applicationId) return;
    this.loading.set(true);
    this.error.set('');
    this.applications.getApplication(this.applicationId).subscribe({
      next: (item) => { this.application.set(item); this.loading.set(false); },
      error: (err: unknown) => { this.error.set(getApiErrorMessage(err, 'Could not load this application.')); this.loading.set(false); },
    });
  }

  submitDecision(decisionType: DecisionType): void {
    const item = this.application();
    if (!item || item.status !== 'PENDING' || this.submitting()) return;
    this.submitting.set(true);
    this.actionError.set('');
    this.successMessage.set('');
    this.applications.submitDecision(item.id, {
      decisionType,
      comment: this.decisionForm.controls.comment.value.trim() || undefined,
    }).subscribe({
      next: () => {
        this.decisionForm.reset({ comment: '' });
        this.successMessage.set(decisionType === 'APPROVE' ? 'Your approval has been recorded.' : 'Your rejection has been recorded.');
        this.submitting.set(false);
        this.load();
      },
      error: (err: unknown) => { this.actionError.set(getApiErrorMessage(err, 'Could not submit your decision.')); this.submitting.set(false); },
    });
  }

  statusLabel(status: ApplicationStatus): string { return status.charAt(0) + status.slice(1).toLowerCase(); }
  get approvalCount(): number { return this.application()?.decisions.filter((d) => d.decisionType === 'APPROVE').length ?? 0; }
  get progressPercent(): number {
    const item = this.application();
    if (!item || item.requiredApprovals === 0) return 0;
    return Math.min(100, this.approvalCount / item.requiredApprovals * 100);
  }
  get hasCurrentUserDecided(): boolean {
    const username = this.auth.currentUser()?.username;
    return !!username && (this.application()?.decisions.some((decision) => decision.approverId === username) ?? false);
  }

  get canDecide(): boolean {
    return this.auth.currentUser()?.role === 'APPROVER'
      && this.application()?.status === 'PENDING'
      && !this.hasCurrentUserDecided;
  }
}
