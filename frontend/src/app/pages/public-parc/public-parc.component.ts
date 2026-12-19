import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MachineInformatique, PublicParc } from '../../models/models';
import { PublicParcService } from '../../services/public-parc.service';
import { apiErrorMessage } from '../../shared/api-error';
import { machineStatutLabel } from '../../shared/machine-info-labels';

/** Consultation publique lecture seule de l'ensemble d'un parc informatique. */
@Component({
  selector: 'app-public-parc',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatSelectModule
  ],
  templateUrl: './public-parc.component.html',
  styleUrl: './public-parc.component.scss'
})
export class PublicParcComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly publicApi = inject(PublicParcService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly data = signal<PublicParc | null>(null);
  readonly token = signal('');
  readonly statutLabel = machineStatutLabel;

  query = '';
  sectionFilter: number | null = null;

  ngOnInit(): void {
    const token = (this.route.snapshot.paramMap.get('token') || '').trim();
    this.token.set(token);
    if (!token) {
      this.loading.set(false);
      this.error.set('Lien invalide.');
      return;
    }
    this.publicApi.byToken(token).subscribe({
      next: (data) => {
        this.data.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(apiErrorMessage(err, 'Lien invalide ou révoqué.'));
      }
    });
  }

  visibleMachines(): MachineInformatique[] {
    const machines = this.data()?.machines || [];
    const needle = this.query.trim().toLowerCase();
    return machines.filter((machine) => {
      if (this.sectionFilter != null && machine.sectionId !== this.sectionFilter) {
        return false;
      }
      if (!needle) {
        return true;
      }
      return [machine.nom, machine.fabricant, machine.modele, machine.numeroSerie, machine.osNom, machine.sectionNom]
        .some((value) => (value || '').toLowerCase().includes(needle));
    });
  }
}
