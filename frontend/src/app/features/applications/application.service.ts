import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  ApplicationDetailsResponse,
  ApplicationResponse,
  ApplicationStatus,
  CreateApplicationRequest,
  DecisionResponse,
  PageResponse,
  SubmitDecisionRequest,
} from '../../shared/models/application.model';

@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/api/applications`;

  getApplications(page = 0, size = 10, status?: ApplicationStatus | ''): Observable<PageResponse<ApplicationResponse>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (status) params = params.set('status', status);
    return this.http.get<PageResponse<ApplicationResponse>>(this.baseUrl, { params });
  }

  getApplication(id: string): Observable<ApplicationDetailsResponse> {
    return this.http.get<ApplicationDetailsResponse>(`${this.baseUrl}/${id}`);
  }

  createApplication(request: CreateApplicationRequest): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(this.baseUrl, request);
  }

  submitDecision(id: string, request: SubmitDecisionRequest): Observable<DecisionResponse> {
    return this.http.post<DecisionResponse>(`${this.baseUrl}/${id}/decisions`, request);
  }
}
