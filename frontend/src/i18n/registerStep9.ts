import i18n from './index';
import step9Fr from './step9/fr.json';
import step9Pt from './step9/pt.json';

/** Clés utilisées via t('step9.*') sur le namespace translation par défaut. */
void i18n.addResourceBundle('fr', 'translation', { step9: step9Fr }, true, true);
void i18n.addResourceBundle('pt', 'translation', { step9: step9Pt }, true, true);

/** Namespace dédié pour useTranslation('step9') ou t('step9:key'). */
void i18n.addResourceBundle('fr', 'step9', step9Fr, true, true);
void i18n.addResourceBundle('pt', 'step9', step9Pt, true, true);
