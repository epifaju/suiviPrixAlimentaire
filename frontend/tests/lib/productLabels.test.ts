import { describe, expect, it } from 'vitest';
import {
  categoryOptionLabel,
  localizedCategory,
  localizedDescription,
  localizedProductName,
  localizedUnit,
  normalizeCategoryOptions,
} from '@/lib/productLabels';

describe('productLabels', () => {
  it('affiche le nom portugais si disponible', () => {
    expect(localizedProductName('Riz', 'Arroz', 'pt')).toBe('Arroz');
    expect(localizedProductName('Riz', 'Arroz', 'fr')).toBe('Riz');
  });

  it('utilise le secours FR→PT si namePt est absent', () => {
    expect(localizedProductName('Farine', null, 'pt')).toBe('Farinha');
    expect(localizedUnit('unité', 'pt')).toBe('unidade');
  });

  it('affiche la description portugaise si disponible', () => {
    expect(localizedDescription('Farine de blé', 'Farinha de trigo', 'pt')).toBe('Farinha de trigo');
    expect(localizedDescription('Farine de blé', null, 'pt')).toBe('Farinha de trigo');
    expect(localizedDescription('Farine de blé', 'Farinha de trigo', 'fr')).toBe('Farine de blé');
  });

  it('affiche la catégorie portugaise si disponible', () => {
    expect(localizedCategory('Céréales', 'Cereais', 'pt')).toBe('Cereais');
    expect(localizedCategory('Céréales', 'Cereais', 'fr')).toBe('Céréales');
  });

  it('choisit le libellé de filtre selon la langue', () => {
    const option = { value: 'Céréales', labelFr: 'Céréales', labelPt: 'Cereais' };
    expect(categoryOptionLabel(option, 'pt')).toBe('Cereais');
    expect(categoryOptionLabel(option, 'fr')).toBe('Céréales');
  });

  it('normalise les catégories renvoyées en tableau de chaînes (ancienne API)', () => {
    const options = normalizeCategoryOptions(['Céréales', 'Légumes']);
    expect(options[0]).toEqual({
      value: 'Céréales',
      labelFr: 'Céréales',
      labelPt: 'Cereais',
    });
    expect(categoryOptionLabel('Légumes', 'pt')).toBe('Legumes');
  });
});
