import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MachineInformatique } from '../../models/models';
import { PublicParcService } from '../../services/public-parc.service';
import { apiErrorMessage } from '../../shared/api-error';
import { machineStatutLabel, machineTypeCompteLabel } from '../../shared/machine-info-labels';

/** Fiche machine publique, en lecture seule et sans mot de passe. */
@Component({
  selector: 'app-public-parc-machine',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './public-parc-machine.component.html',
  styleUrl: '../public-parc/public-parc.component.scss'
})
export class PublicParcMachineComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly publicApi = inject(PublicParcService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly item = signal<MachineInformatique | null>(null);
  readonly token = signal('');
  readonly statutLabel = machineStatutLabel;
  readonly typeCompteLabel = machineTypeCompteLabel;

  ngOnInit(): void {
    const token = (this.route.snapshot.paramMap.get('token') || '').trim();
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.token.set(token);
    if (!token || !Number.isFinite(id)) {
      this.loading.set(false);
      this.error.set('Lien invalide.');
      return;
    }
    this.publicApi.machine(token, id).subscribe({
      next: (machine) => {
        this.item.set(machine);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(apiErrorMessage(err, 'Machine introuvable.'));
      }
    });
  }

  value(text?: string | null): string {
    return text && text.trim() ? text : '—';
  }
}
