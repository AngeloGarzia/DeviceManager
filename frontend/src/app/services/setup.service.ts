import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AppSetting } from '../models/models';

export interface MailTestResponse {
  success: boolean;
  message: string;
  to?: string;
}

export interface ActivityReportSendResponse {
  periodKey: string;
  periodLabel: string;
  casinoCount: number;
  mailCount: number;
  message: string;
}

@Injectable({ providedIn: 'root' })
export class SetupService {
  private readonly base = `${environment.apiUrl}/api/setup`;

  constructor(private http: HttpClient) {}

  list(): Observable<AppSetting[]> {
    return this.http.get<AppSetting[]>(this.base);
  }

  update(values: Record<string, string>): Observable<AppSetting[]> {
    return this.http.put<AppSetting[]>(this.base, { values });
  }

  testMail(): Observable<MailTestResponse> {
    return this.http.post<MailTestResponse>(`${this.base}/mail/test`, {});
  }

  sendActivityReport(): Observable<ActivityReportSendResponse> {
    return this.http.post<ActivityReportSendResponse>(`${this.base}/activity-report/send`, {});
  }
}
