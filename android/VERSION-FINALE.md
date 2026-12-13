# Calepin SSIAP : passage à la version stable

La branche candidate reste distincte du site public et de la dernière version validée sur téléphone. Une préversion signée en mode debug n’est pas un canal de mise à jour pérenne.

## À vérifier avant publication

1. Sur un émulateur jetable, créer et vérifier une archive CSP depuis Backup Pro, puis la restaurer dans une installation vide. Vérifier le texte, la photo, sa légende, les résultats QCM et le réglage des sons désactivés.
2. Sur un téléphone de test, vérifier en mode hors ligne : note rapide, retour à la dernière note, photo et annulation, scanner/OCR et révisions SSIAP 1 et 2.
3. Configurer une clé de signature conservée par le propriétaire du projet et une copie sécurisée de cette clé. Ne jamais la déposer dans le code ni dans les journaux. Tester deux APK stables successifs sur un environnement jetable : l’installation du second doit préserver les données.
4. Pour passer d’un ancien APK signé avec une autre clé, vérifier la sauvegarde CSP **et sa restauration sur l’installation de test** avant toute désinstallation. Ne pas supposer qu’une nouvelle clé permettra une mise à jour sur place. Les archives antérieures restent lisibles par la candidate, mais ne contiennent pas le réglage Sons des réponses ; il faudra le régler de nouveau.
5. Mettre le site à jour uniquement après validation. Vérifier que le lien principal, le lien de secours et le numéro affiché pointent tous vers l’APK stable effectivement publié.

Les archives CSP créées par la candidate ne sont pas lisibles dans les versions antérieures : conserver séparément l’archive d’origine.

## Préparer l’APK signé sur le PC du propriétaire

La branche `android-v1.0.0-signature` propose le code de la 1.0.0 mais ne publie rien. Le test GitHub utilise une clé jetable, détruite après signature : ses deux APK ne sont pas distribués. Il vérifie l’identité du certificat, les codes de version et la conservation de la note et du thème après mise à jour sans désinstallation.

**Si une clé de production existe déjà, réutiliser cette clé ; ne pas en créer une autre.** Pour une première clé permanente, sur un PC de confiance muni d’un JDK, créer le fichier hors du dépôt. Keytool demande le mot de passe sans l’écrire dans la commande :

```bash
umask 077
mkdir -p "$HOME/.local/share/calepin-signature"
export CALEPIN_KEYSTORE="$HOME/.local/share/calepin-signature/calepin-release.p12"
export CALEPIN_KEY_ALIAS=calepin-release
keytool -genkeypair -storetype PKCS12 -keystore "$CALEPIN_KEYSTORE" \
  -alias "$CALEPIN_KEY_ALIAS" -keyalg RSA -keysize 4096 \
  -validity 10000 -dname 'CN=Calepin SSIAP'
keytool -list -v -keystore "$CALEPIN_KEYSTORE" -alias "$CALEPIN_KEY_ALIAS"
```

Conserver la clé dans deux emplacements protégés et son mot de passe dans un gestionnaire. Ne pas les envoyer dans une conversation ni les mettre dans Git. L’empreinte SHA-256 du certificat, contrairement à la clé et au mot de passe, peut être partagée : noter celle affichée par Keytool et la comparer à chaque build.

Depuis la racine du projet, avec JDK 17, Gradle 8.9, Node 22 et SDK Android 35 configurés, préparer les ressources comme dans la [compilation normale](README.md#compilation), puis télécharger le modèle Vosk comme dans le [workflow de signature](../.github/workflows/android-signature.yml). Dans un terminal Bash de confiance :

```bash
read -r -p 'Empreinte SHA-256 du certificat attendu : ' CALEPIN_CERT_SHA256
read -r -s -p 'Mot de passe du fichier PKCS12 : ' CALEPIN_STORE_PASSWORD; printf '\n'
export CALEPIN_CERT_SHA256 CALEPIN_STORE_PASSWORD
export CALEPIN_KEY_PASSWORD="$CALEPIN_STORE_PASSWORD"
bash android/tools/build-signed.sh
unset CALEPIN_STORE_PASSWORD CALEPIN_KEY_PASSWORD
```

Ne publier que si le script confirme l’empreinte attendue **et** si la migration est validée sur un appareil de test. Le premier APK stable ne pourra pas se mettre à jour sur un APK RC1 signé avec un autre certificat. Sauvegarder dans RC1 et tester une restauration ailleurs avant toute désinstallation.
