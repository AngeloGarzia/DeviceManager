import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { MachineInformatique, MachineInformatiqueRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class MachineInformatiqueService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/api/machines-info`;

  list(q = '', sectionId?: number | null): Observable<MachineInformatique[]> {
    let params = new HttpParams();
    if (q.trim()) {
      params = params.set('q', q.trim());
    }
    if (sectionId != null) {
      params = params.set('sectionId', String(sectionId));
    }
    return this.http.get<MachineInformatique[]>(this.base, { params });
  }

  get(id: number): Observable<MachineInformatique> {
    return this.http.get<MachineInformatique>(`${this.base}/${id}`);
  }

  create(payload: MachineInformatiqueRequest): Observable<MachineInformatique> {
    return this.http.post<MachineInformatique>(this.base, payload);
  }

  update(id: number, payload: MachineInformatiqueRequest): Observable<MachineInformatique> {
    return this.http.put<MachineInformatique>(`${this.base}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
