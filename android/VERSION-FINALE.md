# Calepin SSIAP : passage à la version stable

La branche candidate reste distincte du site public et de la dernière version validée sur téléphone. Une préversion signée en mode debug n’est pas un canal de mise à jour pérenne.

## À vérifier avant publication

1. Sur un émulateur jetable, créer une archive JSON sans code depuis Backup Pro, puis la restaurer dans une installation vide. Vérifier le texte, la photo, sa légende, les résultats QCM et le réglage des sons désactivés.
2. Sur un téléphone de test, vérifier en mode hors ligne : note rapide, retour à la dernière note, photo et annulation, scanner/OCR et révisions SSIAP 1 et 2.
3. Configurer une clé de signature conservée par le propriétaire du projet et une copie sécurisée de cette clé. Ne jamais la déposer dans le code ni dans les journaux. Tester deux APK stables successifs sur un environnement jetable : l’installation du second doit préserver les données.
4. Pour passer d’un ancien APK signé avec une autre clé, vérifier la sauvegarde JSON **et sa restauration sur l’installation de test** avant toute désinstallation. Ne pas supposer qu’une nouvelle clé permettra une mise à jour sur place. Les archives CSP nécessitent une ancienne version compatible et leur code d’origine.
5. Mettre le site à jour uniquement après validation. Vérifier que le lien principal, le lien de secours et le numéro affiché pointent tous vers l’APK stable effectivement publié.

Conserver séparément les sauvegardes d’origine pendant la migration.

## Après la RC5

La RC5 utilise Android versionCode 84. Intégrer les améliorations des backups JSON sans code à la branche de signature et choisir un code supérieur pour le premier APK stable. La RC5 permet de restaurer les fichiers JSON de notes ; les anciennes archives chiffrées CSP restent réservées aux versions compatibles précédentes. Vérifier le transfert depuis ces versions avant toute mise à jour.
