# Calepin SSIAP Android v0.3.3 – Cyberpunk Scanner & Legal

**by Philou Cyberpunk**

Correctif de démarrage : initialisation des barres système uniquement après installation et attachement de la vue Android, afin d’éviter le NullPointerException de PhoneWindow.getInsetsController sur Android 35.

Choisir le bouton Thème sur l’accueil : Automatique (suit le système), Clair ou Sombre. La préférence est conservée. Nouveau fond bleu nuit, accents cyan/violet, champs, menus natifs et icône harmonisés. Menu > À propos pour afficher la signature. L’emplacement des notes natives est inchangé ; les nouvelles métadonnées photo sont facultatives et rétrocompatibles.

Le test Android vérifie aussi la sélection des thèmes et sa persistance après redémarrage. La signature visuelle n'est pas une clé de signature APK.

## Correctif : carnet Android natif
L’écran principal n’utilise plus WebView. Il conserve le même identifiant d’application et propose notes, catégories, site, mots-clés, suivi, favoris, archives, tâches, horodatage, photos importées et exports JSON/PDF. L'ancien écran web est conservé dans le menu pour récupération éventuelle, mais son démarrage n'est pas garanti.

**Important :** les données WebView et natives sont séparées. Importer une sauvegarde JSON v8/v9/v0.2 dans le carnet natif. L'ancien stockage WebView n'est pas effacé automatiquement. Les APK debug peuvent avoir des signatures différentes : ne désinstaller aucune version contenant des notes non sauvegardées. Les notes natives sont stockées en privé via AtomicFile, sans chiffrement applicatif. Les exports sont non chiffrés.

Le test sur Android 35 crée une note, arrête l'application et vérifie sa présence après redémarrage, Wi-Fi et données mobiles désactivés. Ce n'est pas une validation de toutes les fonctions sur téléphone.

## Installation
Télécharger l'APK de test dans les [préversions GitHub](https://github.com/philippe015/calepin-ssiap/releases). Android 8 ou ultérieur. La dictée Android dépend du service installé et peut utiliser Internet ; ne pas dicter d'informations sensibles. La capture ouvre la caméra du téléphone ; un viseur intégré dans le carnet, les notes audio et la signature permanente restent à développer.

## Compilation
JDK 17, Gradle 8.9, Node 22, SDK Android 35 :
```sh
node android/prepare-assets.cjs
npx --yes tailwindcss@3.4.17 -c android/tailwind.config.cjs -i android/tailwind.css -o android/app/src/main/assets/calepin.css --minify
gradle -p android :app:assembleDebug
```
Le carnet est une aide personnelle et ne remplace pas la main courante officielle.

## Manuscrit (depuis v0.2.4)

Dans une note, ouvrir Manuscrit. Écrire au doigt ou au stylet ; le mode Stylet uniquement ignore le doigt. Les traits sont enregistrés dans la note après chaque geste terminé (sauvegarde différée 700 ms), avec annulation du dernier trait et effacement confirmé. Une page portrait par note, 300 traits et 60 000 points maximum ; le PDF inclut une page manuscrite et les sauvegardes JSON incluent les coordonnées vectorielles. Les sauvegardes précédentes restent compatibles ; réimporter un JSON récent dans une ancienne version peut perdre le manuscrit. Le test automatisé simule le doigt, pas le matériel S Pen. Pas encore de pression variable, reconnaissance d’écriture ni surligneur. Les données restent non chiffrées.

## Photos de formation

Depuis une note : Appareil photo (ouvre l'application caméra Android et récupère le fichier, pas une vignette), Importer photo, Photos du cours. Zoom par pincement ou boutons jusqu'à 6×, déplacement dans l'image, légendes recherchables (300 caractères), suppression confirmée. Rotation EXIF corrigée à l'ajout, JPEG jusqu'à 3200 px sur le grand côté, compressé à 1,5 Mo maximum ; 12 photos par note, quota global existant de 24 Mio pour le carnet. Le JPEG n'est pas l'original 4K ; les images peuvent être redimensionnées davantage. Les légendes figurent dans les PDF et JSON. Les anciennes notes restent lisibles. Demandez l'autorisation avant de photographier les supports. Le test automatisé vérifie l'accès à la galerie vide, la consultation et la légende d'une image de test, ainsi que les fonctions historiques ; la capture caméra, le zoom et la qualité sur téléphone doivent être testés physiquement. OCR, scanner et annotations photo non intégrés.

## Correctif du test Android

Les anciens tests cherchaient les libellés exacts, alors que les boutons des dialogues Android peuvent apparaître en majuscules. Le test normalise les libellés, vérifie le contenu de la galerie vide, déverrouille l’émulateur et conserve les diagnostics (capture, hiérarchie des vues et activité Android) si une étape échoue. L’accueil et le lecteur photo évitent aussi l’ouverture automatique du clavier. Tous les contrôles précédents restent obligatoires.

## Calendrier / Agenda v0.2.6

Sur l’accueil, ouvrir Calendrier / Agenda. Navigation mensuelle (lundi à dimanche), retour à aujourd’hui, nombre d’événements par jour. Sélectionner une date, puis créer un événement : il devient une note de cours modifiable avec photos, manuscrit et texte. Dans l’éditeur, Planifier dans l’agenda permet de modifier la date (1900–2100), choisir une heure ou journée entière et le type (formation, examen, rendez-vous, service, personnel, autre), ou retirer la date sans supprimer la note. Les notes créées le jour sélectionné apparaissent aussi dans une section séparée. Les archives sont exclues du calendrier. Le PDF et le JSON incluent la planification ; l’ancien stockage reste compatible. Agenda local uniquement, pas de notifications, synchronisation externe ou répétitions à ce stade. Le test Android vérifie la création, la persistance et la réouverture d’un événement.

## Jours fériés nationaux v0.2.7

Les onze fêtes légales nationales françaises sont calculées hors connexion selon les règles en vigueur en 2026 (Code du travail, art. L3133-1). Calcul grégorien des fêtes mobiles : lundi de Pâques, Ascension et lundi de Pentecôte. Les dates coïncidentes gardent les deux libellés. Les jours sont signalés en rose/rouge et par un astérisque, avec leur nom dans la journée sélectionnée. Les événements personnels restent indépendants. Les règles particulières d’Alsace-Moselle et des territoires ultramarins ne sont pas incluses. Il ne s’agit pas d’un calendrier historique ni d’une garantie de jour chômé. Source : https://www.service-public.gouv.fr/particuliers/vosdroits/F2405 . Tests Java 1900–2100 et test d’affichage Android de Noël.

## Aide-mémoire juridique

Quatre fiches hors connexion accessibles depuis l’accueil : CPP 53, CPP 73, CSI R631-10 et CP 223-6. Résumés juridiques et conduites à tenir, limites des agents privés, secours, références officielles et date de vérification (04/12/2026). Copie manuelle de chaque fiche. Le contenu est pédagogique, pas une autorisation de contrainte ni un substitut à la formation ou aux consignes légales. Les références CPP 53/73 doivent être revues avant la recodification annoncée au 01/01/2029. Test Android de consultation des quatre fiches. Sources dans LegalGuide.java.

## Accueil professionnel v0.2.9

Accès rapide aux notes, agenda, thème, fiches juridiques, formations (filtre des notes de catégorie Formation, sans archives) et six modèles de rapports modifiables. Aucun écran factice. Dix fiches juridiques au total, recherche par numéro ou mot-clé, sources et limites. Nouveaux articles CP 122-5/6/7, CPP 78-2, CSI L613-2 (version 20/08/2026), RGPD 5/6/32. Modèles personnels, pas une main courante officielle. Chiffrement, signature APK permanente, notifications et OCR restent à développer. Tests Android de consultation, filtrage et modèle.

## Sécurité v0.3.0

**Avant une mise à jour ou réinstallation, exporter une sauvegarde depuis la version déjà installée et en vérifier la restauration.** Dans Sécurité du carnet, créer une sauvegarde chiffrée .csp par mot de passe (12 caractères minimum, recommander une phrase longue et unique). AES-256-GCM, PBKDF2-HMAC-SHA256 600 000 itérations, sel aléatoire 16 octets et IV 12 octets. Mot de passe non conservé. La restauration fusionne les notes sans écraser les IDs existants. Puis activer le chiffrement local AES-GCM avec clé Android Keystore, écriture atomique dans le fichier existant. Le chiffrement est volontaire et irréversible depuis cette version ; en cas de clé perdue, seule une sauvegarde portable permet la récupération. Les anciennes copies/exportations en clair et les traces physiques de stockage ne sont pas effacées. Le profil et les préférences ne sont pas chiffrés. Photos temporaires caméra et exports PDF/JSON ordinaires restent en clair. Le verrouillage facultatif au lancement/recréation utilise biométrie forte ou code Android sur Android 11+, et confirmation du code/schéma sur Android 8–10. Pas de verrouillage automatique en arrière-plan, ni de liaison cryptographique entre authentification et clé ; il ne protège pas contre une application modifiée ou un téléphone compromis. Ne pas stocker de données sensibles dans cette préversion debug. Tests JVM des données altérées et du mauvais mot de passe, test Android de migration et réouverture. Test biométrique physique et parcours complet d’export/restauration via sélecteur non automatisés.

## Signature permanente (configuration facultative)

Ne jamais publier la clé ni les mots de passe dans GitHub. Pour construire une release locale signée, définir de manière sécurisée CALEPIN_KEYSTORE (chemin absolu), CALEPIN_STORE_PASSWORD, CALEPIN_KEY_ALIAS et CALEPIN_KEY_PASSWORD puis exécuter gradle -p android :app:assembleRelease après la préparation des assets. Conserver la clé hors dépôt et en sauvegarde sécurisée. La CI continue à produire un APK debug ; la signature permanente n’est pas configurée faute de clé. Passer d’une clé debug différente à une clé release peut imposer une désinstallation, donc exporter et vérifier une sauvegarde avant toute migration.

## Scanner de documents v0.3.1

Ouvrir une note puis Photos du cours, choisir une image, Scanner le document. Déplacer manuellement les quatre poignées dans l’ordre indiqué ; rotation 90°, remise à zéro. Choisir couleur naturelle, contraste, niveaux de gris ou noir et blanc (seuil global Otsu). Aperçu, puis enregistrer comme nouvelle photo JPEG ; l’original n’est jamais remplacé. Correction projective à quatre points, résolution maximale 2400 px sur le côté long, JPEG limité à 1,5 Mo, 12 photos par note et quota global existant. Le scan fonctionne hors ligne et est inclus dans le PDF et les sauvegardes existantes. Détection automatique des contours, OCR et correction des ombres restent à développer. Test Android sur image synthétique, pas de validation physique de la qualité de capture.

## OCR v0.3.2

Depuis Photos du cours, sélectionner une photo originale ou un scan, puis Lire le texte OCR. Modèle latin embarqué ML Kit Text Recognition 16.0.1, reconnaissance effectuée sur l’appareil sans téléchargement du modèle. Vérifier et corriger le résultat avant de l’enregistrer. Enregistrer le texte conserve le résultat dans les métadonnées de la photo (16 000 caractères maximum), inclus dans les sauvegardes JSON/CSP et dans la recherche ; Ajouter à la note ajoute également une copie à la fin du texte, incluse dans le PDF. Copier le texte utilise le presse-papiers Android. Une seconde lecture permet de remplacer le texte OCR ; elle ne modifie pas automatiquement les copies déjà ajoutées dans les notes. Le moteur n’est pas une garantie d’exactitude, notamment pour le manuscrit, les tableaux complexes et les images floues. La taille APK augmente. ML Kit peut collecter des données de diagnostic selon ses conditions ; la reconnaissance elle-même est locale, pas une garantie d’absence totale de télémétrie. Source : https://developers.google.com/ml-kit/vision/text-recognition/v2/android . Test Android hors Wi-Fi et données mobiles sur document synthétique imprimé. Aucun test de précision sur des photos réelles à ce stade.

### Correctif compilation OCR (Kotlin)

L’ajout de ML Kit révélait des classes dupliquées entre kotlin-stdlib 1.8.22 et kotlin-stdlib-jdk7/jdk8 1.6.21. Le BOM Kotlin 1.8.22 et les contraintes de dépendances alignent les variantes JDK sur la même génération, sans retirer ML Kit. La CI affiche la résolution Kotlin et vérifie explicitement les classes dupliquées avant la compilation. Tous les tests Android hors connexion sont conservés.

## Scanner et harcèlement au travail v0.3.3

Le bouton Enregistrer le scan est désormais disponible directement après les réglages (aperçu facultatif). Les deux chemins d’enregistrement utilisent la même méthode et conservent l’original. Quinze fiches juridiques : cinq nouvelles fiches couvrent le harcèlement moral et sexuel, la prévention, la protection contre les représailles, les preuves et recours prud’homaux, et le dépôt de plainte pénale (CPP 15-3, 40 et 8). Sources officielles consultables, résumés pédagogiques vérifiés le 04/12/2026. Tests Android étendus aux deux modes de sauvegarde et aux nouvelles fiches. Le quota de photos reste inchangé. APK de test : ne pas conserver de données sensibles ou de dossiers de harcèlement réels dans le carnet.

## Formation Manager v0.3.4

Dans une note, utiliser Classer dans un dossier pour choisir SSIAP 1, SSIAP 2, APS, SST, Recyclages ou un nom personnalisé ; renseigner un chapitre facultatif. Mes formations permet de parcourir les dossiers et chapitres, créer une note dans le dossier courant et modifier la couleur des dossiers contenant des notes. Le classement ne déplace pas physiquement les photos : les champs folder/chapter/folderColor sont intégrés à chaque note et aux sauvegardes JSON/CSP ; les anciennes notes restent non classées. Les dossiers personnalisés et chapitres sont virtuels, dérivés des notes : ils disparaissent lorsqu’aucune note ne leur est associée. Un dossier principal et un niveau de sous-dossier par note ; export global existant, pas encore d’export filtré ni de renommage global. Les règles de chiffrement et les quotas existants restent inchangés. Tests Android du classement, couleur, persistance, conservation des documents et migration chiffrée. CI : reprise limitée aux erreurs réseau HTTP 429, sans ignorer les autres erreurs.

## Quick Scan v0.3.5

Deux raccourcis visibles sur l’accueil et dans chaque note : Scanner document et Reconnaissance OCR. Choisir Prendre une photo ou Importer un document (image JPEG/PNG, etc. ; pas de PDF entrant), ou Utiliser une photo de la note dans l’éditeur. Depuis l’accueil une note de formation est ouverte, puis l’appareil photo Android ou le sélecteur de fichiers. Après acquisition et sauvegarde de l’original, l’outil choisi s’ouvre automatiquement. Annuler l’outil conserve l’original ; annuler la source avant ouverture de la note ne crée aucune note. L’annulation du sélecteur après ouverture peut laisser un brouillon vide, comme précédemment. Le scanner conserve toujours l’original et crée une copie : deux places sont nécessaires pour une nouvelle capture, une place pour une image déjà présente. Quotas, OCR local, chiffrement et dossiers inchangés. Les tests Android vérifient les deux raccourcis d’accueil, le scanner et l’OCR depuis une photo existante. La capture caméra réelle et le retour du sélecteur sur différents téléphones restent à valider. Le scanner multipage n’est pas inclus dans cette évolution.

## PDF Manager v0.3.6

Dans une note contenant des photos ou scans, ouvrir PDF multipage. Sélectionner/désélectionner les images, les déplacer avec Monter/Descendre, prévisualiser chaque page, choisir le nom du fichier et afficher ou non les légendes et numéros. Export PDF A4, une image par page, dans l’ordre affiché. Les originaux et le classement du carnet ne changent pas. Plusieurs acquisitions ou scans successifs dans la même note peuvent être regroupés. Limite existante : 12 images par note, originaux et scans compris. Export PDF non chiffré, via sélecteur Android ; aucune importation de PDF entrant, pas de fusion de notes différentes ni de calque OCR dans le PDF. Le test Android contrôle l’interface, l’ordre, la sélection, l’aperçu et la confirmation ; l’écriture via le sélecteur système et l’ouverture du fichier sur téléphone restent à valider.

### Correctif CI v0.3.6

La compilation APK avait réussi. Le test Android a échoué pendant la lecture ADB du fichier après l’insertion OCR (code 255, cause précise non affichée). Lecture du fichier atomique validé via adb exec-out avec délai borné et affichage des erreurs, contrôle explicite du texte attendu, diagnostic du répertoire, reprise limitée de l’activation de l’accueil lorsque l’émulateur ne l’affiche pas. Aucune suppression des contrôles de persistance, ni des tests scanner/PDF/OCR/chiffrement. Les erreurs réelles de stockage sont journalisées sans afficher le contenu des notes. La publication exige toujours la réussite de tous les tests.

## Audio Recorder v0.3.7

Dans une note, Audio permet de lancer un enregistrement avec accord explicite des personnes concernées et autorisation RECORD_AUDIO Android. Barre REC visible pendant la prise de notes, chronomètre, pause/reprise, arrêt et sauvegarde automatique à l’arrêt. L’enregistrement se termine au passage en arrière-plan ; pas de service de capture en arrière-plan. AAC mono M4A, débit demandé 48 kbit/s, maximum 4 minutes/2 Mio par extrait, 6 extraits par note et quota global du carnet inchangé (24 Mio JSON, base64 comprise). Audio stocké dans le JSON du carnet : chiffré lorsque le chiffrement local est actif, inclus dans les sauvegardes JSON/CSP. Pendant la capture, fichier temporaire en clair dans le cache privé, supprimé après arrêt ou nettoyage au démarrage suivant ; perte possible si processus tué avant finalisation. Un extrait dont l’enregistrement échoue reste temporairement en mémoire, peut être réessayé ou exporté. Lecture en mémoire sans fichier temporaire déchiffré, pause/reprise, renommage, suppression et export M4A non chiffré via Android. Pas de transcription, de longs cours continus ni d’audio incorporé au PDF. Test Android : micro simulé, pause/reprise, format M4A, persistance, lecture et migration chiffrée ; la qualité du microphone et l’export sur téléphone réel restent à valider. APK debug : ne pas conserver de données sensibles.

## Storage Plus v0.3.8

Quota JSON atomique porté à 32 Mio (photos, manuscrits, notes, OCR et audio, encodage compris). Format CSL/CSP inchangé et limites de lecture/chiffrement adaptées. Nouveaux extraits AAC mono à débit demandé 32 kbit/s, 4 Mio et 15 minutes au maximum ; durée ajustée à l’espace disponible avant démarrage. Le calcul tient compte de l’encodage base64, d’une marge pour métadonnées et de l’espace disque requis pour réécrire atomiquement le carnet. Pour une heap maximale inférieure à 256 Mio, la croissance liée aux nouveaux audios reste limitée à 24 Mio. Menu > Gestion du stockage : taille, quota, compteurs, espace libre, estimation de durée et état du chiffrement. Six extraits maximum par note. Anciens audios et sauvegardes compatibles ; une sauvegarde dépassant les anciennes limites ne pourra pas être restaurée dans une version antérieure. Le quota n’est pas une garantie de performance sur tous les téléphones. Stockage toujours dans le JSON, pas de fichiers audio séparés, pas de transcription ni capture en arrière-plan. Les tests de budget sont exécutés en JVM ; le test Android couvre une capture courte et le tableau de stockage, pas un enregistrement de quinze minutes ni un carnet plein. Exports audio non chiffrés, fichiers temporaires privés en clair comme précédemment.

## Voice Intelligence v0.3.9

Dans une note > Audio > sélectionner un extrait > Transcrire en français. Le modèle `vosk-model-small-fr-0.22` (Apache-2.0, environ 41 Mo compressés) est téléchargé depuis Alpha Cephei lors de la construction et embarqué dans l’APK. Pour une compilation locale, après préparation des assets, placer le ZIP officiel intact dans `android/app/src/main/assets/vosk-model-small-fr-0.22.zip` (https://alphacephei.com/vosk/models/vosk-model-small-fr-0.22.zip). Vosk Android 0.3.75 et JNA 5.18.1, modèle extrait au premier usage dans le stockage privé, avec contrôle des chemins et de la taille. Aucun transfert du contenu audio pour la transcription ; décodage M4A par MediaCodec, PCM mono 16 kHz en mémoire, reconnaissance Vosk en tâche de fond pendant l’usage de l’application, progression et annulation. Texte modifiable, 24 000 caractères par extrait, enregistré avec l’audio, recherchable, compatible sauvegardes et chiffrement. Ajout explicite en fin de note ; pas de résumé automatique, ponctuation élaborée, identification des locuteurs ni garantie d’exactitude. Taille APK accrue, espace libre d’au moins 160 Mio demandé lors de la première extraction. Le modèle ne contient pas de données utilisateur. Tests prévus sur phrase française synthétique, Wi-Fi et données désactivés ; précision réelle et performance sur 15 minutes restent à tester. Sources : https://alphacephei.com/vosk/models et https://github.com/alphacep/vosk-android-demo. Les licences Vosk et du modèle sont Apache 2.0 ; conserver les notices distribuées dans l’archive et la bibliothèque. Les autres fonctions, quotas et limites de sécurité restent inchangés.
