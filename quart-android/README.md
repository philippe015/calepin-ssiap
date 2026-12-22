# Quart de nuit Android V49.2 (préversion)
Application Android autonome du jeu V49, distincte du Calepin SSIAP et du Planning professionnel.
- Les cartes, événements illustrés, vidéo et sons sont embarqués. Aucune permission Internet.
- Python prépare une copie limitée aux ressources nécessaires au jeu (pas de site ni d'autre application).
- Rust compilé en WebAssembly agrège en une seule passe les heures et vacations de tous les agents pour les calculs de planning concernés. Repli sur le moteur original si indisponible. Les règles, l'interface et les sauvegardes restent celles du moteur JavaScript V49. Ce n'est pas une réécriture complète en Python/Rust ni une promesse de gain mesuré sur téléphone.
- Sauvegardes automatiques locales et export/import JSON via le sélecteur Android. Export CSV et impression Android. Les fichiers restent privés, la sauvegarde JSON est sans code.
- APK de test (signature de CI non permanente). V49.2 s’installe à côté de V49.1 ; exporter les mois depuis V49.1 avant de les importer dans V49.2. Aucun fond sonore continu, les 20 bruitages et la radio restent disponibles. Aucun besoin de supprimer Calepin SSIAP.
Compilation : JDK 17, SDK 35, Gradle 8.10.2, rustc avec cible wasm32-unknown-unknown, Python 3.
```sh
rustup target add wasm32-unknown-unknown
rustc --edition 2021 --target wasm32-unknown-unknown --crate-type cdylib -C opt-level=3 -C panic=abort quart-android/tools/totals.rs -o /tmp/quart-totals.wasm
python3 quart-android/tools/pack.py /tmp/quart-totals.wasm
node quart-android/tools/parity.cjs
gradle -p quart-android assembleDebug assembleDebugAndroidTest
```
