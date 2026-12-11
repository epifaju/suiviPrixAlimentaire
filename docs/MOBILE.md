# Mobile — PWA + Capacitor (scaffold P4)

## Décision

| Option | Choix |
|--------|--------|
| Canal production actuel | **PWA** (`vite-plugin-pwa`, offline + background sync collecteur) |
| Capacitor | **Scaffold minimal** — `@capacitor/core` + `@capacitor/cli` 7.x (Node 20+) |
| Dossiers `ios/` / `android/` | **Non commités** (déjà dans `.gitignore`) — trop lourds / machine-dépendants |
| Publication stores | **Hors scope** — voir [OUT_OF_SCOPE.md](./OUT_OF_SCOPE.md) |

La PWA reste intacte : Capacitor consomme le même artefact Vite (`frontend/dist`) sans modifier le service worker web.

## Fichiers livrés

| Fichier | Rôle |
|---------|------|
| `frontend/capacitor.config.ts` | `appId: com.foodprice.app`, `webDir: dist` |
| `frontend/package.json` | deps Capacitor + script `build:mobile` |

## Scripts

```bash
cd frontend
npm run build          # SPA + PWA (inchangé)
npm run build:mobile   # build Vite puis `npx cap sync`
```

`cap sync` ne fait rien d’utile tant qu’aucune plateforme n’a été ajoutée localement (comportement attendu).

## TODO — plateformes natives (local uniquement)

À exécuter **sur la machine de build** (non versionné) :

```bash
cd frontend
npm run build
npx cap add android    # génère frontend/android/ (gitignored)
# npx cap add ios      # macOS + Xcode uniquement
npm run build:mobile   # rebuild + sync vers les plateformes
npx cap open android   # Android Studio
```

Prérequis natifs (hors repo) :

- Android : JDK 17+, Android Studio, SDK
- iOS : macOS, Xcode, CocoaPods

## Coexistence PWA / WebView

- Install « Ajouter à l’écran d’accueil » = PWA (navigateur) — inchangé
- Shell Capacitor = WebView charge `dist/` — même UI
- Plugins natifs (`@capacitor/push-notifications`, geolocation, etc.) : **pas installés** en P4 ; à ajouter quand un besoin natif réel apparaît
- Ne pas casser Workbox / `vite-plugin-pwa` pour le canal web

## Version Capacitor

Pin **7.x** volontaire : Capacitor 9 exige Node ≥ 24 ; le projet cible Node **20+** (README).

## Hors scope lié

- SMS / USSD → [OUT_OF_SCOPE.md](./OUT_OF_SCOPE.md)
- Stores App Store / Play Store → hors P4
