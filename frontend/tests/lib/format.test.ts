import { describe, expect, it } from 'vitest';
import { APP_CURRENCY, formatDate, formatPercent, formatPrice, localeForLanguage } from '@/lib/format';

describe('format', () => {
  it('utilise le franc CFA (XOF)', () => {
    expect(APP_CURRENCY).toBe('XOF');
    const formatted = formatPrice(1234.5, 'fr-FR');
    expect(formatted).toMatch(/1[\s\u202f]?235|1[\s\u202f]?234/);
    expect(formatted).toMatch(/FCFA|CFA|XOF/i);
  });

  it('localeForLanguage', () => {
    expect(localeForLanguage('fr')).toBe('fr-FR');
    expect(localeForLanguage('pt')).toBe('pt-GW');
  });

  it('formatPercent', () => {
    expect(formatPercent(12.5, 'fr-FR')).toMatch(/12/);
  });

  it('formatDate', () => {
    expect(formatDate('2026-05-16', 'fr-FR')).toBeTruthy();
  });
});
