// ============================================================
// Fichier : frontend/capacitor.config.ts
// Étape : P4 – Scaffold Capacitor (sans plateformes natives commitées)
// Rôle : Config minimale appId / webDir ; compatible PWA Vite existante
// ============================================================

import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.foodprice.app',
  appName: 'Food Price Tracker',
  webDir: 'dist',
  server: {
    // Même origine / reverse-proxy en prod ; overrider en debug natif si besoin
    androidScheme: 'https',
  },
};

export default config;
