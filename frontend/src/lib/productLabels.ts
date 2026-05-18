import type { TFunction } from 'i18next';
import type { CategoryOption } from '@/types/product';

/** Correspondance catégorie FR (référentiel API) → clé i18n de secours */
const CATEGORY_I18N_KEYS: Record<string, string> = {
  Céréales: 'common.category_cereals',
  Huiles: 'common.category_oils',
  Légumes: 'common.category_vegetables',
  Épicerie: 'common.category_grocery',
  Légumineuses: 'common.category_legumes',
  Viandes: 'common.category_meat',
  Poissons: 'common.category_fish',
  'Produits laitiers': 'common.category_dairy',
  Boulangerie: 'common.category_bakery',
  Hygiène: 'common.category_hygiene',
};

/** Libellés PT en base (V13) – secours si l’API renvoie encore des chaînes FR seules */
const CATEGORY_PT_LABELS: Record<string, string> = {
  Céréales: 'Cereais',
  Huiles: 'Óleos',
  Légumes: 'Legumes',
  Épicerie: 'Mercearia',
  Légumineuses: 'Leguminosas',
  Viandes: 'Carnes',
  Poissons: 'Peixes',
  'Produits laitiers': 'Produtos lácteos',
  Boulangerie: 'Padaria',
  Hygiène: 'Higiene',
};

/** Noms FR → PT (secours si name_pt absent de l’API) */
const NAME_PT_LABELS: Record<string, string> = {
  Riz: 'Arroz',
  'Huile de cuisine': 'Óleo de cozinha',
  Tomate: 'Tomate',
  Oignon: 'Cebola',
  Farine: 'Farinha',
  Sucre: 'Açúcar',
  Sel: 'Sal',
  Haricots: 'Feijão',
  Poulet: 'Frango',
  Poisson: 'Peixe',
  'Pomme de terre': 'Batata',
  Piment: 'Pimenta',
  Lait: 'Leite',
  Pain: 'Pão',
  Savon: 'Sabão',
};

const UNIT_PT_LABELS: Record<string, string> = {
  unité: 'unidade',
};

/** Descriptions FR → PT (secours si description_pt absent de l’API) */
const DESCRIPTION_PT_LABELS: Record<string, string> = {
  'Riz blanc long grain': 'Arroz branco de grão longo',
  'Huile végétale': 'Óleo vegetal',
  'Tomate fraîche': 'Tomate fresca',
  'Oignon jaune': 'Cebola amarela',
  'Farine de blé': 'Farinha de trigo',
  'Sucre blanc cristallisé': 'Açúcar branco cristalizado',
  'Sel iodé': 'Sal iodado',
  'Haricots rouges secs': 'Feijão vermelho seco',
  'Poulet entier frais': 'Frango inteiro fresco',
  'Poisson frais du jour': 'Peixe fresco do dia',
  'Pomme de terre locale': 'Batata local',
  'Piment rouge': 'Pimenta vermelha',
  'Lait UHT': 'Leite UHT',
  'Pain de mie': 'Pão de forma',
  'Savon de ménage': 'Sabão doméstico',
};

export function normalizeCategoryOptions(raw: unknown): CategoryOption[] {
  if (!Array.isArray(raw)) {
    return [];
  }
  return raw.map((item) => {
    if (typeof item === 'string') {
      const value = item.trim();
      return {
        value,
        labelFr: value,
        labelPt: CATEGORY_PT_LABELS[value] ?? value,
      };
    }
    if (item && typeof item === 'object') {
      const row = item as Partial<CategoryOption>;
      const value = (row.value ?? row.labelFr ?? '').trim();
      const labelFr = (row.labelFr ?? value).trim();
      const labelPt = (row.labelPt ?? CATEGORY_PT_LABELS[value] ?? labelFr).trim();
      return { value, labelFr, labelPt };
    }
    return { value: '', labelFr: '', labelPt: '' };
  }).filter((c) => c.value.length > 0);
}

export function localizedDescription(
  description: string | null | undefined,
  descriptionPt: string | null | undefined,
  language: string,
): string {
  if (!description?.trim()) {
    return '';
  }
  if (language === 'pt') {
    if (descriptionPt?.trim()) {
      return descriptionPt;
    }
    if (DESCRIPTION_PT_LABELS[description]) {
      return DESCRIPTION_PT_LABELS[description];
    }
  }
  return description;
}

export function localizedProductName(
  name: string,
  namePt: string | null | undefined,
  language: string,
): string {
  if (language === 'pt') {
    if (namePt?.trim()) {
      return namePt;
    }
    if (NAME_PT_LABELS[name]) {
      return NAME_PT_LABELS[name];
    }
  }
  return name;
}

export function localizedUnit(unit: string, language: string): string {
  if (language === 'pt' && UNIT_PT_LABELS[unit]) {
    return UNIT_PT_LABELS[unit];
  }
  return unit;
}

export function localizedCategory(
  category: string,
  categoryPt: string | null | undefined,
  language: string,
  t?: TFunction,
): string {
  if (!category?.trim()) {
    return '';
  }
  if (language === 'pt') {
    if (categoryPt?.trim()) {
      return categoryPt;
    }
    if (CATEGORY_PT_LABELS[category]) {
      return CATEGORY_PT_LABELS[category];
    }
    const key = CATEGORY_I18N_KEYS[category];
    if (key && t) {
      return t(key);
    }
  }
  return category;
}

export function categoryOptionLabel(
  option: CategoryOption | string,
  language: string,
  t?: TFunction,
): string {
  if (typeof option === 'string') {
    return localizedCategory(option, null, language, t);
  }
  const value = option.value || option.labelFr;
  return localizedCategory(value, option.labelPt, language, t);
}
