export interface LoginRequest {
  username: string;
  password: string;
  /** Cookie refresh persistant + mémorisation de l'identifiant. */
  rememberMe?: boolean;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresInMs: number;
  username: string;
  nom?: string;
  prenom?: string;
  role: string;
  groupeId?: number;
  groupeNom?: string;
  atelierId?: number;
  ateliers?: AtelierSummary[];
  /** Si true, l'utilisateur doit changer son mot de passe avant d'utiliser l'app. */
  mustChangePassword?: boolean;
  mustAcceptPrivacy?: boolean;
}

export interface AtelierSummary {
  id: number;
  nom: string;
  casinoId: number;
  casinoNom: string;
  groupeId: number;
  groupeNom: string;
  label: string;
  coordonnees?: Coordonnees;
  responsables?: AtelierResponsable[];
  /** Utilisateurs ayant cet atelier comme atelier préféré. */
  utilisateursPreferes?: AtelierResponsable[];
  /** Si false, atelier non proposé aux utilisateurs (visible en Setup). */
  utilise?: boolean;
}

export interface CasinoSummary {
  id: number;
  nom: string;
  groupeId: number;
  groupeNom: string;
  /** Nombre d'ateliers rattachés (casino → atelier). */
  atelierCount?: number;
  /** Si false, casino désactivé (ateliers et alertes exclus). */
  utilise?: boolean;
}

export interface CasinoRequest {
  nom: string;
  utilise?: boolean;
}

export interface AtelierResponsable {
  id: number;
  username: string;
  nom: string;
  prenom: string;
  email: string;
}

export interface AdressePostale {
  ligne1?: string;
  ligne2?: string;
  codePostal?: string;
  ville?: string;
  pays?: string;
}

export interface EmailCoord {
  id?: number;
  valeur: string;
  principal?: boolean;
}

export interface TelephoneCoord {
  id?: number;
  valeur: string;
  label?: string;
  principal?: boolean;
}

export type TypeReseauSocial =
  | 'LINKEDIN'
  | 'FACEBOOK'
  | 'INSTAGRAM'
  | 'X'
  | 'YOUTUBE'
  | 'SITE_WEB'
  | 'AUTRE';

export interface ReseauSocial {
  id?: number;
  type: TypeReseauSocial;
  url: string;
}

export interface Coordonnees {
  id?: number;
  adresse?: AdressePostale;
  emails?: EmailCoord[];
  telephones?: TelephoneCoord[];
  reseauxSociaux?: ReseauSocial[];
}

export interface AtelierRequest {
  nom: string;
  casinoId: number;
  adresse?: AdressePostale;
  emails?: EmailCoord[];
  telephones?: TelephoneCoord[];
  reseauxSociaux?: ReseauSocial[];
  responsableIds?: number[];
  utilisateurPrefereIds?: number[];
  /** false = atelier non proposé aux utilisateurs. */
  utilise?: boolean;
}

export interface SfmContact {
  id?: number;
  nom: string;
  telephone: string;
  email: string;
  /** Si true, reçoit les e-mails de commande validée. */
  receiveOrderMails?: boolean;
  /** Technicien SFM — peut être rattaché à plusieurs SFM. */
  technicienSfm?: boolean;
}

/** Technicien SFM existant (réutilisation multi-SFM). */
export interface SfmTechnicien {
  id: number;
  nom: string;
  telephone: string;
  email: string;
  receiveOrderMails?: boolean;
  sfmIds?: number[];
  sfmNoms?: string[];
}

export interface MarqueMasOption {
  id: number;
  code?: string;
  label: string;
  value?: number;
}

export interface DenoOption {
  id: number;
  valeur: number;
  label: string;
  value?: number;
}

export interface RegleJeuxMasSummary {
  id: number;
  numero: string;
  marqueLabel?: string | null;
}

export interface RegleJeuxOption {
  id: number;
  code?: string;
  label: string;
  description?: string | null;
  fileUrl?: string | null;
  originalName?: string | null;
  contentType?: string | null;
  fileSize?: number | null;
  uploadedAt?: string | null;
  value?: number;
  masCount?: number;
  masIds?: number[];
  masses?: RegleJeuxMasSummary[];
}

export interface RegleJeuxCompressionItem {
  id: number;
  label: string;
  originalName?: string | null;
  contentType?: string | null;
  originalBytes?: number | null;
  compressedBytes?: number | null;
  savingsBytes?: number | null;
  savingsPercent?: number | null;
  compressible: boolean;
  status: string;
  detail?: string | null;
}

export interface RegleJeuxCompressionScanResponse {
  scanned: number;
  compressibleCount: number;
  currentTotalBytes: number;
  estimatedTotalBytes: number;
  estimatedSavingsBytes: number;
  items: RegleJeuxCompressionItem[];
}

export interface RegleJeuxCompressionApplyResponse {
  compressedCount: number;
  skippedCount: number;
  savedBytes: number;
  items: RegleJeuxCompressionItem[];
}

export interface Sfm {
  id: number;
  nom: string;
  responsable: string;
  telephone: string;
  email: string;
  contacts: SfmContact[];
  marqueIds?: number[];
  marques?: MarqueMasOption[];
}

export interface SfmForm {
  nom: string;
  contacts: SfmContact[];
  marqueIds: number[];
}

export type MasStatut = 'UTILISEE' | 'EN_RESERVE' | 'VENDUE' | 'DETRUITE';

export interface Mas {
  id: number;
  numero: string;
  numeroSocle?: string | null;
  tauxRedistribution?: number | null;
  dateMiseEnService?: string | null;
  typeMachine?: string | null;
  numeroSerie?: string | null;
  dateCessation?: string | null;
  destinationMachineUsagee?: string | null;
  destructionFileUrl?: string | null;
  destructionOriginalName?: string | null;
  destructionContentType?: string | null;
  destructionFileSize?: number | null;
  destructionUploadedAt?: string | null;
  marqueId: number;
  marque?: string;
  marqueLabel?: string;
  denoId?: number | null;
  denoValeur?: number | null;
  denoLabel?: string | null;
  /** true = MAS multi-dénomination (affichage « MultiDéno »). */
  multiDeno?: boolean;
  statut: MasStatut | string;
  statutLabel?: string;
  /** true si statut = UTILISEE */
  utilise: boolean;
  regleJeuxIds?: number[];
  reglesJeux?: RegleJeuxOption[];
  /** Jeton opaque pour QR public (règles de jeux). */
  publicAccessToken?: string | null;
}

/** Bloc obligatoire lors d'un changement de statut MAS (signatures FIT + champs métier). */
export interface MasStatutChangeRequest {
  dateOperation?: string | null;
  dateCessation?: string | null;
  destinationMachineUsagee?: string | null;
  acheteurType?: 'CASINO' | 'SFM' | string | null;
  casinoAcheteurId?: number | null;
  sfmAcheteurId?: number | null;
  motifNatureOperations?: string | null;
  signatureAdmin: string;
  signatureTechnicien: string;
  signataireAdminNom?: string | null;
  signataireTechnicienNom?: string | null;
}

export interface MasForm {
  numero: string;
  numeroSocle?: string | null;
  tauxRedistribution?: number | null;
  dateMiseEnService?: string | null;
  typeMachine?: string | null;
  numeroSerie?: string | null;
  dateCessation?: string | null;
  destinationMachineUsagee?: string | null;
  marqueId: number | null;
  denoId?: number | null;
  multiDeno?: boolean;
  statut: MasStatut | string;
  utilise?: boolean;
  regleJeuxIds: number[];
  statutChange?: MasStatutChangeRequest;
}

export interface DevicePhoto {
  id: number;
  photoUrl: string;
  contentType?: string;
  fileSize?: number;
  position: number;
}

export type DeviceDocumentType = 'MANUAL' | 'DATASHEET' | 'NOTICE';

export interface DeviceDocument {
  id: number;
  docType: DeviceDocumentType | string;
  fileUrl: string;
  originalName: string;
  contentType?: string;
  fileSize?: number;
}

export interface Device {
  id: number;
  nom: string;
  reference?: string | null;
  usage: string;
  informationTechnique?: string | null;
  dateAcquisition: string;
  obsolete: boolean;
  /** Quantité disponible en stock (0 = rupture). */
  stock: number;
  /** Dernier prix unitaire HT confirmé (historique devis). */
  lastUnitPriceHt?: number | null;
  lastUnitPriceAt?: string | null;
  photoUrl?: string;
  contentType?: string;
  fileSize?: number;
  photos?: DevicePhoto[];
  documents?: DeviceDocument[];
  sfmId?: number | null;
  sfmNom?: string | null;
  masId?: number | null;
  masNumero?: string | null;
  masMarque?: string | null;
  marqueId?: number | null;
  marque?: string | null;
  marqueLabel?: string | null;
}

export interface DeviceForm {
  nom: string;
  reference?: string | null;
  usage: string;
  informationTechnique?: string | null;
  dateAcquisition: string;
  obsolete: boolean;
  stock: number;
  /** Prix unitaire HT EUR à la création (optionnel). */
  unitPriceHt?: number | null;
  sfmId: number | null;
  masId: number | null;
  keepPhotoIds?: number[];
  keepDocumentIds?: number[];
  newDocumentTypes?: DeviceDocumentType[];
}

export interface OrderRequestLineForm {
  deviceId: number;
  quantite: number;
}

export interface OrderRequestForm {
  message: string;
  lignes: OrderRequestLineForm[];
}

export interface OrderRequestLine {
  id?: number;
  deviceId: number;
  pieceNom?: string;
  reference?: string;
  quantite: number;
  photoUrl?: string;
  sfmId?: number | null;
  sfmNom?: string | null;
}

export interface OrderRequest {
  id: number;
  requestedBy: string;
  technicienNom?: string;
  pieceNom?: string;
  reference?: string;
  quantite: number;
  totalPieces?: number;
  totalQuantite?: number;
  message: string;
  deviceId?: number;
  photoUrl?: string;
  status: string;
  dateDemande?: string;
  dateValidation?: string | null;
  dateReception?: string | null;
  createdAt: string;
  lignes?: OrderRequestLine[];
  devisFileUrl?: string | null;
  devisOriginalName?: string | null;
  devisContentType?: string | null;
  devisFileSize?: number | null;
  devisUploadedAt?: string | null;
}

export type TimelineEventType =
  | 'ORDER_REQUEST'
  | 'ORDER_VALIDATED'
  | 'ORDER_RECEIVED'
  | 'INTERVENTION'
  | 'INTERVENTION_TECHNIQUE'
  | 'FIT'
  | 'TODO_TACHE'
  | 'NETTOYAGE_MAS'
  | 'STOCK_ADJUSTMENT';

/** Colonnes d'abscisse (swimlanes). */
export type TimelineColumn =
  | 'COMMANDES'
  | 'BONS'
  | 'INTERVENTIONS'
  | 'FIT'
  | 'TODOS'
  | 'NETTOYAGE'
  | 'STOCK';

export interface TimelineLine {
  deviceId?: number | null;
  pieceNom?: string | null;
  pieceReference?: string | null;
  quantite?: number | null;
  stockAvant?: number | null;
  stockApres?: number | null;
  delta?: number | null;
}

export interface TimelineEvent {
  type: TimelineEventType | string;
  /** Colonne d'abscisse : COMMANDES | BONS | INTERVENTIONS | FIT | TODOS | NETTOYAGE | STOCK. */
  column?: TimelineColumn | string | null;
  at: string;
  title: string;
  subtitle?: string | null;
  acteur?: string | null;
  refType?: string | null;
  refId?: number | null;
  masId?: number | null;
  masNumero?: string | null;
  deltaStock?: number | null;
  lignes?: TimelineLine[];
}

export interface InterventionLineForm {
  deviceId: number;
  quantite: number;
}

export interface InterventionForm {
  dateIntervention: string;
  emplacement?: string | null;
  machineMas?: string | null;
  masId?: number | null;
  /** Si true + masId : crée une ligne FIT liée au bon. */
  associerFit?: boolean | null;
  motif: string;
  diagnostic?: string | null;
  travaux: string;
  observations?: string | null;
  /** Data URL PNG — obligatoire si associerFit. */
  signatureAdmin?: string | null;
  signatureTechnicien?: string | null;
  signataireAdminNom?: string | null;
  signataireTechnicienNom?: string | null;
  lignes: InterventionLineForm[];
}

export interface InterventionLine {
  id?: number;
  deviceId: number;
  pieceNom?: string;
  pieceReference?: string | null;
  quantite: number;
  stockAvant?: number;
  stockApres?: number;
  photoUrl?: string;
}

export interface Intervention {
  id: number;
  numero: string;
  dateIntervention: string;
  technicienNom: string;
  emplacement?: string | null;
  machineMas?: string | null;
  masId?: number | null;
  motif: string;
  diagnostic?: string | null;
  travaux: string;
  observations?: string | null;
  createdAt: string;
  totalPieces?: number;
  totalQuantite?: number;
  lignes?: InterventionLine[];
}

export interface FitLigne {
  id: number;
  interventionId?: number | null;
  interventionNumero?: string | null;
  dateOperation: string;
  numeroSocle?: string | null;
  numeroEmplacement?: string | null;
  numeroSerieLecteur?: string | null;
  tauxRedistribution?: number | null;
  valeurUnitaireMises?: number | null;
  denoId?: number | null;
  denoLabel?: string | null;
  motifNatureOperations: string;
  signatureAdmin?: string | null;
  signatureTechnicien?: string | null;
  signataireAdminNom?: string | null;
  signataireTechnicienNom?: string | null;
  signatureDirecteur?: boolean;
  createdAt?: string;
}

export interface Fit {
  id: number;
  masId?: number | null;
  masNumero?: string | null;
  casinoNom?: string | null;
  numeroMachineCasino: string;
  dateMiseEnService?: string | null;
  marque?: string | null;
  typeMachine?: string | null;
  numeroSerieMachine?: string | null;
  numeroSerieLecteur?: string | null;
  /** Snapshot figé à la création FIT. */
  numeroSocle?: string | null;
  tauxRedistribution?: number | null;
  denoId?: number | null;
  denoLabel?: string | null;
  multiDeno?: boolean;
  dateCessation?: string | null;
  destinationMachineUsagee?: string | null;
  modeleNumero?: string | null;
  referenceLegale?: string | null;
  createdAt?: string;
  updatedAt?: string | null;
  totalLignes?: number;
  lignes?: FitLigne[];
}

export interface FitFromMasForm {
  masId: number;
}

export interface FitLigneForm {
  dateOperation: string;
  numeroSocle?: string | null;
  numeroEmplacement?: string | null;
  numeroSerieLecteur?: string | null;
  tauxRedistribution?: number | null;
  valeurUnitaireMises?: number | null;
  denoId?: number | null;
  motifNatureOperations: string;
  signatureAdmin: string;
  signatureTechnicien: string;
  signataireAdminNom?: string | null;
  signataireTechnicienNom?: string | null;
  /** Bon d'intervention optionnel. */
  interventionId?: number | null;
}

export interface FitSignataire {
  id: number;
  username: string;
  nom?: string | null;
  prenom?: string | null;
  displayName: string;
  role: string;
}

export interface FitSignataires {
  admins: FitSignataire[];
  techniciens: FitSignataire[];
}

export interface InterventionTechniqueForm {
  dateIntervention: string;
  masIds: number[];
  emplacement?: string | null;
  motif: string;
  diagnostic?: string | null;
  travaux: string;
  observations?: string | null;
  associerFit?: boolean | null;
  signatureAdmin?: string | null;
  signatureTechnicien?: string | null;
  signataireAdminNom?: string | null;
  signataireTechnicienNom?: string | null;
  commandeId?: number | null;
  bonInterventionId?: number | null;
  /** Tâche À faire ouverte à rattacher (clôture après enregistrement). */
  todoTacheId?: number | null;
}

export interface InterventionTechnique {
  id: number;
  visiteGroupeId: string;
  dateIntervention: string;
  technicienNom: string;
  emplacement?: string | null;
  masId: number;
  masNumero?: string | null;
  masMarque?: string | null;
  motif: string;
  diagnostic?: string | null;
  travaux: string;
  observations?: string | null;
  fitId?: number | null;
  fitLigneId?: number | null;
  commandeId?: number | null;
  bonInterventionId?: number | null;
  bonInterventionNumero?: string | null;
  todoTacheId?: number | null;
  createdAt?: string;
}

export interface AppUser {
  id: number;
  username: string;
  nom: string;
  prenom: string;
  email: string;
  role: string;
  preferredAtelierId?: number | null;
  preferredAtelierNom?: string | null;
  /** ADMIN / SUPER_ADMIN : recevoir les e-mails d'alerte planifiés (défaut true). */
  receiveAlertMails?: boolean;
  createdAt: string;
}

export interface AppUserForm {
  username: string;
  nom: string;
  prenom: string;
  email: string;
  password?: string;
  role: string;
  preferredAtelierId?: number | null;
  receiveAlertMails?: boolean;
}

export interface AppSetting {
  key: string;
  value: string;
  label: string;
  category: string;
  secret: boolean;
}

/** Obligation de visite quadritrimestrielle SFM × marque. */
export interface VisiteQuadriObligation {
  sfmId: number;
  sfmNom: string;
  marqueId: number;
  marqueLabel: string;
  lastVisitDate?: string | null;
  dueDate: string;
  daysRemaining: number;
  level: 'OK' | 'WARN' | 'OVERDUE' | string;
}

export interface VisiteQuadri {
  id: number;
  sfmId: number;
  sfmNom: string;
  marqueId: number;
  marqueLabel: string;
  dateVisite: string;
  notes?: string | null;
  createdBy?: string | null;
  createdAt?: string | null;
}

export interface VisiteQuadriForm {
  sfmId: number;
  marqueId: number;
  dateVisite: string;
  notes?: string | null;
}

export interface ArretMaintenance {
  id: number;
  masId: number;
  masNumero: string;
  masMarque?: string | null;
  adminUsername: string;
  adminDisplayName?: string | null;
  dateHeureArret: string;
  dateHeureReprise?: string | null;
  motifArret: string;
  registreTechniqueAJour: boolean;
  actif: boolean;
  createdAt?: string | null;
}

export interface ArretMaintenanceAlertItem {
  id: number;
  masId: number;
  masNumero: string;
  dateHeureArret: string;
}

export interface ArretMaintenanceAlert {
  count: number;
  items: ArretMaintenanceAlertItem[];
}

export interface ArretMaintenanceForm {
  masId: number | null;
  motifArret: string;
  dateHeureArret?: string | null;
  registreTechniqueAJour: boolean;
  signatureArret?: string | null;
  signataireArretNom?: string | null;
}

export interface ArretMaintenanceRepriseForm {
  dateHeureReprise?: string | null;
  signatureRedemarrage?: string | null;
  signataireRedemarrageNom?: string | null;
}

export interface TodoNettoyageLigne {
  masId: number;
  masNumero?: string | null;
  coche: boolean;
  cocheAt?: string | null;
  cocheByUsername?: string | null;
  cocheByDisplayName?: string | null;
}

export interface TodoNettoyageHistoriqueItem {
  todoId: number;
  todoTitre: string;
  todoStatut: string;
  masId: number;
  masNumero?: string | null;
  cocheAt?: string | null;
  cocheByDisplayName?: string | null;
  completedAt?: string | null;
  signataireClotureNom?: string | null;
}

export interface TodoNettoyageMasStatut {
  masId: number;
  masNumero: string;
  marqueLabel?: string | null;
  masStatut?: string | null;
  dernierNettoyageAt?: string | null;
  joursDepuis?: number | null;
  nettoyageCount: number;
  /** 100 = aujourd'hui ; 0 = jamais / critique */
  freshnessScore: number;
  niveau: 'RECENT' | 'OK' | 'ATTENTION' | 'URGENT' | 'CRITIQUE' | 'JAMAIS' | string;
}

export interface TodoNettoyageAnalyse {
  seuilJoursCritique: number;
  totalMas: number;
  jamaisNettoyees: number;
  nettoyees7j: number;
  nettoyees30j: number;
  nettoyees90j: number;
  pctJamais: number;
  pct7j: number;
  pct30j: number;
  pct90j: number;
  moyenneJoursDepuis?: number | null;
  bucketRecent: number;
  bucketOk: number;
  bucketAttention: number;
  bucketUrgent: number;
  bucketCritique: number;
  bucketJamais: number;
  items: TodoNettoyageMasStatut[];
}

export interface TodoItem {
  id: number;
  titre: string;
  description?: string | null;
  statut: 'OPEN' | 'IN_PROGRESS' | 'DONE' | 'CANCELLED' | string;
  severite: 'HIGH' | 'MEDIUM' | 'LOW' | string;
  createdByUsername?: string;
  createdByDisplayName?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
  completedAt?: string | null;
  completedByUsername?: string | null;
  completedByDisplayName?: string | null;
  signatureCloture?: string | null;
  signataireClotureNom?: string | null;
  commentaireCloture?: string | null;
  dateCreation?: string | null;
  responsableCreation?: string | null;
  dateCloture?: string | null;
  responsableCloture?: string | null;
  masId?: number | null;
  masNumero?: string | null;
  /** STANDARD | NETTOYAGE_MAS */
  typeTache?: string | null;
  nettoyageLignes?: TodoNettoyageLigne[] | null;
  nettoyageCocheCount?: number;
  nettoyageTotalCount?: number;
  interventionTechniqueId?: number | null;
  interventionTechniqueLabel?: string | null;
  interventionId?: number | null;
  interventionNumero?: string | null;
  type?: string;
  severity?: string;
  title?: string;
  link?: string;
  relatedId?: number | null;
  since?: string | null;
  recurrenceId?: number | null;
  dueAt?: string | null;
  occurrenceKey?: string | null;
  overdue?: boolean;
  photos?: TodoTachePhoto[] | null;
}

export interface TodoTachePhoto {
  id: number;
  photoUrl: string;
  contentType?: string | null;
  fileSize?: number | null;
  position: number;
}

export interface TodoList {
  count: number;
  overdueCount?: number;
  items: TodoItem[];
}

export interface TodoTacheForm {
  titre: string;
  description?: string | null;
  severite?: string | null;
  typeTache?: string | null;
  masId?: number | null;
  masIds?: number[] | null;
}

/** Modèle de tâche simple (création rapide). */
export interface TodoModele {
  id: number;
  titre: string;
  description?: string | null;
  severite: string;
  masId?: number | null;
  masNumero?: string | null;
  position: number;
  createdByUsername?: string;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface TodoModeleForm {
  titre: string;
  description?: string | null;
  severite?: string | null;
  masId?: number | null;
  position?: number | null;
}

export interface TodoRecurrence {
  id: number;
  titre: string;
  description?: string | null;
  severite: string;
  masId?: number | null;
  masNumero?: string | null;
  frequence: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'INTERVAL_DAYS' | string;
  intervalDays?: number | null;
  jourSemaine?: number | null;
  jourMois?: number | null;
  heureDue?: string | null;
  dateDebut: string;
  dateFin?: string | null;
  active: boolean;
  prochaineEcheance?: string | null;
  createdByUsername?: string;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface TodoRecurrenceForm {
  titre: string;
  description?: string | null;
  severite?: string | null;
  masId?: number | null;
  frequence: string;
  intervalDays?: number | null;
  jourSemaine?: number | null;
  jourMois?: number | null;
  heureDue?: string | null;
  dateDebut: string;
  dateFin?: string | null;
  active?: boolean;
}

export interface TodoWeekCalendarDay {
  date: string;
  dayOfWeek: number;
  label: string;
  recurringCount: number;
  overdueCount: number;
}

export interface TodoWeekCalendar {
  weekStart: string;
  weekEnd: string;
  days: TodoWeekCalendarDay[];
}

export interface ParcSection {
  id: number;
  nom: string;
  machineCount: number;
}

export interface ParcInformatiqueSummary {
  id: number;
  nom: string;
  casinoId: number;
  casinoNom: string;
  groupeId: number;
  groupeNom: string;
  label: string;
  coordonnees?: Coordonnees;
  responsables?: AtelierResponsable[];
  sections?: ParcSection[];
  utilise?: boolean;
  machineCount?: number;
}

export interface ParcInformatiqueRequest {
  nom: string;
  adresse?: AdressePostale;
  emails?: EmailCoord[];
  telephones?: TelephoneCoord[];
  reseauxSociaux?: ReseauSocial[];
  responsableIds?: number[];
  utilise?: boolean;
}

export type MachineStatut = 'EN_SERVICE' | 'STOCK' | 'HS' | 'REFORME';

export type MachineTypeCompte =
  | 'SESSION_WINDOWS'
  | 'ADMIN_LOCAL'
  | 'BIOS'
  | 'BITLOCKER'
  | 'WIFI'
  | 'AUTRE';

export interface MachineIdentifiant {
  id?: number;
  typeCompte: MachineTypeCompte | string;
  identifiant?: string;
  motDePasse?: string;
  motDePasseDefini?: boolean;
  commentaire?: string;
}

export interface MachineInformatique {
  id: number;
  parcId?: number;
  sectionId?: number | null;
  sectionNom?: string | null;
  nom: string;
  nomAppareil?: string;
  fabricant?: string;
  modele?: string;
  numeroSerie?: string;
  typeSysteme?: string;
  styletTactile?: string;
  osNom?: string;
  osVersion?: string;
  osEdition?: string;
  osBuild?: string;
  osArchitecture?: string;
  dateInstallationOs?: string;
  productId?: string;
  proprietaireEnregistre?: string;
  organisationEnregistree?: string;
  processeur?: string;
  ramInstallee?: string;
  ramUtilisable?: string;
  carteMereFabricant?: string;
  carteMereProduit?: string;
  biosVersion?: string;
  biosDate?: string;
  biosMode?: string;
  gpu?: string;
  disques?: string;
  domaineGroupe?: string;
  adressesMac?: string;
  adressesIp?: string;
  utilisateurPrincipal?: string;
  secureBoot?: string;
  bitlocker?: string;
  antivirus?: string;
  statut?: MachineStatut | string;
  notes?: string;
  identifiants?: MachineIdentifiant[];
}

export interface MachineInformatiqueRequest {
  nom: string;
  sectionId?: number | null;
  nomAppareil?: string;
  fabricant?: string;
  modele?: string;
  numeroSerie?: string;
  typeSysteme?: string;
  styletTactile?: string;
  osNom?: string;
  osVersion?: string;
  osEdition?: string;
  osBuild?: string;
  osArchitecture?: string;
  dateInstallationOs?: string;
  productId?: string;
  proprietaireEnregistre?: string;
  organisationEnregistree?: string;
  processeur?: string;
  ramInstallee?: string;
  ramUtilisable?: string;
  carteMereFabricant?: string;
  carteMereProduit?: string;
  biosVersion?: string;
  biosDate?: string;
  biosMode?: string;
  gpu?: string;
  disques?: string;
  domaineGroupe?: string;
  adressesMac?: string;
  adressesIp?: string;
  utilisateurPrincipal?: string;
  secureBoot?: string;
  bitlocker?: string;
  antivirus?: string;
  statut?: string;
  notes?: string;
  identifiants?: MachineIdentifiant[];
}

export interface ParcPublicShare {
  id: number;
  email: string;
  createdAt?: string;
  lastSentAt?: string;
}

export interface ParcPublicShareSendResponse {
  share: ParcPublicShare;
  publicPath: string;
  publicUrl?: string;
  mailSent: boolean;
  simulated: boolean;
  message: string;
}

export interface PublicParc {
  parc: ParcInformatiqueSummary;
  machines: MachineInformatique[];
}

