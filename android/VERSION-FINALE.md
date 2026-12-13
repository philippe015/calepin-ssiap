# Calepin SSIAP : passage à la version stable

La branche candidate reste distincte du site public et de la dernière version validée sur téléphone. Une préversion signée en mode debug n’est pas un canal de mise à jour pérenne.

## À vérifier avant publication

1. Sur un émulateur jetable, créer et vérifier une archive CSP depuis Backup Pro, puis la restaurer dans une installation vide. Vérifier le texte, la photo, sa légende, les résultats QCM et le réglage des sons désactivés.
2. Sur un téléphone de test, vérifier en mode hors ligne : note rapide, retour à la dernière note, photo et annulation, scanner/OCR et révisions SSIAP 1 et 2.
3. Configurer une clé de signature conservée par le propriétaire du projet et une copie sécurisée de cette clé. Ne jamais la déposer dans le code ni dans les journaux. Tester deux APK stables successifs sur un environnement jetable : l’installation du second doit préserver les données.
4. Pour passer d’un ancien APK signé avec une autre clé, vérifier la sauvegarde CSP **et sa restauration sur l’installation de test** avant toute désinstallation. Ne pas supposer qu’une nouvelle clé permettra une mise à jour sur place. Les archives antérieures restent lisibles par la candidate, mais ne contiennent pas le réglage Sons des réponses ; il faudra le régler de nouveau.
5. Mettre le site à jour uniquement après validation. Vérifier que le lien principal, le lien de secours et le numéro affiché pointent tous vers l’APK stable effectivement publié.

Les archives CSP créées par la candidate ne sont pas lisibles dans les versions antérieures : conserver séparément l’archive d’origine.

## Après la RC4

La RC4 utilise Android versionCode 83. Avant de publier le premier APK stable, intégrer les améliorations de la RC4 à la branche de signature et choisir un versionCode supérieur. La RC4 de test ne change pas la procédure de migration entre deux APK signés avec des clés différentes.
