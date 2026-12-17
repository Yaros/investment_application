import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorResponse } from '../models/api-error.model';

export function getApiErrorMessage(error: unknown, fallback = 'Something went wrong. Please try again.'): string {
  if (!(error instanceof HttpErrorResponse)) return fallback;
  const body = error.error as ApiErrorResponse | string | null;
  if (body && typeof body === 'object') {
    if (body.errors?.length) return body.errors.join(' ');
    if (body.message) return body.message;
  }
  if (typeof body === 'string' && body.trim()) return body;
  if (error.status === 0) return 'Cannot connect to the server. Check that the backend is running.';
  if (error.status === 403) return 'You do not have permission to perform this action.';
  return fallback;
}
