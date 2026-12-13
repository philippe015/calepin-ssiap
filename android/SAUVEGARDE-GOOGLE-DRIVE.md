# Sauvegarder Calepin SSIAP sur Google Drive depuis Android

1. Dans Calepin, ouvrir **Menu → Backup Pro → Exporter vers Google Drive**.
2. Appuyer sur **Choisir dans Fichiers**. Saisir et confirmer une phrase secrète d’au moins 12 caractères, ou appuyer sur **Générer un code de secours**. Dans ce second cas, noter le code et cocher la confirmation. Choisir ensuite **Drive** et le bon compte dans le menu du sélecteur Android.
3. Si Drive n’apparaît pas dans ce sélecteur, réessayer avec **Partager vers Drive**. Choisir Drive dans la feuille de partage Android. Autre solution : enregistrer le CSP dans Téléchargements, ouvrir Drive et choisir **Nouveau → Importer**.
4. Dans Drive, attendre que l’envoi soit terminé et vérifier la présence de l’archive datée. Le téléphone doit avoir accès à Internet pour l’envoi. Conserver la phrase secrète séparément : sans elle la sauvegarde ne peut pas être ouverte.
5. Pour vérifier ou restaurer : **Backup Pro → Vérifier une sauvegarde CSP** ou **Restaurer une sauvegarde**. Ouvrir le CSP dans Drive via le sélecteur. Si Drive n’est pas proposé à cet endroit, télécharger d’abord le fichier dans Téléchargements.

L’archive comprend le carnet, ses pièces jointes ainsi que la progression et les réglages pris en charge par Backup Pro. Calepin chiffre l’archive avant de la remettre à Android, ne se connecte pas au compte Google, ne synchronise pas les notes en arrière-plan et ne peut pas confirmer que Drive a terminé l’envoi. Aucun fichier n’est envoyé sans choisir l’application ou l’emplacement de destination. La sauvegarde locale reste disponible.

Ne désinstallez pas une version qui contient vos données sans une sauvegarde vérifiée ; un test de restauration sur un autre appareil est préférable avant une réinstallation.

Le code généré (quatre groupes de quatre caractères) remplace le mot de passe pour cette archive. À la restauration, le saisir tel qu’affiché, tirets compris. Les anciens fichiers continuent d’utiliser leur mot de passe d’origine. Le code PIN Android peut protéger l’accès à l’appareil, mais ne suffit pas pour chiffrer un fichier portable.
