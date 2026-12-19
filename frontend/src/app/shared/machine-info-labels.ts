import { MachineStatut, MachineTypeCompte } from '../models/models';

export const MACHINE_STATUT_OPTIONS: { value: MachineStatut; label: string }[] = [
  { value: 'EN_SERVICE', label: 'En service' },
  { value: 'STOCK', label: 'Stock' },
  { value: 'HS', label: 'Hors service' },
  { value: 'REFORME', label: 'Réformée' }
];

export const MACHINE_TYPE_COMPTE_OPTIONS: { value: MachineTypeCompte; label: string }[] = [
  { value: 'SESSION_WINDOWS', label: 'Session Windows' },
  { value: 'ADMIN_LOCAL', label: 'Administrateur local' },
  { value: 'BIOS', label: 'BIOS / UEFI' },
  { value: 'BITLOCKER', label: 'BitLocker' },
  { value: 'WIFI', label: 'Wi-Fi' },
  { value: 'AUTRE', label: 'Autre' }
];

/** Principaux fabricants mondiaux de PC, portables, stations et serveurs. */
export const MACHINE_FABRICANT_OPTIONS: string[] = [
  'Acer',
  'Alienware',
  'Apple',
  'ASUS',
  'Beelink',
  'Chuwi',
  'Cisco',
  'Clevo',
  'Compaq',
  'Dell',
  'Dynabook',
  'Framework',
  'Fujitsu',
  'Gateway',
  'Gigabyte',
  'Google',
  'Honor',
  'HP',
  'HPE',
  'Huawei',
  'IBM',
  'Intel',
  'Lenovo',
  'LG',
  'Medion',
  'Microsoft',
  'Minisforum',
  'MSI',
  'NEC',
  'Packard Bell',
  'Panasonic',
  'Razer',
  'Samsung',
  'Shuttle',
  'Sony',
  'Supermicro',
  'Toshiba',
  'Xiaomi',
  'Zotac'
];

/** Valeurs usuelles du champ Windows « Type de système ». */
export const MACHINE_TYPE_SYSTEME_OPTIONS: string[] = [
  'PC à processeur x64',
  'PC à processeur x86',
  'PC basé sur un processeur ARM64',
  'x64-based PC',
  'x86-based PC',
  'ARM64-based PC'
];

/** Noms / éditions Windows encore rencontrés en parc (FR + EN). */
export const MACHINE_OS_NOM_OPTIONS: string[] = [
  'Windows 11 Professionnel',
  'Windows 11 Famille',
  'Windows 11 Entreprise',
  'Windows 11 Éducation',
  'Windows 11 Professionnel pour les Stations de travail',
  'Windows 11 Professionnel Éducation',
  'Windows 11 IoT Entreprise',
  'Windows 11 Entreprise LTSC',
  'Windows 11 IoT Entreprise LTSC',
  'Windows 11 Pro',
  'Windows 11 Home',
  'Windows 11 Enterprise',
  'Windows 11 Education',
  'Windows 10 Professionnel',
  'Windows 10 Famille',
  'Windows 10 Entreprise',
  'Windows 10 Entreprise LTSC',
  'Windows 10 IoT Entreprise LTSC',
  'Windows Server 2025 Standard',
  'Windows Server 2025 Datacenter',
  'Windows Server 2022 Standard',
  'Windows Server 2022 Datacenter',
  'Windows Server 2019 Standard',
  'Windows Server 2019 Datacenter',
  'Windows Server 2016 Standard',
  'Windows Server 2016 Datacenter'
];

/** Versions Windows à jour au 19 décembre 2026, plus les versions encore présentes en parc. */
export const MACHINE_OS_VERSION_OPTIONS: string[] = [
  '26H2',
  '26H1',
  '25H2',
  '24H2',
  '23H2',
  '22H2',
  '21H2',
  '10.0.26300',
  '10.0.28000',
  '10.0.26200',
  '10.0.26100',
  '10.0.22631',
  '10.0.19045',
  '10.0.19044',
  '2025',
  '2022',
  '2019',
  '2016'
];

export const MACHINE_OS_EDITION_OPTIONS: string[] = [
  'Professionnel',
  'Famille',
  'Entreprise',
  'Éducation',
  'Professionnel pour les Stations de travail',
  'Professionnel Éducation',
  'IoT Entreprise',
  'Entreprise LTSC',
  'IoT Entreprise LTSC',
  'Pro',
  'Home',
  'Enterprise',
  'Education',
  'Standard',
  'Datacenter',
  'Essentials'
];

/** Builds Microsoft en vigueur au 19 décembre 2026 (révision complète puis build de base). */
export const MACHINE_OS_BUILD_OPTIONS: string[] = [
  '26300.10253',
  '26200.10253',
  '26100.10253',
  '28000.3784',
  '19045.7943',
  '19044.7943',
  '26100.34034',
  '20348.6019',
  '17763.9625',
  '14393.9784',
  '26300',
  '26200',
  '26100',
  '28000',
  '22631',
  '19045',
  '19044',
  '20348',
  '17763',
  '14393'
];

export const MACHINE_OS_ARCHITECTURE_OPTIONS: string[] = [
  '64 bits',
  '32 bits',
  'x64',
  'x86',
  'ARM64',
  '64 bits, x64',
  '64 bits, ARM64'
];

export function uniqueMachineSuggestions(
  ...lists: readonly (readonly (string | null | undefined)[])[]
): string[] {
  const seen = new Set<string>();
  const out: string[] = [];
  for (const list of lists) {
    for (const raw of list) {
      const value = (raw || '').trim();
      if (!value) {
        continue;
      }
      const key = value.toLowerCase();
      if (seen.has(key)) {
        continue;
      }
      seen.add(key);
      out.push(value);
    }
  }
  return out;
}

export function filterMachineSuggestions(query: string, options: readonly string[]): string[] {
  const q = query.trim().toLowerCase();
  if (!q || options.some((opt) => opt.toLowerCase() === q)) {
    return [...options];
  }
  return options.filter((opt) => opt.toLowerCase().includes(q));
}

export function machineStatutLabel(statut?: string | null): string {
  return MACHINE_STATUT_OPTIONS.find((o) => o.value === statut)?.label || statut || '—';
}

export function machineTypeCompteLabel(type?: string | null): string {
  return MACHINE_TYPE_COMPTE_OPTIONS.find((o) => o.value === type)?.label || type || '—';
}
