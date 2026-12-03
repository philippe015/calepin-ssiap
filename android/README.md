# Calepin SSIAP Android v0.2.1

Préversion APK Android 8+ (API 26), en français. L'interface v9.1 est embarquée dans un WebView et le CSS est compilé lors de la construction. La permission Internet est déclarée pour le moteur WebView et son origine HTTPS virtuelle. Toutes les requêtes sont interceptées : seules les trois ressources locales de l’APK sont autorisées, et la politique CSP interdit les connexions sortantes. Le test de démarrage coupe le Wi-Fi et les données mobiles. La dictée Android est facultative et peut recourir à un service distant du système malgré la préférence hors ligne.

## Correctif 0.2.1

Chargement des ressources HTML/CSS/JS embarquées avec AndroidX WebViewAssetLoader, conservation de l'origine de stockage, diagnostic natif si le moteur ne démarre pas, test de lancement sur émulateur Android 35 avant publication. Aucun effacement automatique des données. Si l'installation est refusée pour cause de signature, sauvegarder d'abord les notes JSON de l'ancienne version. Ne pas désinstaller si la récupération est impossible.

## Installation
Consulter les [préversions GitHub](https://github.com/philippe015/calepin-ssiap/releases) ou les artefacts du workflow Android APK. Télécharger le fichier APK (décompresser le ZIP si téléchargé depuis Actions). Autoriser l'installation d'applications provenant de cette source si Android le demande. APK signé debug uniquement : exporter une sauvegarde JSON avant toute désinstallation. Les futures compilations sur GitHub peuvent utiliser une signature différente.

## Nouveautés v0.2.1

- Note rapide, horodatage local inséré dans le texte, compteur de mots.
- Favoris, archives réversibles, mots-clés, suivi (à suivre/en cours/terminé), compteurs du carnet.
- Tâches interactives à partir des lignes `- [ ] libellé` (modifiables dans le texte).
- Duplication d'une note, interface tactile et papier ligné. Les anciennes sauvegardes restent compatibles.

## Fonctions
Notes, catégories et modèles SSIAP, recherche, photos sélectionnées via le sélecteur Android, sauvegarde automatique locale, export/import JSON via le sélecteur système, impression PDF Android et dictée via le service vocal système si disponible. Le navigateur et l'APK ont des espaces de stockage séparés : exporter le JSON depuis le navigateur, puis l'importer dans l'APK.

## Compilation locale
JDK 17, Gradle 8.9, Node 22, SDK Android 35 et build-tools 35.0.0.

Depuis la racine du dépôt :
```sh
node android/prepare-assets.cjs
npx --yes tailwindcss@3.4.17 -c android/tailwind.config.cjs -i android/tailwind.css -o android/app/src/main/assets/calepin.css --minify
gradle -p android :app:assembleDebug
```

APK : android/app/build/outputs/apk/debug/app-debug.apk.

## Limites
Pas de chiffrement applicatif des notes, pas de synchronisation, pas de compte, pas de capture directe de photo, pas de signature de distribution pérenne. Le stockage privé WebView peut être effacé lors d'une désinstallation ; quota limité. La compatibilité et le comportement de l'impression, des imports et de la dictée doivent être vérifiés sur un téléphone. Ne remplace pas une main courante officielle.
