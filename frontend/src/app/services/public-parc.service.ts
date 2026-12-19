import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { MachineInformatique, PublicParc } from '../models/models';

/** API publique anonyme : consultation lecture seule d'un parc informatique. */
@Injectable({ providedIn: 'root' })
export class PublicParcService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/api/public/parc`;

  byToken(token: string): Observable<PublicParc> {
    return this.http.get<PublicParc>(`${this.base}/${encodeURIComponent(token)}`);
  }

  machine(token: string, id: number): Observable<MachineInformatique> {
    return this.http.get<MachineInformatique>(
      `${this.base}/${encodeURIComponent(token)}/machines/${id}`
    );
  }
}
