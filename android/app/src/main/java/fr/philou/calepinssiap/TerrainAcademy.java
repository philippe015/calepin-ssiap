package fr.philou.calepinssiap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Offline fictional scenarios, not an official examination or operational procedure. */
final class TerrainAcademy {
    static final String NOTICE="Situations fictives, entraînement non officiel. En intervention réelle, respecter les consignes du site, les compétences et les autorisations. Ne pas retarder la protection, l’alerte ou les secours.";
    static final class Scene {
        final String asset,caption;
        Scene(String asset,String caption){this.asset=asset;this.caption=caption;}
    }
    private static final Scene VUE_135=new Scene("cours/ssiap_1_3_5.webp","Tableau de signalisation du SSI.");
    private static final Scene VUE_CALE=new Scene("pcs/cale.webp","Une cale en bois au bas d’une porte.");
    private static final Scene VUE_ISSUE=new Scene("pcs/issue.webp","Des cartons devant une sortie.");
    private static final Scene VUE_ETAGE=new Scene("pcs/etage.webp","De la fumée est visible en partie haute de la porte.");
    private static final Scene VUE_MEUBLE=new Scene("terrain/meuble.webp","Une armoire masque partiellement un extincteur.");
    private static final Scene VUE_132=new Scene("cours/ssiap_1_3_2.webp","Portes d’ascenseur et palier.");
    private static final Scene VUE_127=new Scene("cours/ssiap_1_2_7.webp","Bloc lumineux au-dessus d’une porte.");
    private static final Scene VUE_146=new Scene("cours/ssiap_1_4_6.webp","Échange entre un agent et un sapeur-pompier à l’entrée.");
    private static final Scene VUE_131=new Scene("cours/ssiap_1_3_1.webp","Armoires fermées dans un local électrique.");
    private static final Scene VUE_ESCALIER=new Scene("pcs/escalier.webp","Échange avec un occupant en fauteuil près de l’escalier.");
    private static final Scene VUE_141=new Scene("cours/ssiap_1_4_1.webp","Agents réunis dans le hall.");
    private static final Scene VUE_211=new Scene("cours/ssiap_2_1_1.webp","Équipe autour d’un plan et d’un tableau de service.");
    private static final Scene VUE_219=new Scene("cours/ssiap_2_1_9.webp","Un agent et un intervenant consultent un document dans un atelier.");
    private static final Scene VUE_152=new Scene("cours/ssiap_1_5_2.webp","Deux agents munis de radios échangent dans un couloir.");
    private static final Scene VUE_213=new Scene("cours/ssiap_2_1_3.webp","Séance de formation en salle.");
    private static final Scene VUE_142=new Scene("cours/ssiap_1_4_2.webp","Rédaction d’une note dans un registre.");
    private static final Scene VUE_242=new Scene("cours/ssiap_2_4_2.webp","Présentation d’un plan aux secours.");
    private static final Scene VUE_147=new Scene("cours/ssiap_1_4_7.webp","Échange avec des occupants dans un couloir.");
    private static final Scene VUE_PLAN=new Scene("terrain/plan.webp","Plan mural difficile à lire derrière une protection abîmée.");
    private static final Scene VUE_145=new Scene("cours/ssiap_1_4_5.webp","Extincteur portatif sur une aire d’exercice.");
    private static final Scene VUE_221=new Scene("cours/ssiap_2_2_1.webp","Détecteur au plafond.");
    private static final Scene VUE_212=new Scene("cours/ssiap_2_1_2.webp","Deux agents échangent au sujet d’un équipement.");
    private static final Scene VUE_MALAISE=new Scene("pcs/accueil.webp","Une personne assise est accompagnée dans un hall.");
    private static final Scene VUE_ACCUEIL=new Scene("terrain/accueil.webp","Deux couloirs semblables partent du même accueil.");
    private static final Scene VUE_RADIO=new Scene("pcs/radio.webp","Un agent consulte sa radio portative.");
    private static final Scene VUE_241=new Scene("cours/ssiap_2_4_1.webp","Équipe au poste central de sécurité.");
    private static final Scene VUE_143=new Scene("cours/ssiap_1_4_3.webp","Écrans et poste de travail du PC.");
    private static final Scene VUE_218=new Scene("cours/ssiap_2_1_8.webp","Un technicien et un agent en discussion.");
    private static final Scene VUE_214=new Scene("cours/ssiap_2_1_4.webp","Réunion de trois personnes autour d’une table.");
    private static final Scene VUE_215=new Scene("cours/ssiap_2_1_5.webp","Observation d’un exercice avec une grille d’évaluation.");
    private static final Scene VUE_NUIT=new Scene("pcs/nuit.webp","Couloir avec peu de lumière.");
    private static final Scene VUE_217=new Scene("cours/ssiap_2_1_7.webp","Deux agents consultent un panneau d’information.");
    private static final Scene VUE_CAPOT=new Scene("terrain/capot.webp","Élément de protection rouge visible sous un détecteur.");
    private static final Scene VUE_CABLE=new Scene("terrain/cable.webp","Partie endommagée d’un câble au sol.");
    private static final Scene VUE_126=new Scene("cours/ssiap_1_2_6.webp","Ouvrant en toiture vu depuis l’intérieur.");
    private static final Scene VUE_GRILLE=new Scene("terrain/grille.webp","Une feuille recouvre une grande partie de la grille.");
    private static final Scene VUE_222=new Scene("cours/ssiap_2_2_2.webp","Porte à deux vantaux dans un couloir.");
    private static final Scene VUE_JOINT=new Scene("terrain/joint.webp","Joint décollé sur le chant d’une porte.");
    private static final Scene VUE_CADRAN=new Scene("terrain/cadran.webp","Vue rapprochée d’un manomètre d’extincteur.");
    private static final Scene VUE_RIA=new Scene("terrain/ria.webp","Dévidoir mural avec de l’eau au sol.");
    private static final Scene VUE_223=new Scene("cours/ssiap_2_2_3.webp","Tuyauteries et organes du local de pompage.");
    private static final Scene VUE_134=new Scene("cours/ssiap_1_3_4.webp","Raccord sur une colonne dans un escalier.");
    private static final Scene VUE_144=new Scene("cours/ssiap_1_4_4.webp","Une agente longe une zone délimitée par des barrières.");
    private static final Scene VUE_CHARGEUR=new Scene("terrain/chargeur.webp","Boîtier de chargeur présentant des traces brunes.");
    private static final Scene VUE_BIDONS=new Scene("terrain/bidons.webp","Récipients sans étiquette visible sur une étagère.");
    private static final Scene VUE_RADIATEUR=new Scene("terrain/radiateur.webp","Cartons et papier à proximité immédiate d’un radiateur.");
    private static final Scene VUE_FUMEE=new Scene("pcs/fumee.webp","Fumée dans une réserve.");
    private static final Scene VUE_125=new Scene("cours/ssiap_1_2_5.webp","Vue d’une circulation menant à une sortie.");
    private static final Scene VUE_HORLOGES=new Scene("terrain/horloges.webp","Deux horloges sur le bureau du PC.");
    private static final Scene VUE_122=new Scene("cours/ssiap_1_2_2.webp","Vue générale d’une galerie à plusieurs niveaux.");
    private static final Scene VUE_232=new Scene("cours/ssiap_2_3_2.webp","Visite du bâtiment avec les responsables du site.");
    private static final Scene VUE_124=new Scene("cours/ssiap_1_2_4.webp","Deux vantaux fermés, avec leurs bras articulés.");
    private static final Scene VUE_CHAISES=new Scene("terrain/chaises.webp","Trois chaises supplémentaires dans l’allée centrale.");
    private static final Scene VUE_LINGE=new Scene("terrain/linge.webp","Chariot de linge au milieu d’un couloir d’hôtel.");
    private static final Scene VUE_ECRIT=new Scene("terrain/ecrit.webp","Une agente présente un carnet à un visiteur.");
    private static final Scene VUE_RASSEMBLEMENT=new Scene("terrain/rassemblement.webp","Un groupe attend dehors près du panneau de rassemblement.");
    private static final Scene VUE_FUITE=new Scene("terrain/fuite.webp","De l’eau tombe du plafond sur un sol carrelé.");
    private static final Scene VUE_BAGAGES=new Scene("terrain/bagages.webp","Des valises sont déposées à proximité d’une rampe.");
    private static final Scene VUE_STOCKAGE=new Scene("terrain/stockage.webp","Des cartons sont stockés près des canalisations du plafond.");
    private static final Scene VUE_HYDRANT=new Scene("terrain/hydrant.webp","Un camion stationne au ras d’un poteau d’incendie.");
    private static final Scene VUE_STAND=new Scene("terrain/stand.webp","Une cloison temporaire traverse une zone d’exposition.");
    private static final Scene VUE_CUISINE=new Scene("terrain/cuisine.webp","Un dégagement blanc est visible au-dessus d’une machine de cuisine.");
    private static final Scene VUE_RETOUR=new Scene("terrain/retour.webp","Une visiteuse désigne l’entrée en parlant à un agent.");
    private static final Scene VUE_CONCERT=new Scene("terrain/concert.webp","Des tentes et des barrières délimitent un passage devant la scène.");
    private static final Scene VUE_CHOC=new Scene("terrain/choc.webp","Un chariot élévateur se trouve près d’une protection métallique déformée.");
    private static final Scene VUE_CLES=new Scene("terrain/cles.webp","Deux trousseaux similaires sont posés sur un plan.");
    private static final Scene VUE_CINEMA=new Scene("terrain/cinema.webp","Une salle de cinéma et son allée en gradins.");
    private static final Scene VUE_QUAI=new Scene("terrain/quai.webp","Des piétons circulent dans une cour où stationnent des camions.");
    private static final Scene VUE_DEBRIEF=new Scene("terrain/debrief.webp","Deux responsables examinent le plan après un exercice.");
    private static final Scene VUE_MUSEE=new Scene("terrain/musee.webp","Un agent échange avec des visiteurs munis d’audioguides.");
    private static final Scene VUE_HALL=new Scene("terrain/hall.webp","Une porte tournante et une porte battante donnent sur le même hall.");

    private static final Scene VUE_PAROI=new Scene("terrain/paroi.webp","Faisceau de câbles dans une ouverture de cloison.");
    private static final Scene VUE_GUIRLANDE=new Scene("terrain/guirlande.webp","Une guirlande passe devant le panneau lumineux.");
    private static final Scene VUE_FLASH=new Scene("terrain/flash.webp","Décorations devant un diffuseur lumineux.");
    private static final Scene VUE_PINCE=new Scene("terrain/pince.webp","Câble coincé sous le pied d’une armoire.");
    private static final Scene VUE_DECLENCHEUR=new Scene("terrain/declencheur.webp","Déclencheur manuel dont la façade est fissurée.");
    private static final Scene VUE_PEINTURE=new Scene("terrain/peinture.webp","Traces de peinture sur une tête de sprinkleur.");
    private static final Scene VUE_ACCES=new Scene("terrain/acces.webp","Fourgonnette sur une voie utilisée par les secours.");
    private static final Scene VUE_PALETTES=new Scene("terrain/palettes.webp","Palettes entreposées devant une double porte.");
    static final class Case {
        final Scene scene;
        final int level,correct;
        final String title,prompt,explanation;
        final String[] choices;
        Case(Scene scene,int level,String title,String prompt,String[] choices,int correct,String explanation){
            this.scene=scene;this.level=level;this.title=title;this.prompt=prompt;this.choices=choices;this.correct=correct;this.explanation=explanation;
        }
    }
    private static final Case[] ORIGINAL={
        new Case(VUE_135,1,"Alarme incendie au PC","Le SSI signale une alarme dans une zone identifiée. Quel réflexe privilégier ?",new String[]{"Effacer le signal pour retrouver l'écran normal","Identifier la zone et appliquer la procédure d'alarme du site sans retarder les mesures de protection","Attendre une seconde alarme"},1,"Un signal doit être traité selon les consignes. La levée de doute ne doit pas retarder une alerte ou une mise en sécurité nécessaire."),
        new Case(VUE_CALE,1,"Porte coupe-feu bloquée","En ronde, une cale maintient une porte coupe-feu ouverte.",new String[]{"Laisser la cale pour faciliter le passage","Modifier le ferme-porte","Rétablir si possible la fermeture sans danger, signaler et tracer l'anomalie"},2,"Le compartimentage dépend de la fermeture des portes prévues à cet effet. Ne pas modifier le dispositif."),
        new Case(VUE_ISSUE,1,"Dégagement encombré","Des cartons réduisent le passage vers une issue.",new String[]{"Signaler et faire dégager le passage selon les consignes","Attendre la prochaine ronde","Déplacer les cartons devant une autre issue"},0,"Les cheminements d'évacuation doivent rester utilisables. Ne pas déplacer le risque vers un autre dégagement."),
        new Case(VUE_ETAGE,1,"Fumée dans un local","Une fumée dense s'échappe d'un local fermé.",new String[]{"Entrer seul pour identifier le matériel","Donner l'alerte, se maintenir en sécurité et appliquer les consignes","Ouvrir toutes les fenêtres sans avis"},1,"Ne pas pénétrer dans une atmosphère dangereuse. La protection des personnes et l'alerte priment."),
        new Case(VUE_MEUBLE,1,"Extincteur inaccessible","Un meuble masque un extincteur.",new String[]{"Considérer que l'extincteur est utilisable","Le déplacer vers un local technique","Faire libérer son accès et signaler l'écart"},2,"Un moyen de secours doit être repérable et accessible à l'emplacement prévu."),
        new Case(VUE_132,1,"Personne bloquée en ascenseur","Une personne appelle depuis une cabine immobilisée, sans signe de danger immédiat.",new String[]{"Localiser, rassurer et solliciter les intervenants compétents selon les consignes","Forcer les portes palières","Couper au hasard les alimentations"},0,"Ne pas improviser un dégagement. Recueillir l'état de la personne et adapter l'alerte en cas d'urgence."),
        new Case(VUE_127,1,"Défaut BAES","Un bloc d'éclairage de sécurité présente un voyant inhabituel.",new String[]{"Débrancher le bloc","Relever la localisation et le signal, transmettre selon la procédure","Déclarer le bloc conforme sans contrôle"},1,"Interpréter les indications selon le matériel et faire traiter le défaut par les personnes habilitées."),
        new Case(VUE_146,1,"Accueil des secours","Les secours arrivent à l'entrée du bâtiment.",new String[]{"Les laisser rechercher seuls la zone","Leur donner des hypothèses non vérifiées comme des certitudes","Transmettre les faits connus, les accès et les risques identifiés"},2,"Une transmission factuelle facilite l'intervention ; distinguer ce qui est confirmé de ce qui reste inconnu."),
        new Case(VUE_131,1,"Anomalie en ronde","Un bruit inhabituel provient d'un local électrique.",new String[]{"Rester à distance adaptée, signaler et consigner les faits","Démonter le tableau","Ignorer si aucun voyant ne s'allume"},0,"Ne pas réaliser d'opérations électriques hors compétence et autorisation. Faire remonter l'anomalie."),
        new Case(VUE_ESCALIER,1,"Personne en difficulté pendant une évacuation","Une personne ne peut pas emprunter seule le cheminement prévu.",new String[]{"L'abandonner sans signalement","Appliquer les dispositions d'évacuation adaptées du site et transmettre sa localisation","Improviser un portage dangereux"},1,"L'assistance doit respecter les dispositions du bâtiment, les capacités des intervenants et la situation réelle."),
        new Case(VUE_141,2,"Prise de poste","Le chef d'équipe reçoit une information incomplète sur un défaut SSI.",new String[]{"Clôturer l'événement","Supposer que la maintenance a réglé le problème","Clarifier l'état, les actions engagées et les mesures compensatoires prévues"},2,"Une relève fiable précise les anomalies en cours, les responsabilités et les suites attendues."),
        new Case(VUE_211,2,"Répartition des missions","Plusieurs tâches sont nécessaires pendant un événement.",new String[]{"Attribuer des missions claires selon les compétences, confirmer leur réception et suivre les retours","Donner les mêmes missions à tout le monde","Quitter le PC sans organiser la continuité"},0,"Le chef d'équipe coordonne, priorise et vérifie l'exécution sans compromettre la sécurité."),
        new Case(VUE_135,2,"Défaut persistant du SSI","Un défaut technique réapparaît après un acquittement.",new String[]{"Multiplier les réarmements","Conserver la traçabilité, informer les responsables et appliquer les dispositions prévues","Mettre hors service toute l'installation de sa propre initiative"},1,"Un acquittement ne constitue pas une réparation. Les mesures et interventions dépendent des consignes et autorisations."),
        new Case(VUE_219,2,"Travaux par point chaud","Une entreprise annonce un travail générant des étincelles, mais les documents requis par le site sont absents.",new String[]{"Autoriser oralement sans vérification","Demander à un agent de signer à la place du responsable","Faire suspendre l'engagement des travaux selon les procédures et faire vérifier les autorisations"},2,"Vérifier la prévention, les autorisations et les responsabilités avant le démarrage des travaux à risque."),
        new Case(VUE_152,2,"Messages contradictoires","Deux agents donnent des informations différentes sur une zone.",new String[]{"Distinguer les faits des hypothèses, faire préciser si possible sans exposer les agents ni retarder l'alerte","Retenir automatiquement le premier message","Effacer les deux comptes rendus"},0,"Une situation incertaine exige une information structurée et une conduite prudente, sans retarder les mesures nécessaires."),
        new Case(VUE_213,2,"Formation de l'équipe","Un agent ne distingue pas acquittement sonore et réarmement.",new String[]{"Lui faire manipuler une installation en service sans encadrement","Préparer une explication, une démonstration autorisée ou simulée et vérifier les acquis","Se limiter à lui reprocher son erreur"},1,"Une séquence pédagogique associe objectif, démonstration et évaluation ; les exercices sur le SSI doivent être maîtrisés."),
        new Case(VUE_142,2,"Main courante","Un incident est terminé et un compte rendu doit être rédigé.",new String[]{"Inscrire uniquement « RAS »","Inventer des horaires manquants","Tracer horaires connus, faits, actions, interlocuteurs et suites"},2,"Une trace professionnelle est factuelle et chronologique. Les informations inconnues restent identifiées comme telles."),
        new Case(VUE_211,2,"Gestion d'une absence","Un agent ne peut pas assurer sa mission prévue.",new String[]{"Évaluer la couverture des missions, alerter la hiérarchie et organiser les mesures autorisées","Masquer l'absence","Affecter un agent non formé à toute tâche technique"},0,"La continuité du service se prépare dans le cadre des effectifs, compétences et consignes applicables."),
        new Case(VUE_DEBRIEF,2,"Retour d'expérience","Après un exercice d'évacuation, plusieurs difficultés sont observées.",new String[]{"Chercher un coupable immédiatement","Comparer objectifs et faits, identifier les écarts et proposer des actions suivies","Supprimer les observations négatives"},1,"Un retour d'expérience utile porte sur les faits, les causes possibles et les améliorations concrètes."),
        new Case(VUE_242,2,"Passage de relais aux secours","Les secours prennent en charge une intervention.",new String[]{"Leur imposer les décisions opérationnelles","Cesser toute communication avec eux","Présenter les informations utiles et assurer les missions du site demandées et autorisées"},2,"La coordination respecte les compétences des secours publics et les missions du service de sécurité du site."),
        new Case(VUE_DECLENCHEUR,1,"Déclencheur manuel endommagé","Un déclencheur manuel présente une détérioration visible. Que faire ?",new String[]{"Le démonter pour contrôler ses contacts","Identifier l'emplacement, signaler le défaut et appliquer les consignes prévues","Le couvrir pour éviter une utilisation"},1,"Un équipement détérioré peut ne plus remplir sa fonction. Le contrôle technique relève des personnes compétentes."),
        new Case(VUE_147,1,"Signalement d'une odeur de brûlé","Un occupant signale une odeur de brûlé sans fumée visible.",new String[]{"Recueillir les faits et appliquer la procédure adaptée sans s'exposer","Attendre que la fumée soit visible","Déclarer le signalement sans intérêt"},0,"Un indice inhabituel mérite un traitement proportionné ; ne pas attendre une aggravation pour transmettre l'information."),
        new Case(VUE_PLAN,1,"Plan d'intervention illisible","Le plan à disposition des secours est devenu illisible.",new String[]{"Le redessiner de mémoire","Le retirer sans prévenir","Signaler le besoin de remplacement et vérifier la disponibilité d'un plan valide"},2,"La documentation opérationnelle doit être exploitable ; une version improvisée peut induire en erreur."),
        new Case(VUE_ACCES,1,"Accès pompiers encombré","Un véhicule gêne un accès destiné aux secours.",new String[]{"Signaler et faire traiter l'obstacle selon les consignes","Déplacer le véhicule soi-même sans autorisation","Reporter systématiquement au lendemain"},0,"La disponibilité des accès facilite les interventions. Agir dans le cadre des pouvoirs et consignes applicables."),
        new Case(VUE_145,1,"Équipement de secours utilisé","Un extincteur a été utilisé lors d'un incident terminé.",new String[]{"Le remettre en place comme s'il était opérationnel","Identifier le matériel, signaler l'utilisation et demander la remise en disponibilité prévue","Le tester en le vidant complètement"},1,"Un appareil utilisé nécessite une prise en charge appropriée ; il ne faut pas présumer qu'il est encore disponible."),
        new Case(VUE_221,1,"Détection et nettoyage","Une entreprise propose de masquer un détecteur pendant un nettoyage poussiéreux.",new String[]{"Accepter sans informer le PC","Déconnecter tous les détecteurs","Faire vérifier la procédure et les autorisations avant toute neutralisation"},2,"Les modifications de disponibilité d'une fonction incendie doivent être encadrées et tracées."),
        new Case(VUE_212,1,"Consigne inconnue","Un agent découvre un équipement inhabituel lors de sa ronde.",new String[]{"Consulter les consignes et demander une explication au responsable","Essayer les commandes au hasard","Considérer l'équipement inutile"},0,"Reconnaître les limites de ses connaissances et s'appuyer sur la documentation et les personnes compétentes."),
        new Case(VUE_MALAISE,1,"Personne intoxiquée par des fumées","Une personne se plaint d'un malaise après une exposition à des fumées.",new String[]{"La laisser repartir sans signalement","La protéger sans s'exposer, solliciter les secours adaptés et suivre leurs indications","Lui demander de retourner dans le local"},1,"Une exposition aux fumées peut être grave. La sécurité de la victime et du sauveteur prime."),
        new Case(VUE_RADIO,1,"Transmission radio incomplète","Un message radio ne permet pas de comprendre le lieu d'une anomalie.",new String[]{"Inventer la localisation","Clôturer le signalement","Faire répéter les informations essentielles et confirmer ce qui est compris"},2,"Un message clair permet une action adaptée et évite les erreurs de localisation."),
        new Case(VUE_142,1,"Fin de ronde","Une anomalie signalée pendant la ronde n'est pas encore résolue.",new String[]{"Tracer son état et transmettre les suites attendues","La considérer réglée parce que la ronde est terminée","Supprimer le signalement"},0,"Le suivi d'une anomalie est distinct de la fin de la ronde."),
        new Case(VUE_241,2,"Priorisation au PC","Deux signalements arrivent : un défaut administratif et une fumée visible.",new String[]{"Traiter uniquement l'ordre d'arrivée","Prioriser la protection et l'alerte liées à la fumée, puis organiser le suivi des autres tâches","Attendre la fin du poste"},1,"La gravité et l'urgence orientent les priorités, dans le respect des consignes."),
        new Case(VUE_143,2,"Exercice non annoncé au PC","Une personne présente un événement comme un exercice sans confirmation officielle.",new String[]{"Ignorer l'alarme","Désactiver les équipements","Traiter le signal selon les consignes tant que la nature de l'exercice n'est pas confirmée"},2,"Une annonce non vérifiée ne suffit pas à écarter un événement réel."),
        new Case(VUE_218,2,"Mesures compensatoires","Une indisponibilité technique impose des mesures temporaires prévues par les responsables.",new String[]{"Vérifier leur mise en œuvre, leurs limites, leur suivi et l'information des agents","Déclarer l'installation réparée","Les improviser sans transmission"},0,"Les mesures temporaires doivent être encadrées et ne sont pas une réparation."),
        new Case(VUE_214,2,"Consignes contradictoires","Un agent reçoit deux consignes incompatibles lors d'une opération non urgente.",new String[]{"Choisir la plus facile","Clarifier la consigne auprès du responsable compétent et tracer la décision","Appliquer les deux simultanément"},1,"Les responsabilités et les consignes doivent être clarifiées avant une opération ambiguë ; la protection urgente ne doit pas être retardée."),
        new Case(VUE_212,2,"Accueil d'un nouvel agent","Un nouvel agent arrive sur un site qu'il ne connaît pas.",new String[]{"Le laisser seul découvrir les accès techniques","L'affecter sans information","Organiser l'accueil, la présentation des risques, consignes et limites de mission"},2,"La connaissance du site complète les qualifications professionnelles."),
        new Case(VUE_RADIO,2,"Panne de communication","Un moyen radio habituel est indisponible.",new String[]{"Appliquer les moyens alternatifs prévus, confirmer leur fonctionnement et informer l'équipe","Supposer que tous les messages passent","Abandonner toute coordination"},0,"La continuité des communications se prépare et se vérifie."),
        new Case(VUE_215,2,"Évaluation pédagogique","Après un cours, les stagiaires reproduisent mal une notion essentielle.",new String[]{"Valider les acquis automatiquement","Reformuler, proposer un exercice adapté et réévaluer la compréhension","Changer de sujet immédiatement"},1,"L'évaluation permet d'ajuster l'enseignement et de vérifier les acquis."),
        new Case(VUE_142,2,"Registre et justificatifs","Un document de contrôle est annoncé comme disponible, mais personne ne le retrouve.",new String[]{"Inscrire une date inventée","Présumer la conformité","Identifier le document manquant et demander sa récupération auprès du responsable"},2,"La traçabilité exige des justificatifs réels et des informations fiables."),
        new Case(VUE_141,2,"Gestion de la fatigue","Un agent signale une fatigue importante qui compromet sa vigilance.",new String[]{"Évaluer le risque, informer le responsable et organiser une solution conforme","Lui confier seul une mission plus exigeante","Ignorer le signalement"},0,"La vigilance et l'aptitude à tenir les missions font partie de la sécurité du service."),
        new Case(VUE_218,2,"Clôture après incident","Les secours ont terminé leur action, mais un équipement reste signalé en défaut.",new String[]{"Déclarer le retour à la normale complet","Vérifier les conditions de reprise, transmettre les défauts persistants et suivre les procédures","Effacer tous les messages"},1,"La fin de l'intervention n'implique pas que toutes les installations soient de nouveau disponibles."),
        new Case(VUE_135,1,"Voyant de position incohérent","Le tableau indique une commande exécutée mais le retour de position est en défaut.",new String[]{"Relever les deux indications et appliquer la procédure de signalement","Valider la fonction sur la seule commande","Effacer le défaut sans transmission"},0,"L'ordre et le retour d'état sont deux informations distinctes."),
        new Case(VUE_NUIT,1,"Signal de perte secteur","Un équipement SSI indique une perte d'alimentation normale.",new String[]{"Débrancher sa source de secours","Identifier le matériel concerné et transmettre le défaut","Conclure que toute détection est arrêtée"},1,"La perte secteur ne prouve pas l'arrêt complet ; la disponibilité doit être appréciée selon le matériel."),
        new Case(VUE_217,1,"Libellé de zone ambigu","Le nom affiché au tableau diffère de celui figurant sur un plan.",new String[]{"Choisir arbitrairement un étage","Modifier l'adresse du détecteur","Transmettre les deux libellés et vérifier le repérage sans retarder les mesures urgentes"},2,"Le repérage doit s'appuyer sur les documents fiables."),
        new Case(VUE_FLASH,1,"Signal lumineux masqué","Une décoration gêne la visibilité d'un diffuseur lumineux.",new String[]{"Signaler l'obstacle et faire traiter l'écart","Déplacer le diffuseur sans autorisation","Considérer le signal sonore suffisant partout"},0,"Les conditions de perception prévues doivent être préservées."),
        new Case(VUE_CAPOT,1,"Capot de chantier oublié","Un détecteur paraît encore couvert après la fin des travaux.",new String[]{"Considérer la zone automatiquement protégée","Signaler l'écart et faire vérifier la remise en service selon la procédure","Déposer le détecteur entier"},1,"Un capot peut compromettre la détection ; les actions techniques sont encadrées."),
        new Case(VUE_135,1,"Voyant de report figé","Un tableau déporté ne semble plus actualiser ses indications.",new String[]{"Supposer qu'aucun événement n'existe","Redémarrer tous les équipements électriques","Consulter la source d'information prévue et transmettre la panne"},2,"Un report indisponible ne prouve pas l'absence d'incident."),
        new Case(VUE_CABLE,1,"Câble technique détérioré","Une gaine de câble est visiblement endommagée.",new String[]{"Éviter le contact et signaler précisément la localisation","Tester les conducteurs à la main","Recouvrir la gaine avec du ruban sans autorisation"},0,"La recherche et la réparation électriques relèvent des personnes compétentes."),
        new Case(VUE_126,1,"Ouvrant de désenfumage obstrué","Un dépôt de matériel gêne un ouvrant prévu pour le désenfumage.",new String[]{"Actionner l'ouvrant sans autorisation","Faire traiter l'obstacle conformément aux consignes","Remplacer l'ouvrant par une fenêtre quelconque"},1,"Les organes et leurs dégagements font partie de la conception du système."),
        new Case(VUE_GRILLE,1,"Grille d'amenée d'air obturée","Une affiche couvre une grille identifiée comme amenée d'air de sécurité.",new String[]{"Augmenter soi-même la vitesse des ventilateurs","Boucher une autre grille pour équilibrer","Signaler et faire rétablir les conditions prévues"},2,"L'équilibre des flux dépend de la conception ; ne pas improviser de modification."),
        new Case(VUE_222,1,"Vantail qui ne se ferme pas","Une porte résistant au feu revient mais reste entrouverte.",new String[]{"Identifier l'obstacle apparent et signaler le défaut de fermeture","Déclarer la porte conforme parce qu'elle a bougé","Modifier la tension du ferme-porte sans autorisation"},0,"Le mouvement du vantail ne prouve pas sa fermeture effective."),
        new Case(VUE_JOINT,1,"Joint de porte dégradé","Une détérioration est visible sur le joint d'une porte de séparation.",new String[]{"Arracher les parties restantes","Faire examiner l'écart par le responsable compétent","Remplacer le joint par une mousse ordinaire"},1,"La performance dépend de l'ensemble installé et des caractéristiques prévues."),
        new Case(VUE_PAROI,1,"Traversée de paroi ouverte","Des travaux ont laissé un passage non traité autour d'un conduit.",new String[]{"Le reboucher avec n'importe quel matériau","Présumer qu'un plafond masque suffisamment l'ouverture","Signaler l'écart au responsable des travaux et de la sécurité"},2,"La continuité de la séparation doit être assurée selon les prescriptions applicables."),
        new Case(VUE_145,1,"Extincteur sans scellé","Le scellé d'un appareil est absent lors d'une ronde.",new String[]{"Identifier l'appareil et demander le contrôle prévu","Poser un scellé improvisé","Déclencher l'appareil pour vérifier son fonctionnement"},0,"Un contrôle visuel ne remplace pas l'appréciation technique du mainteneur."),
        new Case(VUE_CADRAN,1,"Manomètre inhabituel","L'indication de pression d'un extincteur semble hors de la plage repérée.",new String[]{"Ajouter de la pression soi-même","Signaler le matériel pour vérification","Secouer l'appareil jusqu'à ce que l'aiguille change"},1,"Ne pas modifier un appareil sous pression hors compétence."),
        new Case(VUE_RIA,1,"RIA présentant une fuite","De l'eau apparaît sous un RIA.",new String[]{"Démonter le raccord","Fermer une vanne générale sans autorisation","Identifier le RIA et faire traiter la fuite selon les consignes"},2,"Une fuite peut affecter la disponibilité ; la réparation exige les compétences adaptées."),
        new Case(VUE_PEINTURE,1,"Tête sprinkler peinte","Un dépôt de peinture recouvre partiellement une tête.",new String[]{"Signaler la tête concernée pour examen spécialisé","Gratter la peinture avec un outil","Déclencher la tête pour essayer le réseau"},0,"Une contamination peut affecter les caractéristiques du dispositif."),
        new Case(VUE_223,1,"Vanne à l'état inhabituel","Une indication de position de vanne incendie paraît différente de celle attendue.",new String[]{"Changer la position sans connaître le réseau","Relever l'indication et alerter selon la procédure","Conclure que toute l'installation est hors service"},1,"La position doit être interprétée selon le dossier et vérifiée par les personnes autorisées."),
        new Case(VUE_134,1,"Repérage de colonne effacé","Le marquage d'une prise de colonne est devenu illisible.",new String[]{"Inventer le numéro de colonne","Déposer la prise pour lire son origine","Signaler le besoin de rétablir l'identification"},2,"Un repérage fiable facilite l'intervention des secours."),
        new Case(VUE_GUIRLANDE,1,"Éclairage de sortie masqué","Une banderole masque la signalisation d'une sortie.",new String[]{"Faire libérer la visibilité du repère selon les consignes","Ajouter une flèche vers une autre sortie non vérifiée","Attendre uniquement un contrôle réglementaire"},0,"La signalisation doit rester perceptible dans les conditions d'exploitation prévues."),
        new Case(VUE_144,1,"Parcours de ronde inaccessible","Une zone est fermée par un chantier autorisé.",new String[]{"Cocher la ronde comme entièrement contrôlée","Tracer le point non contrôlé et son motif puis transmettre","Franchir la protection du chantier"},1,"La traçabilité doit distinguer contrôle réalisé et contrôle impossible."),
        new Case(VUE_PINCE,1,"Câble d'appareil pincé","Un câble électrique est coincé sous un mobilier lourd.",new String[]{"Le tirer brutalement","Le tester en touchant une partie dénudée","Signaler le risque sans manipuler un câble potentiellement endommagé"},2,"Une contrainte mécanique peut dégrader l'isolant."),
        new Case(VUE_CHARGEUR,1,"Chargeur présentant un échauffement","Un chargeur est anormalement chaud et son boîtier paraît déformé.",new String[]{"Éviter l'exposition et appliquer les consignes de signalement et de protection","Le couvrir pour isoler la chaleur","Le remettre en charge pour confirmer le défaut"},0,"Un échauffement inhabituel peut signaler une défaillance ; ne pas provoquer de nouvel essai."),
        new Case(VUE_BIDONS,1,"Produits sans étiquette","Des contenants non identifiés sont entreposés dans un local.",new String[]{"Les mélanger pour libérer de l'espace","Faire identifier les produits par les personnes compétentes","Les reconnaître par inhalation"},1,"L'identification et les documents de sécurité guident les mesures adaptées."),
        new Case(VUE_RADIATEUR,1,"Dépôt près d'un appareil chauffant","Des matériaux combustibles sont stockés près d'une source de chaleur.",new String[]{"Les rapprocher pour gagner de la place","Présumer que l'absence de flamme élimine le risque","Signaler et faire respecter les conditions de stockage prévues"},2,"La chaleur peut provoquer une dégradation ou une inflammation."),
        new Case(VUE_FUMEE,1,"Fumée sans flamme visible","Un témoin décrit un dégagement de fumée sans flammes visibles.",new String[]{"Traiter le signalement selon les consignes sans s'exposer","Attendre obligatoirement une flamme","Entrer seul dans la fumée pour vérifier"},0,"Une combustion peut produire des fumées sans flamme apparente."),
        new Case(VUE_PALETTES,1,"Sortie utilisée comme stockage","Des palettes gênent une issue qui sert peu en temps normal.",new String[]{"Accepter le dépôt tant que le public est absent","Faire traiter l'encombrement de l'issue","Condamner l'issue de sa propre initiative"},1,"La disponibilité des dégagements dépend des dispositions prévues, pas de leur fréquentation habituelle."),
        new Case(VUE_217,1,"Plan et terrain différents","Un cloisonnement récent n'apparaît pas sur le plan de sécurité.",new String[]{"Dessiner un nouvel itinéraire de secours non validé","Effacer la partie du plan devenue inexacte","Transmettre la discordance et demander un document actualisé"},2,"Les documents de sécurité doivent rester fiables et exploitables."),
        new Case(VUE_RADIO,1,"Appel avec localisation imprécise","Un interlocuteur signale une anomalie dans un bâtiment comportant plusieurs ailes.",new String[]{"Faire préciser le lieu et transmettre les informations disponibles sans retarder une alerte urgente","Inventer l'aile concernée","Classer l'appel sans suite"},0,"La localisation et la qualification des faits facilitent le traitement."),
        new Case(VUE_147,1,"Témoin rapportant une information indirecte","Un occupant dit avoir entendu parler d'un incident sans l'avoir observé.",new String[]{"Le présenter comme un constat personnel","Transmettre le signalement comme non confirmé et suivre les consignes","Ignorer systématiquement tout témoignage indirect"},1,"La source et le niveau de confirmation doivent rester explicites."),
        new Case(VUE_125,1,"Anomalie corrigée par un tiers","Un collègue indique qu'un obstacle a été retiré mais le contrôle n'a pas encore été effectué.",new String[]{"Déclarer avoir constaté personnellement la correction","Supprimer l'historique de l'anomalie","Tracer l'information et la vérification restant à faire"},2,"Une action annoncée et une vérification réalisée sont distinctes."),
        new Case(VUE_HORLOGES,2,"Deux horloges techniques divergentes","Les heures du SSI et du journal du PC diffèrent de plusieurs minutes.",new String[]{"Noter le décalage et distinguer les horodatages avant de reconstituer les faits","Modifier rétroactivement les heures sans trace","Choisir systématiquement l'heure la plus ancienne"},0,"La chronologie doit conserver l'origine et la fiabilité des données."),
        new Case(VUE_135,2,"Défaut de surveillance d'un organe","Un retour d'état est indisponible alors que la commande reste affichée.",new String[]{"Confirmer la position sans vérification","Identifier la fonction affectée et appliquer le suivi et les mesures autorisées","Neutraliser la fonction pour supprimer le message"},1,"L'information manquante doit être distinguée d'un état physique confirmé."),
        new Case(VUE_218,2,"Maintenance avec réserves","Un technicien termine son intervention avec une réserve écrite.",new String[]{"Clôturer tous les défauts au motif que le technicien est parti","Effacer le rapport","Identifier le périmètre réellement rétabli et transmettre la réserve"},2,"Les réserves déterminent les suites à organiser."),
        new Case(VUE_215,2,"Fin de mode essai","Un exercice technique vient de se terminer.",new String[]{"Faire confirmer le retour à l'état prévu selon la procédure autorisée","Présumer le retour en veille sans information","Réinitialiser tous les organes sans distinction"},0,"Un état d'essai peut modifier le traitement des signaux."),
        new Case(VUE_143,2,"Informations de report indisponibles","Le tableau déporté ne communique plus avec le système principal.",new String[]{"Supprimer les rondes prévues","Organiser l'accès aux informations fiables et le suivi de la panne","Déclarer le SSI entièrement opérationnel sans vérification"},1,"La continuité de surveillance doit tenir compte des informations réellement disponibles."),
        new Case(VUE_219,2,"Dossier de travaux incomplet","Une entreprise demande de commencer une opération à risque sans un justificatif requis.",new String[]{"Signer le document manquant à sa place","Lancer les travaux et contrôler les pièces après","Faire vérifier les autorisations et conditions avant le démarrage"},2,"Les responsabilités et mesures de prévention doivent être établies avant l'opération."),
        new Case(VUE_CHAISES,2,"Modification d'un cheminement","Un aménagement de salle modifie la circulation habituelle du public.",new String[]{"Faire vérifier la configuration autorisée et informer l'équipe des dispositions retenues","Valider le changement sur la seule demande commerciale","Déplacer les panneaux vers une issue non vérifiée"},0,"L'exploitation doit respecter les dispositions de sécurité applicables."),
        new Case(VUE_122,2,"Affluence exceptionnelle","Une manifestation augmente la fréquentation d'un établissement.",new String[]{"Se fonder uniquement sur l'effectif de la veille","Consulter les dispositions validées et organiser les missions correspondantes","Fixer soi-même un effectif réglementaire sans dossier"},1,"La configuration et les effectifs réels influencent les conditions d'exploitation."),
        new Case(VUE_144,2,"Accès secours temporairement modifié","Un chantier empêche l'utilisation de l'accès habituel.",new String[]{"Promettre un nouvel accès non contrôlé","Conserver uniquement le plan ancien","Faire vérifier les dispositions alternatives autorisées et diffuser l'information"},2,"Les accès réellement disponibles doivent être identifiés et communiqués."),
        new Case(VUE_141,2,"Plusieurs exploitants concernés","Une anomalie touche un équipement partagé entre deux exploitations.",new String[]{"Identifier les responsabilités et interlocuteurs prévus et coordonner le signalement","Attribuer toute responsabilité au premier agent présent","Attendre que chaque exploitant signale séparément l'événement"},0,"La coordination repose sur des responsabilités identifiées."),
        new Case(VUE_DEBRIEF,2,"Document d'intervention obsolète","Deux versions différentes d'un plan circulent au PC.",new String[]{"Fusionner les deux plans sans contrôle","Identifier la version validée et organiser le retrait des documents périmés","Conserver les versions sans distinction"},1,"La maîtrise documentaire évite des indications contradictoires."),
        new Case(VUE_241,2,"Appel interrompu en cours de qualification","Une communication cesse avant que toutes les précisions soient recueillies.",new String[]{"Attendre obligatoirement un rappel avant toute action","Inventer les précisions manquantes","Traiter les faits disponibles selon leur urgence et tenter de compléter sans retarder les mesures nécessaires"},2,"L'incertitude ne doit pas retarder une protection ou une alerte nécessaire."),
        new Case(VUE_143,2,"Deux signalements possiblement liés","Deux appels décrivent des manifestations différentes dans des zones proches.",new String[]{"Rapprocher les informations en conservant les faits distincts et les incertitudes","Déduire immédiatement une cause unique","Effacer le deuxième appel"},0,"La corrélation des événements n'est pas une preuve de cause."),
        new Case(VUE_RADIO,2,"Mission sans retour radio","Un agent engagé sur une mission autorisée n'a pas confirmé la réception du message.",new String[]{"Considérer la mission accomplie","Vérifier la communication et appliquer les dispositions prévues sans l'exposer davantage","Envoyer tous les agents sans coordination"},1,"La réception et l'exécution d'une mission doivent être suivies."),
        new Case(VUE_241,2,"Changement de priorité","Un événement urgent survient pendant une tâche administrative.",new String[]{"Poursuivre la tâche administrative jusqu'à la fin","Abandonner toute traçabilité","Réorganiser les missions et identifier la tâche suspendue à reprendre"},2,"La priorité à la sécurité s'accompagne d'une gestion des tâches interrompues."),
        new Case(VUE_RASSEMBLEMENT,2,"Bilan d'évacuation partiel","Un agent confirme uniquement l'état de son secteur.",new String[]{"Présenter la confirmation comme limitée à ce secteur et suivre les autres informations","Déclarer le bâtiment entièrement évacué","Refuser de transmettre toute information partielle"},0,"Le bilan doit distinguer les zones confirmées et celles qui ne le sont pas."),
        new Case(VUE_RETOUR,2,"Reprise d'exploitation annoncée","Une personne demande la réouverture d'un secteur après un incident.",new String[]{"Autoriser immédiatement sur simple demande","Faire vérifier les conditions et décisions de reprise par les responsables compétents","Supposer que la fin de l'alarme vaut autorisation"},1,"La fin du signal ne garantit pas la possibilité de reprendre l'exploitation."),
        new Case(VUE_144,2,"Point de ronde non contrôlé répété","Plusieurs vacations signalent le même point inaccessible.",new String[]{"Exiger de cocher le point malgré l'inaccessibilité","Supprimer le point du registre sans validation","Analyser l'écart récurrent et organiser son traitement avec les responsables"},2,"Un écart récurrent appelle un suivi, pas une déclaration fictive."),
        new Case(VUE_212,2,"Affectation à un équipement inconnu","Un agent qualifié n'a jamais utilisé le matériel spécifique du site.",new String[]{"Vérifier sa formation au matériel et organiser un encadrement adapté","Assimiler qualification et connaissance de tout matériel","Lui demander de tester les commandes seul"},0,"La compétence générale doit être complétée par la connaissance de l'installation."),
        new Case(VUE_217,2,"Équipe recevant une nouvelle consigne","Une consigne modifie les modalités d'un contrôle quotidien.",new String[]{"Se limiter à archiver le document","Diffuser la version applicable et vérifier sa compréhension","Laisser chaque agent choisir sa version"},1,"Une consigne doit être identifiable et comprise."),
        new Case(VUE_232,2,"Observation de commission à suivre","Une observation a été transmise au responsable mais aucune suite n'est confirmée.",new String[]{"Clôturer sur la seule transmission","Modifier le contenu de l'observation","Suivre les actions et échéances relevant du service sans présumer la résolution"},2,"Le suivi distingue signalement, traitement et clôture vérifiée."),
        new Case(VUE_HORLOGES,2,"Rapport avec une heure incertaine","Un agent se souvient du fait mais pas de l'heure exacte.",new String[]{"Mentionner l'incertitude et rechercher les éléments disponibles","Inventer une heure précise","Supprimer le fait"},0,"La précision du compte rendu ne doit pas être obtenue par invention."),
        new Case(VUE_213,2,"Erreur lors d'une démonstration","Un stagiaire réalise une manipulation incorrecte sur un matériel simulé.",new String[]{"Valider pour ne pas décourager","Interrompre si nécessaire puis expliquer l'écart et faire réessayer en sécurité","Laisser reproduire l'erreur sans explication"},1,"La remédiation doit viser une compétence observable."),
        new Case(VUE_124,2,"Préparation d'une séance sur les DAS","Les stagiaires confondent commande et état d'un organe.",new String[]{"Faire mémoriser uniquement l'acronyme","Évaluer un autre sujet","Fixer un objectif observable puis utiliser un exemple et vérifier la distinction"},2,"L'objectif et l'évaluation doivent correspondre à la difficulté identifiée."),
        new Case(VUE_215,2,"Question mal comprise","Une question d'évaluation contient un mot mal compris par le groupe.",new String[]{"Reformuler sans donner la réponse en conservant l'objectif","Communiquer directement la bonne réponse","Modifier le barème après chaque réponse"},0,"La reformulation peut lever un obstacle de langage sans changer la compétence testée."),
        new Case(VUE_213,2,"Support pédagogique trop dense","Le groupe ne parvient pas à suivre un schéma chargé de détails.",new String[]{"Ajouter davantage de texte sur chaque élément","Simplifier la présentation et conserver les relations essentielles","Supprimer toute explication"},1,"Un support lisible favorise la compréhension sans sacrifier la justesse."),
        new Case(VUE_211,2,"Temps de formation réduit","Une séance commence en retard et ne peut couvrir toutes les activités prévues.",new String[]{"Déclarer tous les objectifs acquis","Supprimer toute évaluation","Prioriser les objectifs essentiels et organiser la reprise des points non traités"},2,"La gestion du temps ne doit pas masquer les acquis non vérifiés."),
        new Case(VUE_143,2,"Exercice perturbé par un événement réel","Un signal réel survient pendant un exercice pédagogique.",new String[]{"Interrompre la simulation et appliquer les consignes de traitement de l'événement réel","Terminer le scénario avant de traiter le signal","Considérer tout signal comme simulé"},0,"La sécurité réelle prime sur l'entraînement."),
        new Case(VUE_214,2,"Désaccord lors d'une relève","Deux agents contestent la répartition des tâches.",new String[]{"Choisir selon les préférences personnelles","Clarifier les faits et les missions, puis rechercher une solution conforme","Ignorer l'effet sur la continuité du service"},1,"Un désaccord se traite à partir des exigences du service et des faits."),
        new Case(VUE_215,2,"Évaluation après plusieurs semaines","Un agent avait réussi un exercice mais ne restitue plus la notion.",new String[]{"Considérer l'ancien résultat définitif","Exclure toute révision","Identifier le besoin de révision et proposer une nouvelle évaluation adaptée"},2,"La mémorisation se consolide par une pratique et une vérification espacées.")
    };

    static final class Duo {
        final String title;
        final Case agent,chief;
        Duo(String title,Case agent,Case chief){this.title=title;this.agent=agent;this.chief=chief;}
    }
    private static final Duo[] ORIGINAL_DUOS={
        new Duo("Salle de conférence",
            new Case(VUE_CHAISES,1,"Les places de dernière minute","À cinq minutes de l’ouverture, trois sièges ont été ajoutés dans le passage central. Quel écart signalez-vous ?",
                new String[]{"Les chaises ne sont pas de la même couleur", "L’allée prévue pour circuler est occupée par des sièges", "La scène paraît trop éloignée du dernier rang"},1,
                "Le point à relever est la réduction du passage. Précisez l’allée concernée et faites rétablir la disposition prévue selon les consignes."),
            new Case(VUE_CHAISES,2,"Contrôle avant ouverture","L’organisateur assure que les sièges supplémentaires viennent d’être retirés. Quel retour demandez-vous à l’agent ?",
                new String[]{"Le nombre de billets déjà vendus pour la prochaine séance", "Le nom de la personne qui a apporté les chaises", "La confirmation sur place de l’allée libre et de la disposition prévue"},2,
                "Le contrôle porte sur l’état réel du passage avant l’accueil du public. Une promesse de retrait ne suffit pas.")),
        new Duo("Étage d’hôtel",
            new Case(VUE_LINGE,1,"Livraison à l’étage","Un chariot est immobilisé devant la double porte du troisième étage. Quel message est le plus utile au PC ?",
                new String[]{"Chariot certainement abandonné par le personnel de nuit", "Défaillance du mécanisme de la double porte", "Troisième étage, chariot devant la double porte, passage gêné"},2,
                "Décrivez le lieu et l’obstacle constaté. Ni l’auteur ni une panne de porte ne sont établis."),
            new Case(VUE_LINGE,2,"Obstacle récurrent à l’hôtel","Le même problème revient à chaque livraison de linge. Comment agir sur la cause ?",
                new String[]{"Convenir avec l’hôtel d’un emplacement adapté et contrôler les prochaines livraisons", "Faire retirer le chariot cette fois sans revoir l’organisation", "Interdire toutes les livraisons sans concertation avec l’hôtel"},0,
                "Une solution durable tient compte du circuit du linge et du maintien des passages libres. Vérifiez son efficacité avec l’équipe.")),
        new Duo("Accueil accessible",
            new Case(VUE_ECRIT,1,"Message à un visiteur malentendant","Un visiteur vous indique qu’il ne perçoit pas l’annonce et préfère lire. Comment lui transmettre la consigne sans perdre de temps ?",
                new String[]{"Utiliser un message écrit bref et vérifier sa compréhension", "Répéter l’annonce plus fort en restant derrière lui", "Attendre une personne de son entourage avant tout échange"},0,
                "Utilisez un moyen de communication accessible à la personne, en cohérence avec la consigne du site."),
            new Case(VUE_ECRIT,2,"Consigne accessible en exercice","Lors du débriefing, une visiteuse explique qu’elle n’a pas compris le message oral. Comment évaluer la correction ?",
                new String[]{"Vérifier uniquement le niveau sonore de l’annonce", "Tester le support visuel prévu et faire reformuler le message", "Compter les supports imprimés sans les tester"},1,
                "Un support est utile si ses destinataires comprennent l’action attendue. La reformulation permet de l’observer.")),
        new Duo("Point de rassemblement",
            new Case(VUE_RASSEMBLEMENT,1,"Un nom manque à l’appel","Un salarié inscrit sur la liste ne répond pas. On ignore s’il était présent aujourd’hui. Que transmettez-vous ?",
                new String[]{"Personne restée avec certitude dans le bureau", "Nom non pointé au rassemblement, présence initiale à confirmer", "Personne absente du site depuis ce matin"},1,
                "Une absence au pointage n’établit pas la localisation. Signalez immédiatement l’incertitude selon l’organisation du site."),
            new Case(VUE_RASSEMBLEMENT,2,"Deux listes de présence","Un prestataire apparaît à la fois sur la liste des visiteurs et sur celle de son entreprise. Que faites-vous du comptage ?",
                new String[]{"Additionner les deux listes pour produire un total immédiat", "Écarter tous les prestataires du bilan du rassemblement", "Recouper l’identité et les deux pointages en signalant l’incertitude"},2,
                "Le doublon peut fausser le bilan. Gardez une trace des écarts et actualisez les informations transmises.")),
        new Duo("Fuite dans le hall",
            new Case(VUE_FUITE,1,"Sol glissant près de l’accueil","De l’eau tombe du plafond au milieu du passage. Quelle première action relève de votre mission ?",
                new String[]{"Monter sur le comptoir pour examiner le faux plafond", "Laisser le public traverser pendant la recherche du responsable", "Éloigner le public de la zone à risque et prévenir le PC"},2,
                "Protégez les passants sans vous exposer. Décrivez la zone touchée et sollicitez le service compétent."),
            new Case(VUE_FUITE,2,"Passage à réévaluer","Le service de nettoyage a séché le sol mais la fuite se poursuit. Quel point reste à suivre ?",
                new String[]{"Le risque de nouvelle accumulation et le maintien d’un passage sûr", "Uniquement l’heure du dernier passage de la machine", "La réouverture automatique dès que le sol paraît sec"},0,
                "Le nettoyage a retiré l’eau présente. Tant que la cause persiste, il faut réévaluer la protection du public avec les services concernés.")),
        new Duo("Bagagerie temporaire",
            new Case(VUE_BAGAGES,1,"Bagages au pied de la rampe","Un groupe dépose ses valises sur l’approche de la rampe. Un visiteur en fauteuil arrive. Que faites-vous ?",
                new String[]{"Faire libérer l’approche et proposer l’aide adaptée prévue sur place", "Demander au visiteur de patienter jusqu’au départ du groupe", "Faire porter le fauteuil par des visiteurs sans préparation"},0,
                "L’accès doit rester utilisable. Tenez compte de la demande de la personne et des dispositions du site."),
            new Case(VUE_BAGAGES,2,"Arrivées de groupes","Plusieurs groupes arrivent en même temps et le hall se remplit de bagages. Quelle organisation proposez-vous à l’accueil ?",
                new String[]{"Réserver le pied de la rampe pour les séjours courts", "Prévoir une zone de dépôt hors cheminements et en contrôler l’usage", "Repousser le contrôle des circulations à la fin de journée"},1,
                "Un emplacement défini et surveillé réduit les dépôts gênants, en particulier lors des arrivées simultanées.")),
        new Duo("Réserve logistique",
            new Case(VUE_STOCKAGE,1,"Stockage en hauteur","Le dernier niveau du rayonnage a été rehaussé sous des sprinkleurs. Quel renseignement faut-il transmettre ?",
                new String[]{"Une hauteur réglementaire estimée à partir de la photo", "La travée concernée et le changement de hauteur observé", "Une panne certaine de toute l’installation d’extinction"},1,
                "Le changement mérite une vérification par une personne compétente. Une vue en perspective ne permet pas de mesurer un écart."),
            new Case(VUE_STOCKAGE,2,"Nouvelle configuration des rayonnages","L’exploitant souhaite reproduire cette configuration dans toute la réserve. Quelle vérification demander ?",
                new String[]{"Retenir la même hauteur dans chaque réserve quel que soit le matériel", "Se limiter à l’avis du livreur sur la stabilité des cartons", "Comparer le projet aux prescriptions de l’installation avec le spécialiste compétent"},2,
                "La configuration du stockage et les caractéristiques de la protection doivent être examinées ensemble avant validation.")),
        new Duo("Stationnement sur le quai",
            new Case(VUE_HYDRANT,1,"Livraison près d’un poteau","Un camion gêne l’accès au poteau d’incendie. Quelle précision aide le PC à faire intervenir le bon interlocuteur ?",
                new String[]{"La capacité supposée du réseau d’eau du quartier", "La durée habituelle des tournées du transporteur", "Le repère du poteau, le quai et le véhicule concerné"},2,
                "Décrivez l’obstacle et sa localisation. Faites rétablir l’accès selon les consignes, sans vous exposer à la circulation."),
            new Case(VUE_HYDRANT,2,"Accès à vérifier après départ","Le chauffeur annonce son départ. Quel élément permet de clôturer le signalement ?",
                new String[]{"Un contrôle du dégagement effectif de l’accès avec retour au PC", "La seule confirmation que le camion a quitté le quai", "L’heure prévue du départ sur le bon de livraison"},0,
                "Un autre obstacle peut subsister. Vérifiez le résultat attendu avant de le consigner.")),
        new Duo("Salon professionnel",
            new Case(VUE_STAND,1,"Visibilité depuis le stand","Un panneau était bien visible avant le montage. Depuis le fond du stand, la cloison gêne sa lecture. Que rapportez-vous ?",
                new String[]{"Le point de vue concerné et le masque créé par la cloison", "L’absence de signalisation dans l’ensemble du salon", "La conformité du panneau depuis le seul couloir principal"},0,
                "La visibilité dépend de l’endroit où se trouve le public. Décrivez l’écart à partir de la zone concernée."),
            new Case(VUE_STAND,2,"Réception d’un stand","L’exposant propose de déplacer sa cloison. Quelle vérification demandez-vous après intervention ?",
                new String[]{"Prendre uniquement une photo face au panneau", "Parcourir les trajets concernés et contrôler la visibilité depuis les stands", "Accepter le déplacement sur la seule foi du nouveau plan"},1,
                "Un contrôle du parcours permet de voir si la modification a résolu le problème sans en créer un autre.")),
        new Duo("Cuisine collective",
            new Case(VUE_CUISINE,1,"Origine du dégagement blanc","Une alarme survient en cuisine. Un témoin parle de vapeur au-dessus du lave-vaisselle. Quelle transmission est rigoureuse ?",
                new String[]{"Fausse alarme confirmée par la couleur du dégagement", "Alarme en cuisine, vapeur évoquée par un témoin, origine à vérifier", "Incendie certain du moteur du lave-vaisselle"},1,
                "Distinguez le signal reçu du commentaire du témoin. La couleur d’un dégagement ne prouve pas sa cause. Appliquez les consignes d’alarme sans délai."),
            new Case(VUE_CUISINE,2,"Signalements au même horaire","Le personnel dit que cela arrive souvent au lavage. Comment traiter une nouvelle alarme ?",
                new String[]{"Classer chaque signal de cet horaire comme incident de lavage", "Attendre le prochain cycle pour comparer les deux signaux", "Appliquer les consignes dès le signal et faire étudier ensuite la récurrence"},2,
                "L’historique sert à l’analyse technique ultérieure. Il ne justifie pas de négliger une nouvelle alarme.")),
        new Duo("Demande de retour",
            new Case(VUE_RETOUR,1,"Objet oublié après évacuation","Une visiteuse veut rentrer chercher son sac. La réintégration n’a pas été autorisée. Que lui dites-vous ?",
                new String[]{"De rejoindre son bureau en passant par une autre entrée", "De revenir seulement si elle peut faire vite", "De rester au lieu prévu et de signaler sa demande au personnel"},2,
                "Expliquez la consigne de non-retour et transmettez toute demande urgente au responsable."),
            new Case(VUE_RETOUR,2,"Deux entrées à coordonner","Des personnes attendent devant deux entrées. L’une des équipes a entendu une rumeur de réouverture. Que faites-vous ?",
                new String[]{"Faire confirmer la décision compétente et diffuser la même consigne aux deux équipes", "Demander à chaque entrée de fixer son propre horaire", "Autoriser le premier groupe pour tester le retour"},0,
                "Une information commune et vérifiée évite des instructions incompatibles. Contrôlez sa bonne réception aux deux accès.")),
        new Duo("Deux ailes similaires",
            new Case(VUE_ACCUEIL,1,"Aile mal identifiée","Un appelant dit « au fond à gauche ». Il est face à l’accueil et vous êtes derrière le comptoir. Quel repère demandez-vous ?",
                new String[]{"Le nom du service et le numéro visible sur la porte", "Une nouvelle indication gauche ou droite sans autre précision", "La couleur du sol commun aux deux couloirs"},0,
                "Un repère fixe évite l’inversion liée au sens d’observation. Reformulez la localisation obtenue."),
            new Case(VUE_ACCUEIL,2,"Noms de locaux en doublon","Deux ailes possèdent une salle 12. Quel format de transmission proposez-vous pour les exercices suivants ?",
                new String[]{"Numéro seul, complété si un agent se trompe de porte", "Bâtiment, niveau, aile et numéro, avec confirmation par le destinataire", "Nom du dernier occupant connu de la salle"},1,
                "Des repères partagés et une reformulation permettent de repérer une confusion avant la fin de la transmission.")),
        new Duo("Installation extérieure",
            new Case(VUE_CONCERT,1,"Barrières déplacées","Le passage extérieur validé lors du repérage a été réduit par des barrières. Que signalez-vous avant l’arrivée du public ?",
                new String[]{"Un nombre maximal de visiteurs estimé à vue", "L’emplacement du rétrécissement et la modification depuis le repérage", "Une situation inchangée puisque la scène est au même endroit"},1,
                "Un changement du cheminement est à transmettre même si les installations principales n’ont pas bougé."),
            new Case(VUE_CONCERT,2,"Dernières modifications du montage","Plusieurs prestataires interviennent encore sur le passage prévu. Comment organiser le contrôle final ?",
                new String[]{"Utiliser la photo du site prise avant la livraison des barrières", "Laisser chaque prestataire valider uniquement sa propre zone", "Désigner un responsable du contrôle après montage et demander un retour avant accueil"},2,
                "Les interfaces entre les installations peuvent modifier le parcours global. Une vérification coordonnée évite les angles morts.")),
        new Duo("Choc dans un entrepôt",
            new Case(VUE_CHOC,1,"Protection métallique heurtée","Un cariste signale un choc à proximité d’une canalisation. Il n’y a pas d’eau visible. Quel constat notez-vous ?",
                new String[]{"Canalisation intacte puisque le sol est sec", "Rupture du réseau confirmée par la seule déformation", "Protection déformée après choc signalé, état de la canalisation à vérifier"},2,
                "Distinguez ce que vous voyez de ce que vous rapporte le cariste. L’absence de fuite visible ne suffit pas à conclure."),
            new Case(VUE_CHOC,2,"Suite d’un incident de manutention","Le secteur a été protégé et le technicien est attendu. Quel suivi organisez-vous ?",
                new String[]{"Faire évaluer les conséquences et suivre les dispositions prévues jusqu’au retour technique", "Clore le dossier dès le départ du chariot", "Déclarer le réseau réparé dès la prise de rendez-vous"},0,
                "La protection de la zone et le diagnostic de l’installation sont deux sujets distincts. Tracez la conclusion du contrôle.")),
        new Duo("Trousseaux au PC",
            new Case(VUE_CLES,1,"Deux trousseaux sans repère","Pendant l’inventaire au PC, deux trousseaux se ressemblent et leur étiquette manque. Que faites-vous ?",
                new String[]{"Signaler l’écart et vérifier avec le référent selon l’inventaire du site", "Attribuer chaque trousseau en fonction de sa taille", "Modifier l’inventaire d’après un souvenir non vérifié"},0,
                "L’identification doit être fiable et conforme aux règles de gestion du site. Une ressemblance ne suffit pas."),
            new Case(VUE_CLES,2,"Suivi de l’inventaire","Le référent a identifié les deux trousseaux. Quelle suite prévient une nouvelle confusion à la relève ?",
                new String[]{"Compter les clés sans vérifier leurs références", "Faire rétablir le repérage prévu et contrôler la concordance avec le registre", "S’en remettre à la mémoire de l’équipe présente"},1,
                "Un repérage cohérent et vérifié permet à l’équipe suivante de reprendre le matériel sans ambiguïté.")),
        new Duo("Fin de séance",
            new Case(VUE_CINEMA,1,"Dernier rang du cinéma","En fin de séance normale, le dernier rang n’a pas pu être vérifié. Quelle formulation retenez-vous ?",
                new String[]{"Salle entièrement vide selon la fréquentation annoncée", "Salle contrôlée sauf le dernier rang, vérification à compléter", "Une personne est certainement restée au dernier rang"},1,
                "Préciser la limite du contrôle évite de certifier un résultat qui n’a pas été observé."),
            new Case(VUE_CINEMA,2,"Relève entre deux séances","Une seconde équipe arrive alors qu’un rang reste à contrôler. Quelle consigne est la plus précise ?",
                new String[]{"Dire que la salle est presque vérifiée sans désigner de responsable", "Noter le contrôle complet pour éviter un doublon de ronde", "Attribuer le contrôle du rang repéré et demander un retour avant clôture"},2,
                "La tâche restante doit avoir un périmètre, un destinataire et un retour attendu.")),
        new Duo("Circulation sur le quai",
            new Case(VUE_QUAI,1,"Débouché sur une cour active","Le groupe d’exercice arrive au bord d’une voie de livraison où un camion manœuvre. Quelle priorité retenez-vous ?",
                new String[]{"Faire traverser rapidement avant la fin de la manœuvre", "Se placer derrière le camion pour le guider sans coordination", "Maintenir le groupe hors de la trajectoire et alerter l’encadrement de l’exercice"},2,
                "L’exercice ne doit pas exposer les participants à un danger réel. Signalez le conflit de circulation et suivez le parcours sûr prévu."),
            new Case(VUE_QUAI,2,"Coordination avec les livraisons","L’exercice a révélé un croisement entre un flux de piétons et les livraisons. Que préparer pour le prochain essai ?",
                new String[]{"Coordonner les flux avec la logistique et vérifier le trajet sur place", "Réduire le compte rendu au seul temps de sortie", "Conserver le trajet en supposant qu’aucun camion ne se présentera"},0,
                "La préparation doit tenir compte de l’activité réelle du site et de ses interactions avec l’exercice.")),
        new Duo("Retour d’exercice",
            new Case(VUE_DEBRIEF,1,"Observation ou interprétation","Pendant l’exercice, six personnes se sont arrêtées à une intersection. Quel élément peut figurer comme fait observé ?",
                new String[]{"Six personnes se sont arrêtées au croisement du hall", "Les six personnes n’avaient pas lu les consignes", "Le groupe a délibérément refusé d’avancer"},0,
                "L’arrêt est observable. La cause doit être recherchée auprès des participants avant d’être affirmée."),
            new Case(VUE_DEBRIEF,2,"Action corrective mesurable","Après ce constat, quelle action permettra de vérifier une amélioration ?",
                new String[]{"Changer simultanément tous les parcours sans indicateur", "Prévoir un observateur au même croisement et comparer les hésitations après correction", "Demander uniquement si le nouvel affichage paraît plus joli"},1,
                "Un lieu, une mesure comparable et un responsable permettent de suivre l’effet de la correction.")),
        new Duo("Visite du musée",
            new Case(VUE_MUSEE,1,"Groupe avec audioguides","Lors d’une sensibilisation, des visiteurs continuent d’écouter leur audioguide. Comment vérifier que le groupe vous suit ?",
                new String[]{"Terminer l’explication sans interrompre les audioguides", "Obtenir son attention puis faire montrer le cheminement présenté", "Considérer que le guide traduira plus tard le message"},1,
                "Un geste de restitution permet de vérifier la compréhension malgré le bruit ou la langue."),
            new Case(VUE_MUSEE,2,"Briefing multilingue","Le musée reçoit plusieurs groupes de langues différentes. Quel dispositif pédagogique tester avec les guides ?",
                new String[]{"Un exposé plus long dans une seule langue", "Une seule vérification auprès du premier guide arrivé", "Des indications visuelles adaptées et une restitution pratique par chaque groupe"},2,
                "La restitution par groupe aide à repérer les incompréhensions et à ajuster le support.")),
        new Duo("Hall à portes multiples",
            new Case(VUE_HALL,1,"Repérage dans le hall","En visite de formation, deux portes voisines donnent dehors. Comment identifier le cheminement prévu sur ce site ?",
                new String[]{"Choisir la porte la plus large sur l’image", "Suivre systématiquement la porte utilisée à l’arrivée", "Comparer la signalisation, les consignes et le parcours avec le formateur"},2,
                "L’aspect des portes ne suffit pas pour déterminer le cheminement retenu sur ce site."),
            new Case(VUE_HALL,2,"Vérifier un repérage","Un nouvel agent désigne une porte uniquement parce qu’il l’utilise chaque matin. Comment vérifier son acquis ?",
                new String[]{"Lui faire expliquer le parcours prévu et ses repères sur place", "Valider la réponse sur la seule base de son ancienneté", "Lui demander uniquement le nombre de portes du hall"},0,
                "L’évaluation porte sur le raisonnement et la capacité à retrouver le cheminement prévu, au-delà d’une habitude.")),
    };
    static final Duo[] TRANSMISSIONS={
        new Duo("Relève de nuit",
            new Case(VUE_HORLOGES,1,"Deux heures pour un appel","La main courante affiche 22 h 14. Le collègue qui vous appelle annonce 22 h 11 pour le même événement. Comment rédiger la première ligne ?",
                new String[]{"22 h 11 au PC, horaire confirmé par les deux agents", "22 h 14 au PC, 22 h 11 annoncées par le collègue", "22 h 12, moyenne arrondie des deux indications"},1,
                "Indiquez la source de chaque heure. Vous pourrez rapprocher les chronologies sans inventer un horaire commun."),
            new Case(VUE_HORLOGES,2,"Le décalage du poste","Après vérification, l’horloge du collègue retarde de trois minutes. Comment compléter le compte rendu déjà transmis ?",
                new String[]{"Remplacer chaque heure du rapport par l’heure de rédaction", "Appliquer trois minutes à tous les postes de l’établissement", "Ajouter un complément daté avec l’écart vérifié et les deux repères"},2,
                "Le décalage observé concerne une horloge précise. Le complément garde la trace des indications initiales et explique la correction.")),
        new Duo("Plan du hall nord",
            new Case(VUE_PLAN,1,"La bonne référence","Deux plans sont affichés au rez-de-chaussée. La protection du plan H2 est rayée au niveau de la légende. Quel message distingue les deux exemplaires ?",
                new String[]{"Les deux plans du rez-de-chaussée sont à remplacer", "La dernière mise à jour du plan H2 est fausse", "Hall nord, RDC, plan H2, légende difficile à lire"},2,
                "Le repère H2 identifie le support. Le défaut de lisibilité constaté ne renseigne pas sur la date du contenu."),
            new Case(VUE_PLAN,2,"Le bon de remplacement","Le prestataire envoie une photo du plan H1 et annonce la fin de son intervention. Quel point reste à vérifier ?",
                new String[]{"Le repère et la lisibilité du plan H2 sur place", "Le nombre de photos que le prestataire peut envoyer", "Le nom de la personne qui a pris la photo de H1"},0,
                "La preuve concerne un autre exemplaire. Demandez un retour sur le repère du signalement initial avant de clore le suivi.")),
        new Duo("Transmission au portail",
            new Case(VUE_ACCES,1,"Une immatriculation mal entendue","Votre collègue demande où se trouve la fourgonnette. Vous êtes au portail Est, côté cour. Vous avez mal entendu sa plaque à la radio. Que répondez-vous ?",
                new String[]{"Portail Est, côté cour, fourgonnette, plaque à confirmer", "Portail Ouest, plaque identique à celle de la livraison précédente", "Portail Est, conducteur habituel reconnu par mon collègue"},0,
                "Transmettez le repère utile et distinguez ce que vous voyez de ce qui reste à confirmer."),
            new Case(VUE_ACCES,2,"Reformuler une localisation","L’agent répète « portail Ouest » alors que le message indique le portail Est. Quelle réponse corrige la confusion ?",
                new String[]{"Bien reçu. Je rappellerai si le véhicule change de place.", "Rectificatif, portail Est côté cour. Répétez le lieu reçu.", "Il s’agit du portail habituel. Je vous laisse choisir."},1,
                "Une correction explicite suivie d’une reformulation permet de repérer un second malentendu.")),
        new Duo("Deux livraisons successives",
            new Case(VUE_PALETTES,1,"Une photo de la veille","À 8 h 10, vous constatez des palettes devant la porte P4. Le livreur montre une photo prise hier où le passage est libre. Quelle observation transmettre ?",
                new String[]{"Passage libre à 8 h 10 selon la photo du livreur", "À 8 h 10, palettes devant P4, passage encombré", "Palettes en place sans interruption depuis hier"},1,
                "Rattachez chaque observation à son heure. La photo de la veille ne décrit pas la situation actuelle."),
            new Case(VUE_PALETTES,2,"Deux passages au même endroit","Le passage a été vérifié libre à 8 h 20. Un autre dépôt est signalé à 10 h. Comment retracer les faits ?",
                new String[]{"Inscrire un seul dépôt continu de 8 h 10 à 10 h", "Conserver seulement le contrôle favorable de 8 h 20", "Distinguer les deux dépôts et le contrôle intermédiaire"},2,
                "La chronologie fait apparaître une récurrence. Elle aide à étudier l’organisation des livraisons avec les équipes concernées.")),
        new Duo("Réaménagement de bureaux",
            new Case(VUE_MEUBLE,1,"Un meuble déplacé","Dans la salle B12, une armoire masque en partie un extincteur. Vous ignorez qui a modifié l’aménagement. Quel libellé retenir ?",
                new String[]{"B12, extincteur retiré par le service mobilier", "B12, extincteur inutilisable depuis le déménagement", "B12, armoire devant l’extincteur, visibilité réduite"},2,
                "Le constat précise le local, l’objet et l’effet visible. L’identité du responsable et l’état de fonctionnement restent inconnus."),
            new Case(VUE_MEUBLE,2,"Un retour trop vague","L’équipe mobilier écrit « nécessaire fait ». Quel retour précis demandez-vous pour B12 ?",
                new String[]{"Confirmation sur place de la visibilité et de l’accès à l’extincteur", "Confirmation que la commande de mobilier est soldée", "Confirmation du nombre total de meubles dans la pièce"},0,
                "La réponse doit porter sur le problème constaté. Une tâche administrative terminée ne suffit pas à décrire la situation sur place.")),
        new Duo("Décoration du hall",
            new Case(VUE_GUIRLANDE,1,"Des points de vue différents","Depuis le hall, vous voyez le panneau. Depuis la file d’attente, une décoration en masque une partie. Comment rendre compte de cet écart ?",
                new String[]{"Préciser le trajet et le point depuis lequel le panneau est masqué", "Indiquer que le panneau est visible depuis tout le hall", "Attribuer la gêne à un défaut d’alimentation du panneau"},0,
                "Deux personnes peuvent faire des observations différentes. Le point de vue aide à reproduire le constat."),
            new Case(VUE_GUIRLANDE,2,"Le contrôle après modification","Après déplacement des décorations, quelle vérification reproduit le problème signalé par la file d’attente ?",
                new String[]{"Observer le panneau en se plaçant uniquement dessous", "Reprendre le trajet depuis la file puis décrire la visibilité du panneau", "Vérifier le nombre de décorations en réserve"},1,
                "Revenez au point d’observation initial pour rendre les constats avant et après comparables.")),
        new Duo("Suivi de travaux",
            new Case(VUE_PAROI,1,"Le local voisin","Une ouverture est visible autour de câbles entre les locaux A et B. Le bon de travaux indique uniquement le local C. Que précisez-vous au PC ?",
                new String[]{"Travaux du local C terminés dans tous les locaux", "Ouverture entre A et B, correspondance avec le bon à vérifier", "Ouverture conforme puisque des travaux sont déclarés"},1,
                "Distinguez le lieu observé du périmètre inscrit sur le bon. Le constat seul ne permet pas de juger la conformité."),
            new Case(VUE_PAROI,2,"Un dossier mal classé","Deux interventions portent la même date, l’une sur A et B, l’autre sur C. Quel élément demander pour rattacher le compte rendu au bon dossier ?",
                new String[]{"La date seule, commune aux deux interventions", "L’heure de réception du dernier courriel", "La référence de l’intervention et les locaux effectivement concernés"},2,
                "Associez la référence à une localisation précise. Un document envoyé le même jour peut concerner une autre intervention.")),
        new Duo("Relève entre deux équipes",
            new Case(VUE_JOINT,1,"Deux portes semblables","La porte du couloir sud porte le repère S17. Son joint est décollé en partie basse. Votre relève évoque S71. Que confirmez-vous ?",
                new String[]{"S71, porte hors service selon la relève", "Couloir sud, les deux portes présentent le même défaut", "Couloir sud, S17, joint décollé en partie basse"},2,
                "Le repère lu sur place et la nature du défaut permettent à la relève de retrouver le bon équipement."),
            new Case(VUE_JOINT,2,"Contrôle d’une inversion","Le rapport mentionne S17 dans le texte et S71 dans le titre. Comment traiter cette incohérence ?",
                new String[]{"Recouper le repère sur place et tracer la rectification", "Choisir le titre parce qu’il figure en premier", "Dupliquer la demande sur les deux portes sans vérification"},0,
                "Une référence inversée peut orienter le suivi vers le mauvais endroit. Identifiez la donnée vérifiée et conservez la correction.")),
        new Duo("Affichage temporaire",
            new Case(VUE_GRILLE,1,"Un avis sans date","Une affiche couvre une partie de la grille G3. L’avis imprimé ne porte aucune date. Que pouvez-vous affirmer ?",
                new String[]{"Au passage de 14 h, la grille G3 est partiellement couverte", "La grille G3 est couverte depuis trois jours", "L’affiche a été posée ce matin par le service accueil"},0,
                "L’heure de découverte est connue. Elle ne donne ni l’heure de pose ni l’identité de l’auteur."),
            new Case(VUE_GRILLE,2,"Un signalement en double","Deux agents signalent G3 à deux minutes d’intervalle. Aucun changement intermédiaire n’est connu. Comment organiser le suivi ?",
                new String[]{"Compter deux grilles affectées puisque deux agents appellent", "Rapprocher les deux constats sur G3 en conservant heures et sources", "Clore le premier signalement dès réception du second"},1,
                "Le rapprochement évite de gonfler le nombre d’équipements concernés tout en préservant les deux témoignages.")),
        new Duo("Écrit de fin de poste",
            new Case(VUE_CHARGEUR,1,"Une cause supposée","Pendant le débriefing, on vous demande de décrire la photo d’un chargeur marqué de brun. Aucun diagnostic technique n’est disponible. Quelle mention retenir ?",
                new String[]{"Court-circuit interne confirmé par la photographie", "Traces brunes visibles sur le boîtier, cause non établie", "Défaut de fabrication reconnu par le fournisseur"},1,
                "Une photographie permet de décrire l’aspect du boîtier. La cause technique demanderait d’autres éléments."),
            new Case(VUE_CHARGEUR,2,"Du témoignage au rapport","Un témoin rapporte une odeur à 16 h. Le constat photographique date de 16 h 20. Comment présenter les deux éléments ?",
                new String[]{"Dater la photo de 16 h selon les souvenirs du témoin", "Attribuer l’odeur au chargeur avec certitude", "Distinguer l’odeur rapportée à 16 h et la photo prise à 16 h 20"},2,
                "Le rapport distingue les sources et leurs horaires. Leur rapprochement ne prouve pas un lien de cause à effet.")),
    };
    static final Duo[] DUOS=allDuos();
    private static Duo[] allDuos(){
        List<Duo> pairs=new ArrayList<>();
        Collections.addAll(pairs,ORIGINAL_DUOS);
        Collections.addAll(pairs,TRANSMISSIONS);
        return pairs.toArray(new Duo[0]);
    }
    static final Case[] DATA=allCases();
    private static Case[] allCases(){
        List<Case> cases=new ArrayList<>();
        Collections.addAll(cases,ORIGINAL);
        for(Duo duo:DUOS){cases.add(duo.agent);cases.add(duo.chief);}
        return cases.toArray(new Case[0]);
    }
    static List<Case> pairedSeries(Duo selected,Random random){
        return pairedSeries(selected==null?DUOS:new Duo[]{selected},DUOS.length,random);
    }
    static List<Case> pairedSeries(Duo[] source,int limit,Random random){
        List<Duo> pairs=new ArrayList<>();
        Collections.addAll(pairs,source);
        Collections.shuffle(pairs,random);
        List<Case> cases=new ArrayList<>();
        for(Duo duo:pairs.subList(0,Math.min(limit,pairs.size()))){cases.add(duo.agent);cases.add(duo.chief);}
        return cases;
    }
    static List<Integer> answerOrder(Case item,Random random){
        List<Integer> indexes=new ArrayList<>();
        for(int i=0;i<item.choices.length;i++)indexes.add(i);
        Collections.shuffle(indexes,random);
        return indexes;
    }
    static List<Case> series(int level,int limit,Random random){
        if(level<0||level>2||limit<1||random==null)throw new IllegalArgumentException("Série invalide");
        List<Case> result=new ArrayList<>();
        for(Case c:DATA)if(level==0||c.level==level)result.add(c);
        Collections.shuffle(result,random);
        return new ArrayList<>(result.subList(0,Math.min(limit,result.size())));
    }
    // The last result is per title, independent of the scores of completed series.
    static final class Progress {
        private final java.util.Map<String,?> results;
        Progress(java.util.Map<String,?> results){this.results=results;}
        private int priority(Case c){
            Object last=results.get(c.title);
            return Boolean.FALSE.equals(last)?0:Boolean.TRUE.equals(last)?2:1;
        }
        int passed(int level){return count(level,2);}
        int remaining(int level){return count(level,1);}
        int missed(int level){return count(level,0);}
        private int count(int level,int priority){
            int count=0;
            for(Case c:DATA)if((level==0||level==c.level)&&priority(c)==priority)count++;
            return count;
        }
        List<Case> review(int level,Random random){
            List<Case> list=series(level,DATA.length,random);
            list.removeIf(c->priority(c)!=0);
            return list;
        }
        List<Case> practice(Random random){
            List<Case> list=new ArrayList<>();
            for(int level=1;level<=2;level++){
                List<Case> pool=series(level,DATA.length,random);
                // Stable sort preserves the random order within each priority.
                pool.sort(java.util.Comparator.comparingInt(this::priority));
                list.addAll(pool.subList(0,5));
            }
            Collections.shuffle(list,random);
            return list;
        }
        String status(Duo duo){
            if(priority(duo.agent)==0||priority(duo.chief)==0)return "À revoir";
            int n=(priority(duo.agent)==2?1:0)+(priority(duo.chief)==2?1:0);
            return n==2?"Duo réussi":n==1?"1 sur 2":"À découvrir";
        }
    }
    static final class Session {
        private final java.util.Map<Case,Integer> choices=new java.util.HashMap<>();
        final List<Case> cases;
        private int index,correct;
        private boolean answered;
        private final List<Case> mistakes=new ArrayList<>();
        Session(List<Case> cases){if(cases.isEmpty())throw new IllegalArgumentException("Série vide");this.cases=new ArrayList<>(cases);}
        int total(){return cases.size();}
        int position(){return index;}
        int correct(){return correct;}
        int answeredCount(){return index+(answered?1:0);}
        boolean answered(){return answered;}
        boolean finished(){return index==cases.size();}
        Case current(){if(finished())throw new IllegalStateException("Série terminée");return cases.get(index);}
        boolean answer(int choice){
            if(answered||finished())throw new IllegalStateException("Réponse déjà validée ou série terminée");
            if(choice<0||choice>=current().choices.length)throw new IllegalArgumentException("Choix invalide");
            choices.put(current(),choice);
            boolean ok=choice==current().correct;answered=true;if(ok)correct++;else mistakes.add(current());return ok;
        }
        void next(){if(!answered||finished())throw new IllegalStateException("Réponse requise");index++;answered=false;}
        List<Case> mistakes(){return new ArrayList<>(mistakes);}
        int totalFor(int level){int n=0;for(Case c:cases)if(c.level==level)n++;return n;}
        int correctFor(int level){int n=0;for(int i=0;i<answeredCount();i++){Case c=cases.get(i);if(c.level==level&&!mistakes.contains(c))n++;}return n;}
        int choiceFor(Case c){return choices.getOrDefault(c,-1);}
        // Store the exact order and validated choices, never a score supplied by storage.
        String snapshot(){
            StringBuilder out=new StringBuilder("v1");
            for(Case c:cases)out.append('\n').append(c.title).append('\t').append(choiceFor(c));
            return out.toString();
        }
        static Session restore(String value){
            if(value==null||value.length()>65536)return null;
            String[] lines=value.split("\n",-1);
            if(lines.length<2||lines.length>DATA.length+1||!"v1".equals(lines[0]))return null;
            java.util.Map<String,Case> bank=new java.util.HashMap<>();
            for(Case c:DATA)bank.put(c.title,c);
            List<Case> order=new ArrayList<>();
            List<Integer> picks=new ArrayList<>();
            for(int i=1;i<lines.length;i++){
                String[] parts=lines[i].split("\t",-1);
                if(parts.length!=2)return null;
                Case c=bank.remove(parts[0]);
                if(c==null)return null;
                order.add(c);
                if("-1".equals(parts[1]))continue;
                if(picks.size()!=i-1||!parts[1].matches("[012]"))return null;
                picks.add(Integer.parseInt(parts[1]));
            }
            Session session=new Session(order);
            for(int choice:picks){session.answer(choice);session.next();}
            return session;
        }
        double grade(){return 20.0*correct/total();}
    }
}
