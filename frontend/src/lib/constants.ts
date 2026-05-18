import type { CityDto } from '@/types/market';

/** Vide en dev/prod Docker = requêtes relatives /api (proxy Vite ou nginx). */
export const API_BASE_URL = import.meta.env.VITE_API_URL ?? '';

export const STALE_TIME_PRICES = 5 * 60 * 1000;
export const STALE_TIME_CATALOG = 60 * 60 * 1000;

export const ROLE_HIERARCHY = [
  'VISITOR',
  'USER',
  'COLLECTOR',
  'VALIDATOR',
  'ANALYST',
  'ADMIN',
] as const;

/** Libellés de secours (id=0 : ne pas envoyer à l'API tant que /cities n'a pas répondu). */
export const FALLBACK_CITIES: CityDto[] = [
  { id: 0, name: 'Bissau', region: 'Bissau', countryCode: 'GNB' },
  { id: 0, name: 'Bafatá', region: 'Bafatá', countryCode: 'GNB' },
  { id: 0, name: 'Gabú', region: 'Gabú', countryCode: 'GNB' },
  { id: 0, name: 'Cacheu', region: 'Cacheu', countryCode: 'GNB' },
  { id: 0, name: 'Bolama', region: 'Bolama', countryCode: 'GNB' },
  { id: 0, name: 'Buba', region: 'Quinara', countryCode: 'GNB' },
  { id: 0, name: 'Farim', region: 'Oio', countryCode: 'GNB' },
  { id: 0, name: 'Catió', region: 'Tombali', countryCode: 'GNB' },
  { id: 0, name: 'Mansôa', region: 'Oio', countryCode: 'GNB' },
  { id: 0, name: 'Bubaque', region: 'Bolama', countryCode: 'GNB' },
  { id: 0, name: 'São Domingos', region: 'Cacheu', countryCode: 'GNB' },
  { id: 0, name: 'Bissorã', region: 'Oio', countryCode: 'GNB' },
  { id: 0, name: 'Quebo', region: 'Quinara', countryCode: 'GNB' },
];
