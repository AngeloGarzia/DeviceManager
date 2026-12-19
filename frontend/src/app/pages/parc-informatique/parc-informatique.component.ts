import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import {
  AtelierResponsable,
  MachineInformatique,
  ParcInformatiqueSummary,
  ParcPublicShare,
  ParcSection
} from '../../models/models';
import { ParcInformatiqueService } from '../../services/parc-informatique.service';
import { MachineInformatiqueService } from '../../services/machine-informatique.service';
import { AtelierService } from '../../services/atelier.service';
import { AuthService } from '../../services/auth.service';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';
import { apiErrorMessage } from '../../shared/api-error';
import { machineStatutLabel } from '../../shared/machine-info-labels';

@Component({
  selector: 'app-parc-informatique',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCardModule,
    MatProgressSpinnerModule,
    MatCheckboxModule,
    MatSlideToggleModule,
    ConfirmDialogComponent
  ],
  templateUrl: './parc-informatique.component.html',
  styleUrl: './parc-informatique.component.scss'
})
export class ParcInformatiqueComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly parcService = inject(ParcInformatiqueService);
  private readonly machineService = inject(MachineInformatiqueService);
  private readonly atelierService = inject(AtelierService);

  readonly parc = signal<ParcInformatiqueSummary | null>(null);
  readonly machines = signal<MachineInformatique[]>([]);
  readonly users = signal<AtelierResponsable[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);
  readonly editingParc = signal(false);
  readonly deleteSectionTarget = signal<ParcSection | null>(null);
  readonly shares = signal<ParcPublicShare[]>([]);
  readonly shareSending = signal(false);
  readonly revokeShareTarget = signal<ParcPublicShare | null>(null);
  readonly lastShareUrl = signal<string | null>(null);
  readonly statutLabel = machineStatutLabel;

  query = '';
  shareEmail = '';
  sectionFilter: number | null = null;
  newSectionNom = '';
  renameSectionId: number | null = null;
  renameSectionNom = '';
  editNom = '';
  editUtilise = true;
  editAdresse = '';
  editVille = '';
  editCodePostal = '';
  editEmail = '';
  editTelephone = '';
  editResponsableIds: number[] = [];

  ngOnInit(): void {
    this.reload();
    if (this.auth.isAdmin()) {
      this.atelierService.listUsers().subscribe({
        next: (list) => this.users.set(list),
        error: () => this.users.set([])
      });
      this.loadShares();
    }
  }

  loadShares(): void {
    this.parcService.listShares().subscribe({
      next: (shares) => this.shares.set(shares),
      error: () => this.shares.set([])
    });
  }

  sendShare(): void {
    const email = this.shareEmail.trim();
    if (!email || this.shareSending()) {
      return;
    }
    this.shareSending.set(true);
    this.error.set(null);
    this.parcService.sendShare(email).subscribe({
      next: (result) => {
        this.shareSending.set(false);
        this.shareEmail = '';
        const localUrl = `${window.location.origin}${result.publicPath}`;
        this.lastShareUrl.set(localUrl);
        this.success.set(result.message);
        this.loadShares();
      },
      error: (err) => {
        this.shareSending.set(false);
        this.error.set(apiErrorMessage(err, 'Envoi du lien impossible.'));
      }
    });
  }

  copyShareUrl(): void {
    const url = this.lastShareUrl();
    if (!url || !navigator.clipboard) {
      return;
    }
    void navigator.clipboard.writeText(url).then(() => this.success.set('Lien copié.'));
  }

  confirmRevokeShare(): void {
    const share = this.revokeShareTarget();
    if (!share) {
      return;
    }
    this.parcService.revokeShare(share.id).subscribe({
      next: () => {
        this.revokeShareTarget.set(null);
        this.success.set('Lien de consultation révoqué.');
        this.loadShares();
      },
      error: (err) => {
        this.revokeShareTarget.set(null);
        this.error.set(apiErrorMessage(err, 'Révocation du lien impossible.'));
      }
    });
  }

  reload(): void {
    this.loading.set(true);
    this.error.set(null);
    this.parcService.current().subscribe({
      next: (parc) => {
        this.parc.set(parc);
        this.loadMachines();
      },
      error: (err) => {
        this.error.set(apiErrorMessage(err, 'Impossible de charger le parc informatique.'));
        this.loading.set(false);
      }
    });
  }

  loadMachines(): void {
    this.machineService.list(this.query, this.sectionFilter).subscribe({
      next: (items) => {
        this.machines.set(items);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(apiErrorMessage(err, 'Impossible de charger les machines.'));
        this.loading.set(false);
      }
    });
  }

  startEditParc(): void {
    const parc = this.parc();
    if (!parc) {
      return;
    }
    this.editNom = parc.nom;
    this.editUtilise = parc.utilise !== false;
    this.editAdresse = parc.coordonnees?.adresse?.ligne1 || '';
    this.editVille = parc.coordonnees?.adresse?.ville || '';
    this.editCodePostal = parc.coordonnees?.adresse?.codePostal || '';
    this.editEmail = parc.coordonnees?.emails?.find((e) => e.principal)?.valeur
      || parc.coordonnees?.emails?.[0]?.valeur
      || '';
    this.editTelephone = parc.coordonnees?.telephones?.find((t) => t.principal)?.valeur
      || parc.coordonnees?.telephones?.[0]?.valeur
      || '';
    this.editResponsableIds = (parc.responsables || []).map((r) => r.id);
    this.editingParc.set(true);
  }

  toggleResponsable(id: number, checked: boolean): void {
    if (checked) {
      if (!this.editResponsableIds.includes(id)) {
        this.editResponsableIds = [...this.editResponsableIds, id];
      }
      return;
    }
    this.editResponsableIds = this.editResponsableIds.filter((x) => x !== id);
  }

  saveParc(): void {
    const parc = this.parc();
    if (!parc) {
      return;
    }
    this.error.set(null);
    this.parcService
      .update(parc.id, {
        nom: this.editNom.trim(),
        utilise: this.editUtilise,
        adresse: {
          ligne1: this.editAdresse.trim() || undefined,
          ville: this.editVille.trim() || undefined,
          codePostal: this.editCodePostal.trim() || undefined
        },
        emails: this.editEmail.trim() ? [{ valeur: this.editEmail.trim(), principal: true }] : [],
        telephones: this.editTelephone.trim()
          ? [{ valeur: this.editTelephone.trim(), principal: true }]
          : [],
        reseauxSociaux: parc.coordonnees?.reseauxSociaux || [],
        responsableIds: this.editResponsableIds
      })
      .subscribe({
        next: (updated) => {
          this.parc.set(updated);
          this.editingParc.set(false);
          this.success.set('Parc informatique enregistré.');
        },
        error: (err) => this.error.set(apiErrorMessage(err, 'Enregistrement du parc impossible.'))
      });
  }

  addSection(): void {
    const nom = this.newSectionNom.trim();
    if (!nom) {
      return;
    }
    this.parcService.createSection(nom).subscribe({
      next: () => {
        this.newSectionNom = '';
        this.reload();
      },
      error: (err) => this.error.set(apiErrorMessage(err, 'Création de section impossible.'))
    });
  }

  startRenameSection(section: ParcSection): void {
    this.renameSectionId = section.id;
    this.renameSectionNom = section.nom;
  }

  saveRenameSection(): void {
    if (this.renameSectionId == null) {
      return;
    }
    this.parcService.updateSection(this.renameSectionId, this.renameSectionNom.trim()).subscribe({
      next: () => {
        this.renameSectionId = null;
        this.reload();
      },
      error: (err) => this.error.set(apiErrorMessage(err, 'Renommage de section impossible.'))
    });
  }

  responsablesLabel(parc: ParcInformatiqueSummary): string {
    if (!parc.responsables?.length) {
      return '—';
    }
    return parc.responsables
      .map((r) => `${r.prenom || ''} ${r.nom || ''}`.trim() || r.username)
      .join(', ');
  }

  confirmDeleteSection(): void {
    const section = this.deleteSectionTarget();
    if (!section) {
      return;
    }
    this.parcService.deleteSection(section.id).subscribe({
      next: () => {
        this.deleteSectionTarget.set(null);
        if (this.sectionFilter === section.id) {
          this.sectionFilter = null;
        }
        this.reload();
      },
      error: (err) => {
        this.deleteSectionTarget.set(null);
        this.error.set(apiErrorMessage(err, 'Suppression de section impossible.'));
      }
    });
  }
}
