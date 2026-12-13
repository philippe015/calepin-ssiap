# Sauvegarder Calepin SSIAP sans code sur Android

1. Dans Calepin, ouvrir **Menu → Backup Pro**. Choisir **Créer une sauvegarde** pour le téléphone ou **Exporter vers Google Drive**.
2. Lire l’avertissement, puis choisir **Exporter sans code**. Le sélecteur Android permet de choisir un emplacement privé. Si Drive n’est pas proposé, enregistrer dans Téléchargements, ouvrir Drive et choisir **Nouveau → Importer**.
3. Dans Drive, vérifier que l’envoi est terminé et que le fichier `calepin-sans-code-…json` est bien présent. Éviter les dossiers partagés : le fichier n’est pas chiffré.
4. Pour restaurer : **Menu → Backup Pro → Restaurer une sauvegarde**, choisir le fichier JSON, puis choisir les notes et modules à importer. Aucun PIN ou mot de passe ne sera demandé. Les notes déjà présentes ne sont pas écrasées.

Le fichier inclut les notes, photos et pièces jointes, ainsi que la progression et les réglages pris en charge par Backup Pro. Le verrouillage et le chiffrement local du téléphone restent distincts.

**Anciennes sauvegardes CSP :** elles restent chiffrées avec leur secret d’origine. La RC5 ne sait pas les convertir ni les ouvrir. Pour en récupérer le contenu, ouvrir l’archive dans une version compatible sur un autre appareil avec le secret d’origine, puis exporter les notes en JSON. Ne pas désinstaller une version qui contient encore des données sans sauvegarde vérifiée.
