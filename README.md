# Calepin SSIAP – Android v0.5.3

**Nouvelle orientation : application Android installable par APK.** Voir le [manuel Android](android/README.md) et les [préversions GitHub](https://github.com/philippe015/calepin-ssiap/releases). Le site web historique est conservé.

# Calepin SSIAP – v9.0 (préversion)

Carnet numérique personnel pour les agents de sécurité incendie, maintenu par Philou.
Application web en français, adaptée aux smartphones et ordinateurs.

**Attention :** ce carnet ne remplace ni la main courante officielle de l'employeur, ni les procédures du site, ni un registre réglementaire. Les horodatages proviennent de l'appareil et les notes sont modifiables.

## Android v0.5.3 : Cyberpunk Training Academy

by Philou Cyberpunk · Thèmes clair, sombre et automatique, icône et identité visuelle personnalisées.

## Démarrage natif

Le carnet natif est maintenant l'écran principal. Voir le [manuel Android](android/README.md) pour les fonctions, limites et migration par JSON. L'ancien écran WebView reste optionnel.

## Nouveautés carnet de poche

Favoris, archives réversibles, filtres, mots-clés, suivi des tâches, date/heure en un geste, duplication et nouvelle note rapide sur mobile.

## Utilisation

- Ouvrir `index.html` dans un navigateur moderne, ou consulter le site une fois déployé via GitHub Pages : https://philippe015.github.io/calepin-ssiap/
- Modifier le profil, créer une note et sélectionner une catégorie et un site.
- Insérer un modèle de prise de service, ronde, anomalie, intervention, consigne ou relève.
- La saisie est sauvegardée automatiquement après 600 ms d'inactivité ; le bouton Sauver reste disponible.
- Chercher un mot ou un site, et filtrer par catégorie.
- Ajouter des photos JPEG, PNG, WebP ou GIF (15 Mo maximum par fichier, 12 photos par note ; compression JPEG 1280 px maximum).
- Utiliser Imprimer / PDF et choisir Enregistrer au format PDF dans le navigateur.
- Exporter une note en JSON ou récupérer son HTML ; sauvegarder l'ensemble des notes depuis la barre latérale.
- Restaurer une sauvegarde JSON : les identifiants déjà présents ne sont pas écrasés. Les sauvegardes v8 utilisent le même stockage et sont prises en charge.

## Confidentialité et limites

- Notes conservées dans le stockage local du navigateur, sans compte distant ni synchronisation. Elles ne sont pas chiffrées.
- Le stockage peut être effacé par le navigateur ; faire des sauvegardes régulières dans un espace autorisé et protégé.
- Le quota de stockage dépend du navigateur. Les photos occupent rapidement de la place. Une sauvegarde échouée ne doit pas être considérée comme enregistrée.
- La dictée Web Speech dépend du navigateur et peut envoyer l'audio au service de reconnaissance. Ne pas dicter de données confidentielles.
- L'analyse de texte est heuristique, pas une IA générative.
- L'interface charge Tailwind CSS depuis un CDN externe. Le mode hors connexion intégral et la suppression de cette dépendance restent à réaliser. Ne pas utiliser pour des données sensibles ou professionnelles sans validation de l'employeur.
- Les modèles sont des aides à la rédaction, pas des procédures d'urgence.

## Contrôle qualité

Les tests navigateur sont déclenchés par GitHub Actions. En local, avec Node.js et npm :

```sh
npm install --no-save playwright@1.51.1
npx playwright install chromium
node --test tests/smoke.cjs
```

## Suite du développement

- Ressources entièrement locales et installation PWA.
- Stockage IndexedDB, sauvegarde chiffrée optionnelle et récupération contrôlée.
- Vérification sur Android et iOS, accessibilité et tests des fonctions d'impression.
- Éventuel module de révision SSIAP distinct, fondé sur les textes officiels vérifiés.

La branche `amelioration-v9-ssiap` est une préversion de validation ; le site public reste sur la branche principale jusqu'à fusion.

## Manuscrit

Écriture au doigt ou au stylet sur papier ligné, sauvegarde vectorielle, annulation du dernier trait et PDF. Voir le manuel Android.

## Formation Edition

Caméra Android, import de photos, galerie zoomable, légendes recherchables et export PDF illustré. Voir les limites dans le manuel Android.

## Agenda Edition

Calendrier mensuel local, événements liés aux notes, dates et heures de formation, examens et rendez-vous. Pas de synchronisation ni notifications à ce stade.

## Jours fériés

Les onze jours fériés nationaux français, fixes et mobiles, sont calculés hors connexion et affichés dans l’agenda. Hors particularités régionales.

## Aide-mémoire juridique

Fiches CPP 53/73, CSI R631-10 et CP 223-6 : résumés, conditions, conduite à tenir et références officielles. Accessible hors connexion.

## Professional Edition

Accueil enrichi : formations, modèles de rapports, dix fiches juridiques et recherche hors connexion. Les données ne sont pas chiffrées par l’application.

## Secure Edition

Chiffrement volontaire du carnet par Android Keystore, sauvegarde portable chiffrée et verrouillage au lancement. Voir android/README.md pour les limites et la migration. APK debug de test ; ne pas utiliser de données sensibles.

## Scanner Edition

Recadrage manuel, perspective à quatre coins, rotation, contraste, gris, noir et blanc et aperçu. Le scan est enregistré comme nouvelle photo, l’original est conservé. Aucun OCR à ce stade.

## OCR Edition

Reconnaissance locale des caractères latins avec modèle embarqué, correction manuelle, stockage du texte OCR par photo, recherche et ajout explicite à la note. Le scanner est conservé.

## Scanner & Legal

Enregistrement direct du scan après les réglages, aperçu facultatif et conservation de l’original. Cinq fiches sur le harcèlement au travail et les recours ; quinze fiches juridiques au total.

## Formation Manager

Dossiers prédéfinis et personnalisés, sous-dossiers de chapitre, couleurs, recherche et classement compatible avec les sauvegardes existantes. Les dossiers personnalisés sont créés par le classement d’une note.

## Quick Scan

Raccourcis Scanner document et Reconnaissance OCR sur l’accueil et dans chaque note. Caméra, import d’image et sélection d’une photo de la note ; ouverture automatique de l’outil choisi.

## PDF Manager

Regrouper les photos et scans d’une note dans un PDF A4 multipage avec sélection, réorganisation, aperçu, nom et légendes facultatives. Originaux conservés.

## Audio Recorder

Enregistrement AAC/M4A dans les notes avec accord, chronomètre, pause/reprise, lecture, renommage et export. Extraits courts de 4 min maximum, intégrés aux sauvegardes et au chiffrement local si activé. Pas de capture en arrière-plan.

## Storage Plus

Quota porté à 32 Mio, audio AAC 32 kbit/s jusqu’à 15 minutes par extrait selon la capacité disponible, gestion du stockage et estimation de durée. Format de sauvegarde conservé, pas de transcription à ce stade.

## Voice Intelligence

Transcription locale française des extraits M4A avec Vosk et modèle français embarqué, édition, recherche, sauvegarde et ajout à la note. Pas d'envoi audio à un service distant. Voir le manuel Android pour les limites et la compilation.

## Training Academy

Module de révision SSIAP 1 et SSIAP 2 : importer une banque JSON personnelle, choisir un chapitre, séries de questions uniques ou multiples, chronomètre optionnel, correction sourcée, examen blanc et reprise des erreurs. La banque de formation personnelle n’est pas publiée dans le dépôt.

## Banque QCM intégrée v0.5.3

411 questions corrigées (229 SSIAP 1 et 182 SSIAP 2) disponibles directement dans l’APK, hors connexion, sans import. Les banques personnelles restent disponibles. Corrigés des supports fournis, non validés réglementairement. Les fichiers Excel originaux ne sont pas inclus.

## Exam Pro v0.5.3

411 QCM conservés. Examen intensif 4 × 40 sans répétition, sauvegarde et reprise de série, historique et courbe, statistiques par chapitre, révision ciblée et lecture vocale française locale si installée.

## Smart Learning v0.5.3

Révisions espacées des 411 QCM, favoris, suivi individuel, objectif quotidien configurable et priorité aux erreurs dues. Les corrigés d’origine et Exam Pro sont conservés. Suivi local par banque et niveau.

## Main Courante Pro v0.5.3

Journal personnel horodaté, rondes et interventions, recherche, filtres, signature graphique, export PDF. Score QCM détaillé en direct et résultats d’examen. Ne remplace pas la main courante officielle.

## Planning Pro v0.5.3

Planning personnel mensuel/annuel, vacations, heures nettes estimées, congés, repos et échéances, export PDF, transfert volontaire au calendrier Android. Calculs indicatifs, non destinés à la paie. Main courante et 411 QCM conservés.

## Encyclopédie SSIAP v0.5.3

21 fiches techniques originales, hors connexion, recherche et favoris, sources Légifrance et INRS datées, copie dans les notes. Les synthèses ne remplacent pas les consignes locales ni les textes en vigueur. Planning, main courante et 411 QCM conservés.

## Storage Pro v0.5.3

Quota adaptatif jusqu’à 64 Mio, audio jusqu’à 30 minutes selon appareil, pièces jointes PDF (3 × 8 Mio selon budget), photos compactes facultatives, tableau et nettoyage du cache. Chiffrement et sauvegardes existants conservés, médias toujours dans le carnet JSON.

## Backup Pro v0.5.3

Sauvegarde CSP étendue aux données de révision, banque personnelle, favoris et paramètres. Restauration intégrale sur installation vide ; import des notes uniquement sur carnet existant. Ne pas supprimer l’original avant vérification de la restauration.

## Security Pro v0.5.3

Corbeille restaurable, protection des récents, verrouillage automatique configurable et différé pendant opérations sensibles, vérification CSP sans import, journal local et rappel de sauvegarde dans l’accueil. Sauvegarder avant mise à jour et ne pas rétrograder avec des notes en corbeille.

## SSIAP Intelligence v0.5.3 (preview)

Recherche documentaire hors connexion et moteur LiteRT-LM facultatif (modèle .litertlm à importer, ARM64), explication QCM, synthèse d’extrait et lecture française hors réseau. Réponses IA à vérifier, aucun modèle inclus. Test sur appareil réel requis.

## SSIAP Intelligence v0.5.3 — téléchargement des modèles

Assistant SSIAP Intelligence > Moteur IA local. Deux liens ouvrent le navigateur Android :
- [Gemma 4 E2B GPU (2,34 Go)](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it-gpu.litertlm?download=true) : télécharger le fichier `gemma-4-E2B-it-gpu.litertlm`, activer GPU, prévoir environ 5 Go libres (téléchargement + copie et marge).
- [Gemma 3 270M léger (304 Mo)](https://huggingface.co/litert-community/gemma-3-270m-it) : connexion Hugging Face et acceptation des conditions, onglet Files, sélectionner `gemma3-270m-it-q8.litertlm`. Essayer CPU d’abord.

Après téléchargement, revenir dans le moteur, choisir Importer un modèle .litertlm puis sélectionner le fichier dans Téléchargements. Pas de .task ni de GGUF. Modèle non inclus, téléchargement manuel via navigateur, aucune clé ou donnée personnelle du carnet envoyée par le module de téléchargement. Les tailles sont celles affichées par Hugging Face lors de la vérification du 6 décembre 2026 ; compatibilité réelle du modèle avec le téléphone à tester. Le test Android contrôle la présence des liens et du bouton d’import, pas un téléchargement de plusieurs Go.

## AI Engine Fix v0.5.3

Accès GPU Android corrigé (OpenCL), mode automatique, test réel et diagnostic détaillé. Modèle existant conservé, compatibilité à confirmer sur téléphone.

## SSIAP Academy 100 v0.5.3

100 fiches techniques et 100 questions de mémorisation hors connexion, six thèmes, filtres SSIAP 1/2, favoris et moteur documentaire enrichi. Reprise fidèle des fiches du site ; références indicatives. Les 411 QCM sont inchangés.

## v0.5.4 — Oral Academy
60 trames de cours de 15 minutes, tirage sans doublon persistant, deux chronomètres, auto-évaluation, jury IA local facultatif et transfert aux notes pour export PDF. Banque d'entraînement indépendante, pas les sujets officiels. Référentiel : https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000023142208 .

## v0.5.5 — Oral Academy PRO
60 textes d’appui à développer en animation de 15 minutes (pas 15 minutes de lecture intégrale), 300 questions/réponses, 19 schémas textuels de principe, lecture avec voix Android française hors connexion si installée, auto-évaluation par sujet enregistrée dans les préférences locales. Export via les notes. Les sujets et questions sont des entraînements non officiels. Les articles DF 1, DF 3, DF 5 et MS 1 ont été consultés le 6 décembre 2026 ; les autres références sont des pistes à vérifier avec le formateur. La grille ne reproduit pas une notation officielle et l’IA ne décide pas de l’aptitude.

## v0.5.6 — Cyberpunk Version Fix
Correctif de l’affichage du numéro de version : BuildConfig.VERSION_NAME sur l’accueil et dans À propos. Test Android comparant ces deux écrans à la version installée. Les fonctions de la v0.5.5 sont conservées. APK debug : sauvegarder avant toute réinstallation en cas de signature incompatible.

## v0.5.7 — Cyberpunk Oral Academy QCM
300 questions à choix unique (3 choix ou oui/non), 5 par sujet et séries aléatoires de 20 ou 40 sans répétition, correction immédiate, résultat sur 20 et erreurs locales à revoir jusqu'à réussite. Le mode oral libre reste disponible. Banque d'entraînement non officielle ; les distracteurs sont des propositions incorrectes à ne pas appliquer. Les résultats et erreurs sont des préférences locales, non synchronisées.

## v0.5.8 — Cyberpunk Exam Trainer PRO
330 questions (300 QCU et 30 nouvelles à réponses multiples), examen mixte de 40 questions dont 10 multiples, correction immédiate et barème tout ou rien pour chaque question, chrono facultatif 30/60 secondes par question. Les erreurs sont mémorisées jusqu’à une nouvelle réussite, les statistiques par sujet comptent les tentatives depuis v0.5.8 et l’historique conserve les 50 dernières séries terminées. Favoris pédagogiques locaux ; schémas graphiques de principe pour le désenfumage, SSI et moyens de secours. Jury vocal guidé : lecture des questions par voix locale, réponse orale libre et corrigé à révéler, sans reconnaissance ou notation automatique de la voix. Entraînement non officiel ; pas de synchronisation des préférences locales. Références à vérifier avec le formateur.

## v0.5.9 — Cyberpunk Encyclopedia 150
150 fiches techniques et questions de mémorisation hors connexion, dont 50 nouvelles fiches (10 SSI/installations, 10 ERP/IGH, 10 prévention, 8 moyens de secours, 6 organisation et 6 management). Les 100 identifiants historiques et les favoris sont conservés. Filtre nouveautés, recherche locale et tuteur IA élargis. Références générales ERP/IGH/SSIAP et INRS consultées le 6 décembre 2026 ; les synthèses sont des aides de révision, pas une validation exhaustive article par article. Oral Academy 330 questions et QCM 411 conservés. APK debug : sauvegarder avant réinstallation.
