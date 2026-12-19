import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MachineInformatique } from '../../models/models';
import { AuthService } from '../../services/auth.service';
import { MachineInformatiqueService } from '../../services/machine-informatique.service';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';
import { apiErrorMessage } from '../../shared/api-error';
import { machineStatutLabel, machineTypeCompteLabel } from '../../shared/machine-info-labels';

@Component({
  selector: 'app-machine-info-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatCardModule,
    MatProgressSpinnerModule,
    ConfirmDialogComponent
  ],
  templateUrl: './machine-info-detail.component.html',
  styleUrl: './machine-info-detail.component.scss'
})
export class MachineInfoDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly machines = inject(MachineInformatiqueService);
  readonly auth = inject(AuthService);

  readonly item = signal<MachineInformatique | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly confirmDelete = signal(false);
  readonly statutLabel = machineStatutLabel;
  readonly typeCompteLabel = machineTypeCompteLabel;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading.set(true);
    this.machines.get(id).subscribe({
      next: (machine) => {
        this.item.set(machine);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(apiErrorMessage(err, 'Machine introuvable.'));
        this.loading.set(false);
      }
    });
  }

  value(text?: string | null): string {
    return text && text.trim() ? text : '—';
  }

  deleteMachine(): void {
    const machine = this.item();
    if (!machine) {
      return;
    }
    this.machines.delete(machine.id).subscribe({
      next: () => {
        this.confirmDelete.set(false);
        void this.router.navigate(['/parc']);
      },
      error: (err) => {
        this.confirmDelete.set(false);
        this.error.set(apiErrorMessage(err, 'Suppression impossible.'));
      }
    });
  }
}
