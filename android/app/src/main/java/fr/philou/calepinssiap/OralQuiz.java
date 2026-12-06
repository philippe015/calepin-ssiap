package fr.philou.calepinssiap;
import java.util.*;
/** Entraînement à choix unique indépendant, fondé sur les questions Oral Academy. */
final class OralQuiz {
 static final int COUNT=300;
 static final String[][] WRONG={
{"Combustible, fumée, chaleur~Oxygène, azote, vapeur","Le comburant~L'énergie d'activation","L'azote de l'air~Le dioxyde de carbone","Elle augmente la température~Elle apporte du combustible","La séparation du combustible et des sources d'inflammation~La suppression de toute prévention"},
{"B~D","C~F","A~D","B~F","-"},
{"Conduction~Rayonnement","Convection~Rayonnement","Conduction~Convection","Des gaz froids sans matière enflammée~Des gouttelettes de condensation","Il empêche tout passage de chaleur~Il isole toujours les locaux"},
{"Elles améliorent la visibilité~Elles ne gênent que le confort","La lumière devient plus intense~L'oxygène devient visible","-","L'azote~L'argon","Elles facilitent le repérage~Elles sont uniquement un problème de propreté"},
{"La conservation du mobilier~La continuité commerciale","Stocker des combustibles près des sources chaudes~Ignorer les anomalies","La décoration intérieure~La ventilation de confort seule","Le thermostat~Le tableau des horaires","Le choix individuel de chaque agent~La couleur des façades"},
{"Accélérer le passage du feu~Remplacer toute alarme","Pour augmenter le stockage~Pour supprimer les sorties","Pour choisir la décoration~Pour fixer les horaires de travail","-","-"},
{"-","Équipement de régulation de pression~Établissement réservé au personnel","O~U","M~W","-"},
{"-","Plus de 28 m dans tous les cas~La hauteur de toiture supérieure à 50 m","Plus de 50 m dans tous les cas~Plus de 15 m dans tous les cas","Installation technique de gestion hydraulique~Immeuble temporaire de grande habitation","Au nombre de rondes~Au type de mobilier"},
{"-","La couleur des emballages seule~Le nom du responsable","Pour accélérer le feu~Pour supprimer les dégagements","Laisser la porte ainsi sans signalement~Retirer le dispositif de fermeture","-"},
{"Pour réserver le stationnement du personnel~Pour stocker du matériel","Le planning des agents~Le registre des congés","Il améliore les accès~Il garantit la disponibilité des engins","La couleur du portail uniquement~Le nom du fabricant uniquement","-"},
{"Éclairage, ventilation de confort, chauffage~Détection, extinction, surveillance uniquement","Refroidir tous les locaux en permanence~Remplacer les issues de secours","Automatique et manuel uniquement~Électrique et hydraulique","Fermeture de toutes les amenées d'air~Recyclage des fumées dans le local","Une pression identique partout~Une extraction dirigée vers le volume protégé"},
{"Un clapet coupe-feu fermé~Un extincteur portatif","La couleur des murs~Le nombre de luminaires","Pour empêcher tout mouvement d'air~Pour augmenter la concentration des fumées","-","-"},
{"Un détecteur optique~Un clapet fermé","L'eau des RIA~Le courant électrique","Un détecteur thermique~Un extincteur à poudre","-","Pour régler la température de confort~Pour choisir le type ERP"},
{"Pour créer un espace de stockage~Pour évacuer les fumées par toutes les portes","Extraction mécanique de la cage uniquement~Ouverture systématique de toutes les portes","-","Attirer les fumées dans l'escalier~Neutraliser les protections de la cage","-"},
{"Augmenter la densité des fumées~Chauffer les dégagements","Une toiture ouverte sans parois~Un escalier extérieur","Par extinction ou alarme~Par chauffage ou climatisation","-","-"},
{"-","Les deux détectent automatiquement le feu~Le ventilateur obture les traversées coupe-feu","Pour déterminer les congés~Pour fixer la catégorie ERP à lui seul","Une concordance normale des positions~Un signal d'éclairage ordinaire","-"},
{"Faciliter le passage des flammes~Augmenter le débit de ventilation","Le balisage~L'alerte téléphonique","Sur un extincteur mobile~Dans le tableau de planning","Le clapet donne l'alarme et le volet détecte~Les deux ont toujours exactement la même fonction","-"},
{"Cela garantit la fermeture automatique~Cela améliore l'isolement","Pour rendre la paroi plus perméable~Pour augmenter le transfert de chaleur","Un simple rideau décoratif~Une grille ouverte sans protection","-","-"},
{"-","Un classement de hauteur IGH~Un classement de capacité portante uniquement","La résistance mécanique~Le nombre de sorties","La durée d'alarme~La largeur des dégagements","-"},
{"Indice de propagation~Intensité lumineuse","Réaction au feu~Rayonnement thermique","Énergie d'activation~Évacuation","Une réaction au feu de 30 secondes~Une capacité portante seule pendant 30 minutes","-"},
{"-","Pour stocker les effets personnels~Pour supprimer les consignes","Une évacuation nécessairement plus rapide~Une amélioration de la visibilité","Remplacer le comptage par une estimation~Autoriser automatiquement la réintégration","-"},
{"-","-","Pour supprimer toute signalisation~Pour condamner les autres issues","La décoration uniquement~Les horaires du personnel uniquement","-"},
{"1,20 m~1,80 m","0,60 m~1,40 m","1,40 m~2,40 m","1,80 m~3,00 m","Parce que l'unité de passage vaut toujours 0,90 m~Parce que le mobilier est compté comme une issue"},
{"-","Pour décorer les locaux~Pour remplacer les consignes d'évacuation","-","La marque de la poignée uniquement~Le nombre de fenêtres du bâtiment","-"},
{"-","Contrôler seul tout le bâtiment~Assurer uniquement l'appel des secours","Entrer dans toute zone enfumée~Fixer les prescriptions réglementaires","Pour choisir la couleur du balisage~Pour établir une facture","Le dernier visiteur arrivé~Un fournisseur extérieur non désigné"},
{"Pour maintenir le chauffage~Pour éclairer uniquement les bureaux","Chauffage et ventilation~Détection et extinction","Uniquement pendant les rondes~Seulement quand les locaux sont fermés","Un fonctionnement normal garanti~Une information de congé","-"},
{"-","Bloc automatique d'extinction sonore~Balisage auxiliaire électrique standard","Bloc d'alarme et d'évacuation hydraulique~Boîtier autonome d'extraction haute","Il fonctionne sans aucune source d'énergie~Il dépend exclusivement de l'éclairage normal","-"},
{"Tous les patients peuvent courir seuls~Les étages sont toujours dépourvus de risques","Il s'effectue obligatoirement par l'escalier~Il mène nécessairement en toiture","Le stockage de véhicules~La vente de marchandises","Uniquement les visiteurs non désignés~Uniquement le personnel administratif extérieur","-"},
{"Un catalogue de décoration~Un planning de congés","Le parking extérieur~Le mobilier des bureaux","Pour y stocker les matériels~Pour supprimer les itinéraires d'évacuation","Uniquement le nom de l'agent~Uniquement la température extérieure","-"},
{"-","Équipement automatique de signalisation~Escalier auxiliaire de service","Entreposer les extincteurs~Remplacer toute organisation de secours","Pour y stocker les archives~Pour modifier le classement du bâtiment","-"},
{"-","Service de surveillance intérieure~Système de soufflage industriel","Les horaires et congés uniquement~Les données de facturation","Climatisation et chauffage de confort~Éclairage décoratif et téléphonie administrative","Tous les SSI ont un zonage identique~Les documents remplacent toute consigne"},
{"Trois~Sept","C~E","-","Le choix du fabricant seul~La préférence de l'agent","-"},
{"Équipement de compartimentage et de soufflage~Éclairage central de sécurité","Système de désenfumage intérieur~Service de direction incendie","Ouvrir les sorties mécaniquement dans tous les cas~Mesurer les congés des agents","Produire un jet d'eau~Extraire les fumées mécaniquement","-"},
{"-","Système de mesure et de surveillance intérieure~Service de maintenance des systèmes incendie","L'alerte téléphonique~L'éclairage de confort","Le compartimentage seul~Le contrôle d'accès administratif","Les deux signifient toujours exactement la même chose~Pour ignorer toute discordance"},
{"Contrôleur mécanique des sorties incendie~Centre médical de surveillance interne","Calculer les congés~Distribuer l'eau aux lances","Unité générale d'alimentation~Unité de gestion administrative","Pour déterminer le salaire de l'agent~Pour choisir la couleur du tableau","-"},
{"-","Détecteur autonome sonore~Dispositif d'alimentation secteur","Un téléphone administratif~Un extincteur portatif non commandé","La position imposée après déclenchement dans tous les cas~Une position de panne systématique","Pour établir les horaires de travail~Pour effacer les défauts sans contrôle"},
{"-","La pression de la colonne d'eau~Le niveau sonore des occupants","Le débit d'un RIA~La pression de l'air extérieur","Tous les locaux présentent exactement le même risque~Pour choisir le mobilier","-"},
{"-","Détecteur mécanique~Diffuseur mobile","Uniquement un technicien de maintenance~Uniquement un sapeur-pompier","Pour déterminer la classe de réaction au feu~Pour modifier l'effectif ERP","-"},
{"-","Un signal général destiné à tous les visiteurs~Un appel aux services de secours uniquement","Un signal de maintenance sans rapport avec le feu~Un appel téléphonique externe uniquement","Extinction automatique~Éclairage d'ambiance","-"},
{"-","Zone de désenfumage dans tous les cas~Zone de distribution d'eau","Zone de surveillance administrative~Zone de stockage","Zone d'accès véhicules~Zone d'attente uniquement","Pour établir le planning de vacances~Pour calculer le prix des extincteurs"},
{"L'alarme appelle les secours et l'alerte avertit uniquement les occupants~Les deux sont toujours synonymes","Un exutoire~Un déclencheur manuel","Un BAES~Un détecteur optique","La gestion des ventes~La maintenance de tous les matériels hors habilitation","-"},
{"-","La couleur du bâtiment~Le nombre de rondes à effectuer","Ils ont les mêmes usages dans tous les cas~Ils servent uniquement à détecter le feu","-","La valeur du mobilier~Le coût de l'extincteur"},
{"Pour déterminer le poids du bâtiment~Pour connaître le type ERP uniquement","L'augmentation de la température~La détection de fumée","Un apport d'oxygène~Une amélioration garantie de la respiration","Une amélioration garantie de la visibilité~Une augmentation de l'éclairage","Elle neutralise toujours instantanément l'huile~Elle supprime tout risque de projection"},
{"La poudre~Le dioxyde de carbone","Réseau intérieur d'alarme~Réserve incendie autonome","À détecter les fumées~À diffuser le signal d'alarme","Il doit toujours être entièrement déroulé pour laisser passer l'eau~Il transporte uniquement du gaz","-"},
{"Les visiteurs~Le personnel administratif","À déclencher les BAES~À extraire les fumées","À signaler l'évacuation~À alimenter les détecteurs","-","Pour y déposer du mobilier~Pour empêcher les secours de les utiliser"},
{"La colonne sèche est toujours pleine et celle en charge vide~La différence tient uniquement à la couleur","La canalisation est normalement vide~La canalisation contient uniquement de la poudre","Au service commercial~Aux visiteurs pour leur usage quotidien","Elle garantit que tout fonctionne normalement~Elle ne concerne que l'éclairage","-"},
{"-","Le signal d'alarme sonore seul~La lumière des BAES","La poudre~Le dioxyde de carbone","Pour bloquer la distribution d'eau~Pour augmenter le stockage au contact des têtes","-"},
{"-","Une autorisation systématique de réintégration~Un signal de fin de service","Pour déterminer le prix du matériel~Parce que tous les gaz sont respirables","Uniquement les horaires habituels~L'avis d'un visiteur non désigné","-"},
{"-","De gros blocs de glace~Un jet d'air sec sans eau","Augmenter la chaleur~Fournir du combustible","Tous les risques sont automatiquement couverts~Le fabricant n'a aucune limite d'emploi","-"},
{"Pour remplacer le SSI~Pour choisir les congés","À consigner seulement les heures de travail~À remplacer les plans du bâtiment","Pour rendre les accès indisponibles~Pour stocker les clés sans identification","Le catalogue des produits~Le plan de décoration","Pour rendre le compte rendu moins précis~Pour masquer les incertitudes"},
{"Un stagiaire non encadré~Un visiteur choisi au hasard","Pour éviter d'évaluer les acquis~Pour remplacer l'analyse des risques","Pour improviser des dispositifs non prévus~Pour supprimer l'encadrement","Seulement après l'exercice~Jamais en extérieur","Un visiteur sans formation~Toute personne sans compétence particulière"},
{"Continuer malgré le danger~Attendre dans la zone dangereuse","La couleur de la poignée seulement~La marque du téléphone de l'agent","Pour encourager tout usage sans restriction~Pour ignorer les risques","-","Par la seule présence au cours~Par la durée de service uniquement"},
{"-","L'eau convient toujours à tous les feux~L'eau ne peut présenter aucun risque électrique","Le robinet d'arrêt général du bâtiment~Le détecteur optique","Pour rendre la manipulation imprévisible~Pour supprimer les consignes","Continuer jusqu'à la fin du temps~Ignorer l'incident s'il ne gêne pas le groupe"},
{"Après la fin du cours uniquement~Uniquement à la demande d'un visiteur","Pour permettre à tous les passants d'entrer~Pour empêcher toute évacuation","À prolonger systématiquement la séance~À remplacer les moyens de secours","Pour éviter de signaler les anomalies~Pour remplacer la formation","-"},
{"-","Pour cacher les objectifs~Pour empêcher les agents de se préparer","Le fait est une opinion et le jugement une mesure objective~Les deux sont toujours identiques","Ignorer toute erreur~Changer l'objectif sans explication","Pour supprimer les constats~Pour éviter tout suivi"},
{"-","La sauvegarde du mobilier~La poursuite de l'activité commerciale","Pour retarder les décisions~Pour remplacer les secours","-","Seulement lorsque l'exercice est terminé~Jamais"},
{"-","Le nom du fabricant du tableau uniquement~Le nombre de jours de congés","-","-","Y entrer seul malgré le danger~Attendre sans transmettre les informations"},
{"Les occupants uniquement~Le service de paie","Un appel extérieur aux secours~Une commande d'éclairage de confort","Une sonnerie de fin de service~Une commande de climatisation","La seule couleur des murs~Le seul prénom de l'appelant","-"},
{"-","Uniquement les horaires de travail~Uniquement la marque des détecteurs","Pour masquer les accès~Pour remplacer le commandement des secours","Établir seul la tactique des pompiers~Fixer les prescriptions de construction","-"},
{"Par la seule durée de présence~Par l'ancienneté uniquement","Pour empêcher l'évaluation~Pour remplacer le cours","Pour compliquer volontairement le cours~Pour exclure les stagiaires","Obtenir seulement un oui ou un non~Éviter toute participation","Quitter la salle sans bilan~Remplacer la correction par une note arbitraire"}
 };
 static final class Item {
  final int id,subject;final String question,correct,explanation;final List<String> options;
  Item(int id,Random rng){
   if(id<0||id>=COUNT)throw new IllegalArgumentException("Question");
   this.id=id;subject=id/5;String[] q=OralAcademyPro.questions(subject)[id%5];question=q[0];explanation=q[1];
   String d=WRONG[subject][id%5];ArrayList<String> choices=new ArrayList<>();
   if(d.equals("-")){correct=explanation.toLowerCase(Locale.ROOT).startsWith("oui")?"Oui":"Non";choices.add("Oui");choices.add("Non");}
   else{correct=explanation;choices.add(correct);Collections.addAll(choices,d.split("~",-1));}
   Collections.shuffle(choices,rng);options=Collections.unmodifiableList(choices);
  }
  boolean isCorrect(String answer){return correct.equals(answer);}
 }
 static List<Integer> series(int subject,int limit,Set<String> only,Random rng){
  ArrayList<Integer> ids=new ArrayList<>();for(int i=0;i<COUNT;i++)if((subject<0||i/5==subject)&&(only==null||only.contains(""+i)))ids.add(i);
  Collections.shuffle(ids,rng);return new ArrayList<>(ids.subList(0,Math.min(ids.size(),Math.max(0,limit))));
 }
 static double score(int correct,int total){return total==0?0:20.0*correct/total;}
}
