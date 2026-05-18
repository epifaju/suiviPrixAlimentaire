// Étape 1 – Initialisation projet
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import fr from './fr.json';
import pt from './pt.json';

const NAMESPACES = [
  'common',
  'nav',
  'home',
  'prices',
  'markets',
  'basket',
  'auth',
  'errors',
  'validation',
  'charts',
] as const;

type LocaleRoot = Record<(typeof NAMESPACES)[number], Record<string, unknown>>;

function buildLocaleResources(bundle: LocaleRoot) {
  const perNamespace = Object.fromEntries(
    NAMESPACES.map((ns) => [ns, bundle[ns]]),
  );
  return { translation: bundle, ...perNamespace };
}

void i18n.use(initReactI18next).init({
  resources: {
    fr: buildLocaleResources(fr as LocaleRoot),
    pt: buildLocaleResources(pt as LocaleRoot),
  },
  lng: 'fr',
  fallbackLng: 'fr',
  defaultNS: 'translation',
  ns: ['translation', ...NAMESPACES],
  interpolation: {
    escapeValue: false,
  },
});

export default i18n;
