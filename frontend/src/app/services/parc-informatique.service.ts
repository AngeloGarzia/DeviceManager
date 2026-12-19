import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  ParcInformatiqueRequest,
  ParcInformatiqueSummary,
  ParcPublicShare,
  ParcPublicShareSendResponse,
  ParcSection
} from '../models/models';

@Injectable({ providedIn: 'root' })
export class ParcInformatiqueService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/api/parcs`;

  current(): Observable<ParcInformatiqueSummary> {
    return this.http.get<ParcInformatiqueSummary>(`${this.base}/current`);
  }

  list(): Observable<ParcInformatiqueSummary[]> {
    return this.http.get<ParcInformatiqueSummary[]>(this.base);
  }

  update(id: number, payload: ParcInformatiqueRequest): Observable<ParcInformatiqueSummary> {
    return this.http.put<ParcInformatiqueSummary>(`${this.base}/${id}`, payload);
  }

  createSection(nom: string): Observable<ParcSection> {
    return this.http.post<ParcSection>(`${this.base}/sections`, { nom });
  }

  updateSection(id: number, nom: string): Observable<ParcSection> {
    return this.http.put<ParcSection>(`${this.base}/sections/${id}`, { nom });
  }

  deleteSection(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/sections/${id}`);
  }

  listShares(): Observable<ParcPublicShare[]> {
    return this.http.get<ParcPublicShare[]>(`${this.base}/shares`);
  }

  sendShare(email: string): Observable<ParcPublicShareSendResponse> {
    return this.http.post<ParcPublicShareSendResponse>(`${this.base}/shares`, { email });
  }

  revokeShare(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/shares/${id}`);
  }
}
