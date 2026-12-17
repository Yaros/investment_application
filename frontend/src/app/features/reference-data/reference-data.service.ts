import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CategoryResponse, CostCenterResponse } from '../../shared/models/reference-data.model';

@Injectable({ providedIn: 'root' })
export class ReferenceDataService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/api/categories`;

  getCategories(): Observable<CategoryResponse[]> {
    return this.http.get<CategoryResponse[]>(this.baseUrl);
  }

  getCostCenters(categoryId: string): Observable<CostCenterResponse[]> {
    return this.http.get<CostCenterResponse[]>(`${this.baseUrl}/${categoryId}/cost-centers`);
  }
}
