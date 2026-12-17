import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ReferenceDataService } from '../../reference-data/reference-data.service';
import { ApplicationService } from '../application.service';
import { CategoryResponse, CostCenterResponse } from '../../../shared/models/reference-data.model';
import { getApiErrorMessage } from '../../../shared/utils/api-error';

@Component({
  selector: 'app-application-create',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './application-create.html',
  styleUrl: './application-create.scss',
})
export class ApplicationCreate implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly referenceData = inject(ReferenceDataService);
  private readonly applications = inject(ApplicationService);
  private readonly router = inject(Router);

  readonly categories = signal<CategoryResponse[]>([]);
  readonly costCenters = signal<CostCenterResponse[]>([]);
  readonly loadingCategories = signal(true);
  readonly loadingCostCenters = signal(false);
  readonly submitting = signal(false);
  readonly error = signal('');

  readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(255)]],
    description: ['', [Validators.required, Validators.maxLength(1024)]],
    amount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    currency: ['EUR', [Validators.required, Validators.pattern(/^[A-Za-z]{3}$/)]],
    categoryId: ['', Validators.required],
    costCenterId: ['', Validators.required],
  });

  ngOnInit(): void {
    this.referenceData.getCategories().subscribe({
      next: (items) => { this.categories.set(items); this.loadingCategories.set(false); },
      error: (err: unknown) => { this.error.set(getApiErrorMessage(err, 'Could not load categories.')); this.loadingCategories.set(false); },
    });
  }

  onCategoryChange(categoryId: string): void {
    this.form.controls.costCenterId.setValue('');
    this.costCenters.set([]);
    if (!categoryId) return;
    this.loadingCostCenters.set(true);
    this.referenceData.getCostCenters(categoryId).subscribe({
      next: (items) => { this.costCenters.set(items); this.loadingCostCenters.set(false); },
      error: (err: unknown) => { this.error.set(getApiErrorMessage(err, 'Could not load cost centers.')); this.loadingCostCenters.set(false); },
    });
  }

  submit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    if (value.amount === null) return;
    this.submitting.set(true);
    this.error.set('');
    this.applications.createApplication({
      title: value.title.trim(),
      description: value.description.trim(),
      amount: value.amount,
      currency: value.currency.toUpperCase(),
      costCenterId: value.costCenterId,
    }).subscribe({
      next: (created) => void this.router.navigate(['/applications', created.id]),
      error: (err: unknown) => { this.error.set(getApiErrorMessage(err, 'Could not create the application.')); this.submitting.set(false); },
    });
  }
}
