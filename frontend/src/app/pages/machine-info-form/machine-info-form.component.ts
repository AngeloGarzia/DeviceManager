import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { startWith } from 'rxjs';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import {
  MachineIdentifiant,
  MachineInformatique,
  MachineInformatiqueRequest,
  ParcSection
} from '../../models/models';
import { AuthService } from '../../services/auth.service';
import { MachineInformatiqueService } from '../../services/machine-informatique.service';
import { ParcInformatiqueService } from '../../services/parc-informatique.service';
import { apiErrorMessage } from '../../shared/api-error';
import {
  MACHINE_FABRICANT_OPTIONS,
  MACHINE_OS_ARCHITECTURE_OPTIONS,
  MACHINE_OS_BUILD_OPTIONS,
  MACHINE_OS_EDITION_OPTIONS,
  MACHINE_OS_NOM_OPTIONS,
  MACHINE_OS_VERSION_OPTIONS,
  MACHINE_STATUT_OPTIONS,
  MACHINE_TYPE_COMPTE_OPTIONS,
  MACHINE_TYPE_SYSTEME_OPTIONS,
  filterMachineSuggestions,
  uniqueMachineSuggestions
} from '../../shared/machine-info-labels';

@Component({
  selector: 'app-machine-info-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatAutocompleteModule,
    MatCardModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './machine-info-form.component.html',
  styleUrl: './machine-info-form.component.scss'
})
export class MachineInfoFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly machines = inject(MachineInformatiqueService);
  private readonly parcs = inject(ParcInformatiqueService);
  readonly auth = inject(AuthService);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly sections = signal<ParcSection[]>([]);
  readonly parcMachines = signal<MachineInformatique[]>([]);
  readonly parcOrganisationHints = signal<string[]>([]);
  readonly parcProprietaireHints = signal<string[]>([]);
  readonly statutOptions = MACHINE_STATUT_OPTIONS;
  readonly typeCompteOptions = MACHINE_TYPE_COMPTE_OPTIONS;

  id: number | null = null;
  isEdit = false;

  readonly form = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    sectionId: this.fb.control<number | null>(null),
    nomAppareil: [''],
    fabricant: [''],
    modele: [''],
    numeroSerie: [''],
    typeSysteme: [''],
    styletTactile: [''],
    osNom: [''],
    osVersion: [''],
    osEdition: [''],
    osBuild: [''],
    osArchitecture: [''],
    dateInstallationOs: [''],
    productId: [''],
    proprietaireEnregistre: [''],
    organisationEnregistree: [''],
    processeur: [''],
    ramInstallee: [''],
    ramUtilisable: [''],
    carteMereFabricant: [''],
    carteMereProduit: [''],
    biosVersion: [''],
    biosDate: [''],
    biosMode: [''],
    gpu: [''],
    disques: [''],
    domaineGroupe: [''],
    adressesMac: [''],
    adressesIp: [''],
    utilisateurPrincipal: [''],
    secureBoot: [''],
    bitlocker: [''],
    antivirus: [''],
    statut: ['EN_SERVICE'],
    notes: [''],
    identifiants: this.fb.array([])
  });

  private readonly fabricantQuery = toSignal(
    this.form.controls.fabricant.valueChanges.pipe(startWith(this.form.controls.fabricant.value)),
    { initialValue: '' }
  );
  private readonly typeSystemeQuery = toSignal(
    this.form.controls.typeSysteme.valueChanges.pipe(startWith(this.form.controls.typeSysteme.value)),
    { initialValue: '' }
  );
  readonly fabricantSuggestions = computed(() =>
    filterMachineSuggestions(this.fabricantQuery(), MACHINE_FABRICANT_OPTIONS)
  );
  readonly typeSystemeSuggestions = computed(() =>
    filterMachineSuggestions(this.typeSystemeQuery(), MACHINE_TYPE_SYSTEME_OPTIONS)
  );

  private readonly osNomQuery = this.comboQuery('osNom');
  private readonly osVersionQuery = this.comboQuery('osVersion');
  private readonly osEditionQuery = this.comboQuery('osEdition');
  private readonly osBuildQuery = this.comboQuery('osBuild');
  private readonly osArchitectureQuery = this.comboQuery('osArchitecture');
  private readonly dateInstallationOsQuery = this.comboQuery('dateInstallationOs');
  private readonly productIdQuery = this.comboQuery('productId');
  private readonly proprietaireQuery = this.comboQuery('proprietaireEnregistre');
  private readonly organisationQuery = this.comboQuery('organisationEnregistree');

  readonly osNomSuggestions = computed(() =>
    filterMachineSuggestions(this.osNomQuery(), this.osOptions(MACHINE_OS_NOM_OPTIONS, 'osNom'))
  );
  readonly osVersionSuggestions = computed(() =>
    filterMachineSuggestions(this.osVersionQuery(), this.osOptions(MACHINE_OS_VERSION_OPTIONS, 'osVersion'))
  );
  readonly osEditionSuggestions = computed(() =>
    filterMachineSuggestions(this.osEditionQuery(), this.osOptions(MACHINE_OS_EDITION_OPTIONS, 'osEdition'))
  );
  readonly osBuildSuggestions = computed(() =>
    filterMachineSuggestions(this.osBuildQuery(), this.osOptions(MACHINE_OS_BUILD_OPTIONS, 'osBuild'))
  );
  readonly osArchitectureSuggestions = computed(() =>
    filterMachineSuggestions(
      this.osArchitectureQuery(),
      this.osOptions(MACHINE_OS_ARCHITECTURE_OPTIONS, 'osArchitecture')
    )
  );
  readonly dateInstallationOsSuggestions = computed(() =>
    filterMachineSuggestions(this.dateInstallationOsQuery(), this.osOptions([], 'dateInstallationOs'))
  );
  readonly productIdSuggestions = computed(() =>
    filterMachineSuggestions(this.productIdQuery(), this.osOptions([], 'productId'))
  );
  readonly proprietaireSuggestions = computed(() =>
    filterMachineSuggestions(
      this.proprietaireQuery(),
      uniqueMachineSuggestions(
        [`${this.auth.prenom() || ''} ${this.auth.nom() || ''}`.trim(), this.auth.username()],
        this.parcProprietaireHints(),
        this.osOptions([], 'proprietaireEnregistre')
      )
    )
  );
  readonly organisationSuggestions = computed(() =>
    filterMachineSuggestions(
      this.organisationQuery(),
      uniqueMachineSuggestions(this.parcOrganisationHints(), this.osOptions([], 'organisationEnregistree'))
    )
  );

  get identifiants(): FormArray {
    return this.form.get('identifiants') as FormArray;
  }

  ngOnInit(): void {
    this.parcs.current().subscribe({
      next: (parc) => {
        this.sections.set(parc.sections || []);
        this.parcOrganisationHints.set(
          uniqueMachineSuggestions([parc.casinoNom, parc.groupeNom, parc.nom])
        );
        this.parcProprietaireHints.set(
          uniqueMachineSuggestions(
            (parc.responsables || []).map((r) => `${r.prenom || ''} ${r.nom || ''}`.trim() || r.username)
          )
        );
      },
      error: () => {
        this.sections.set([]);
        this.parcOrganisationHints.set([]);
        this.parcProprietaireHints.set([]);
      }
    });
    this.machines.list().subscribe({
      next: (rows) => this.parcMachines.set(rows || []),
      error: () => this.parcMachines.set([])
    });
    const rawId = this.route.snapshot.paramMap.get('id');
    if (rawId) {
      this.isEdit = true;
      this.id = Number(rawId);
      this.loading.set(true);
      this.machines.get(this.id).subscribe({
        next: (machine) => {
          this.patch(machine);
          this.loading.set(false);
        },
        error: (err) => {
          this.error.set(apiErrorMessage(err, 'Machine introuvable.'));
          this.loading.set(false);
        }
      });
    } else {
      this.addIdentifiant();
    }
  }

  private comboQuery(
    controlName:
      | 'osNom'
      | 'osVersion'
      | 'osEdition'
      | 'osBuild'
      | 'osArchitecture'
      | 'dateInstallationOs'
      | 'productId'
      | 'proprietaireEnregistre'
      | 'organisationEnregistree'
  ) {
    const control = this.form.controls[controlName];
    return toSignal(control.valueChanges.pipe(startWith(control.value)), { initialValue: '' });
  }

  private osOptions(
    catalog: readonly string[],
    key:
      | 'osNom'
      | 'osVersion'
      | 'osEdition'
      | 'osBuild'
      | 'osArchitecture'
      | 'dateInstallationOs'
      | 'productId'
      | 'proprietaireEnregistre'
      | 'organisationEnregistree'
  ): string[] {
    return uniqueMachineSuggestions(
      catalog,
      this.parcMachines().map((machine) => machine[key])
    );
  }

  addIdentifiant(): void {
    this.identifiants.push(
      this.fb.group({
        id: [null as number | null],
        typeCompte: ['SESSION_WINDOWS'],
        identifiant: [''],
        motDePasse: [''],
        commentaire: ['']
      })
    );
  }

  removeIdentifiant(index: number): void {
    this.identifiants.removeAt(index);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const payload = this.toPayload();
    this.saving.set(true);
    this.error.set(null);
    const req$ =
      this.isEdit && this.id != null
        ? this.machines.update(this.id, payload)
        : this.machines.create(payload);
    req$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        void this.router.navigate(['/parc/machines', saved.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(err, 'Enregistrement de la machine impossible.'));
      }
    });
  }

  private patch(machine: MachineInformatique): void {
    this.form.patchValue({
      nom: machine.nom || '',
      sectionId: machine.sectionId ?? null,
      nomAppareil: machine.nomAppareil || '',
      fabricant: machine.fabricant || '',
      modele: machine.modele || '',
      numeroSerie: machine.numeroSerie || '',
      typeSysteme: machine.typeSysteme || '',
      styletTactile: machine.styletTactile || '',
      osNom: machine.osNom || '',
      osVersion: machine.osVersion || '',
      osEdition: machine.osEdition || '',
      osBuild: machine.osBuild || '',
      osArchitecture: machine.osArchitecture || '',
      dateInstallationOs: machine.dateInstallationOs || '',
      productId: machine.productId || '',
      proprietaireEnregistre: machine.proprietaireEnregistre || '',
      organisationEnregistree: machine.organisationEnregistree || '',
      processeur: machine.processeur || '',
      ramInstallee: machine.ramInstallee || '',
      ramUtilisable: machine.ramUtilisable || '',
      carteMereFabricant: machine.carteMereFabricant || '',
      carteMereProduit: machine.carteMereProduit || '',
      biosVersion: machine.biosVersion || '',
      biosDate: machine.biosDate || '',
      biosMode: machine.biosMode || '',
      gpu: machine.gpu || '',
      disques: machine.disques || '',
      domaineGroupe: machine.domaineGroupe || '',
      adressesMac: machine.adressesMac || '',
      adressesIp: machine.adressesIp || '',
      utilisateurPrincipal: machine.utilisateurPrincipal || '',
      secureBoot: machine.secureBoot || '',
      bitlocker: machine.bitlocker || '',
      antivirus: machine.antivirus || '',
      statut: machine.statut || 'EN_SERVICE',
      notes: machine.notes || ''
    });
    this.identifiants.clear();
    for (const row of machine.identifiants || []) {
      this.identifiants.push(
        this.fb.nonNullable.group({
          id: [row.id ?? null],
          typeCompte: [row.typeCompte || 'AUTRE'],
          identifiant: [row.identifiant || ''],
          motDePasse: [this.auth.isSuperAdmin() ? row.motDePasse || '' : ''],
          commentaire: [row.commentaire || '']
        })
      );
    }
    if (this.identifiants.length === 0) {
      this.addIdentifiant();
    }
  }

  private toPayload(): MachineInformatiqueRequest {
    const v = this.form.getRawValue();
    return {
      nom: v.nom.trim(),
      sectionId: v.sectionId,
      nomAppareil: v.nomAppareil,
      fabricant: v.fabricant,
      modele: v.modele,
      numeroSerie: v.numeroSerie,
      typeSysteme: v.typeSysteme,
      styletTactile: v.styletTactile,
      osNom: v.osNom,
      osVersion: v.osVersion,
      osEdition: v.osEdition,
      osBuild: v.osBuild,
      osArchitecture: v.osArchitecture,
      dateInstallationOs: v.dateInstallationOs,
      productId: v.productId,
      proprietaireEnregistre: v.proprietaireEnregistre,
      organisationEnregistree: v.organisationEnregistree,
      processeur: v.processeur,
      ramInstallee: v.ramInstallee,
      ramUtilisable: v.ramUtilisable,
      carteMereFabricant: v.carteMereFabricant,
      carteMereProduit: v.carteMereProduit,
      biosVersion: v.biosVersion,
      biosDate: v.biosDate,
      biosMode: v.biosMode,
      gpu: v.gpu,
      disques: v.disques,
      domaineGroupe: v.domaineGroupe,
      adressesMac: v.adressesMac,
      adressesIp: v.adressesIp,
      utilisateurPrincipal: v.utilisateurPrincipal,
      secureBoot: v.secureBoot,
      bitlocker: v.bitlocker,
      antivirus: v.antivirus,
      statut: v.statut,
      notes: v.notes,
      identifiants: (v.identifiants as MachineIdentifiant[]).map((row) => ({
        id: row.id,
        typeCompte: row.typeCompte,
        identifiant: row.identifiant,
        motDePasse: this.auth.isSuperAdmin() ? row.motDePasse : undefined,
        commentaire: row.commentaire
      }))
    };
  }
}
