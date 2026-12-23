# Quart de nuit Android V49.4 (préversion)
Application Android autonome du jeu V49, distincte du Calepin SSIAP et du Planning professionnel.
- Les cartes, événements illustrés, vidéo et sons sont embarqués. Aucune permission Internet.
- Python prépare une copie limitée aux ressources nécessaires au jeu (pas de site ni d'autre application).
- Rust compilé en WebAssembly agrège en une seule passe les heures et vacations de tous les agents pour les calculs de planning concernés. Repli sur le moteur original si indisponible. Les règles, l'interface et les sauvegardes restent celles du moteur JavaScript V49. Ce n'est pas une réécriture complète en Python/Rust ni une promesse de gain mesuré sur téléphone.
- Sauvegardes automatiques locales et export/import JSON via le sélecteur Android. Export CSV et impression Android. Les fichiers restent privés, la sauvegarde JSON est sans code.
- APK de test (signature de CI non permanente). V49.3 s’installe à côté des anciennes préversions ; exporter les mois depuis les anciennes versions avant de les importer dans V49.3. Aucun fond sonore continu, les 20 bruitages et la radio restent disponibles. Aucun besoin de supprimer Calepin SSIAP.
Compilation : JDK 17, SDK 35, Gradle 8.10.2, rustc avec cible wasm32-unknown-unknown, Python 3.
```sh
rustup target add wasm32-unknown-unknown
rustc --edition 2021 --target wasm32-unknown-unknown --crate-type cdylib -C opt-level=3 -C panic=abort quart-android/tools/totals.rs -o /tmp/quart-totals.wasm
python3 quart-android/tools/pack.py /tmp/quart-totals.wasm
node quart-android/tools/parity.cjs
gradle -p quart-android assembleDebug assembleDebugAndroidTest
```

## Carrière complète
Le nouveau bouton regroupe les mois enregistrés, les copies manuelles, le mois actif et la préparation annuelle sauvegardée. Exportez un fichier JSON sans mot de passe et choisissez son emplacement via Android. Les fichiers d'un seul mois des anciennes versions restent compatibles via **Charger** ; la carrière complète est un nouveau format. L'import complet remplace seulement les données de carrière après confirmation. Les modes cartes et les réglages audio ne sont pas inclus. Le bouton Retour Android ferme les fenêtres du jeu avant de proposer de quitter.

## Mode automatique (simulation)
Depuis le PC site, le bouton Mode automatique traite les décisions courantes internes gratuites et avance l'horloge. Il s'arrête notamment aux incidents complexes, observations visuelles, consignes, dépenses, pointages irréguliers et fin du quart. Reprenez la main à tout moment. Le mode ne reste pas actif en arrière-plan et ne se réactive pas au redémarrage. Les règles et contraintes du moteur sont conservées. La sauvegarde de carrière V49.3 reste compatible. V49.4 est une préversion distincte ; gardez l'ancienne installation et transférez via Carrière complète.
