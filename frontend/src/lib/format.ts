/** Guinée-Bissau : franc CFA (BCEAO), code ISO XOF. */
export const APP_CURRENCY = 'XOF';

const DEFAULT_LOCALE_FR = 'fr-FR';
const DEFAULT_LOCALE_PT = 'pt-GW';

export function localeForLanguage(language?: string | null): string {
  return language === 'pt' ? DEFAULT_LOCALE_PT : DEFAULT_LOCALE_FR;
}

export function formatPrice(value: number, locale = DEFAULT_LOCALE_FR): string {
  return new Intl.NumberFormat(locale, {
    style: 'currency',
    currency: APP_CURRENCY,
    maximumFractionDigits: 0,
  }).format(value);
}

export function formatPercent(value: number, locale = DEFAULT_LOCALE_FR): string {
  return new Intl.NumberFormat(locale, {
    style: 'percent',
    maximumFractionDigits: 1,
  }).format(value / 100);
}

export function formatDate(value: string, locale = DEFAULT_LOCALE_FR): string {
  return new Intl.DateTimeFormat(locale, { dateStyle: 'medium' }).format(new Date(value));
}
