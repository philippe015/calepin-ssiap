package fr.philou.calepinssiap;
import java.util.*;
final class OralExam {
 static final String[][] MULTI={
{"0","Quels éléments font partie du triangle du feu ?","Combustible~Comburant~Énergie d'activation","Fumée~Eau","La combustion nécessite les trois éléments du triangle."},
{"1","Quelles associations classe et combustible sont exactes ?","A : solides avec braises~B : liquides inflammables~F : huiles et graisses de cuisson","C : métaux~D : gaz","Les classes C et D correspondent respectivement aux gaz et aux métaux."},
{"2","Quels sont des modes de propagation thermique ?","Conduction~Convection~Rayonnement","Évacuation~Alerte","La chaleur peut aussi être propagée par projection de matières enflammées."},
{"3","Quels dangers peuvent présenter les fumées d'incendie ?","Toxicité~Chaleur~Opacité","Amélioration de la respiration~Visibilité garantie","Les fumées peuvent compromettre la mise en sécurité des occupants."},
{"4","Quels objectifs relèvent de la sécurité incendie en ERP ?","Prévenir les départs de feu~Limiter la propagation~Faciliter l'intervention des secours","Supprimer le balisage~Condamner les sorties","Les mesures réglementaires contribuent également à la sécurité des occupants."},
{"6","Quelles affirmations concernant le classement ERP sont exactes ?","Le type correspond à l'activité~La catégorie dépend de l'effectif réglementaire~Les seuils de 5e catégorie dépendent du type","La catégorie correspond à la hauteur de toiture~Le type M désigne les hôtels ordinaires","Type M : magasins de vente ; type O : hôtels, sous réserve des dispositions applicables."},
{"10","Quels sont les objectifs du désenfumage en ERP ?","Maintenir les cheminements praticables~Limiter la propagation de l'incendie~Faciliter l'intervention des secours","Remplacer les issues de secours~Assurer le confort thermique permanent","Règlement ERP, article DF 1."},
{"10","Quelles méthodes de désenfumage sont prévues par DF 3 ?","Balayage~Différence de pression~Combinaison des deux méthodes","Recyclage des fumées vers les occupants~Obturation systématique des amenées d'air","Règlement ERP, article DF 3."},
{"11","Quels éléments caractérisent un balayage naturel ?","Amenées d'air~Évacuations de fumées","Ventilateur d'extraction mécanique obligatoire~Recyclage des fumées","Le balayage naturel utilise des ouvertures adaptées."},
{"12","Quels éléments peuvent appartenir à un réseau mécanique de désenfumage ?","Ventilateur d'extraction~Conduit de fumées~Bouche d'extraction","Extincteur portatif~Main courante","Les caractéristiques du réseau dépendent de sa conception."},
{"13","Quels principes peuvent protéger un escalier encloisonné au sens de DF 5 §1 ?","Balayage naturel~Mise en surpression","Extraction mécanique des fumées de la cage~Ouverture systématique de toutes les portes","Dans ce cadre, les fumées ne sont pas extraites mécaniquement de la cage."},
{"17","Quels éléments peuvent participer au compartimentage ?","Paroi résistante au feu~Porte résistante au feu~Clapet coupe-feu","Cale improvisée maintenant une porte ouverte~Extincteur mobile seul","La continuité des séparations est essentielle."},
{"19","Quelles associations sont exactes pour la résistance au feu ?","R : capacité portante~E : étanchéité au feu~I : isolation thermique","R : rayonnement~I : intensité lumineuse","Ces critères caractérisent des performances pendant une durée selon le classement."},
{"22","Quelles largeurs correspondent au cas général des dégagements ERP ?","1 UP : 0,90 m~2 UP : 1,40 m~3 UP : 1,80 m","2 UP : 1,20 m~4 UP : 1,80 m","Article CO 36 ; vérifier les dispositions particulières."},
{"24","Quelles missions concernent l'organisation d'une évacuation ?","Orienter les occupants~Rendre compte des difficultés~Vérifier le secteur dans les limites de sécurité","S'exposer volontairement aux fumées~Autoriser seul une réintégration","Les agents suivent les rôles et consignes définis pour le site."},
{"25","Quelles sont les deux grandes fonctions de l'éclairage de sécurité ?","Évacuation~Ambiance ou antipanique","Chauffage~Extinction automatique","Les fonctions et équipements requis dépendent des dispositions applicables."},
{"27","Quelles affirmations sur le transfert horizontal en type U sont exactes ?","Il peut s'effectuer au même niveau~Il tient compte de la dépendance des patients~Il s'organise avec le personnel désigné","Il impose toujours une descente immédiate de tous les patients~Il dispense de toute coordination","Respecter l'organisation de soins et de sécurité de l'établissement."},
{"30","Quelles fonctions peuvent être réalisées par un SSI selon sa configuration ?","Compartimentage~Désenfumage~Évacuation","Gestion des salaires~Planning des congés","Les fonctions effectives dépendent de l'installation."},
{"32","Quels équipements peuvent appartenir au SDI ?","Détecteur automatique~Déclencheur manuel~Équipement de contrôle et de signalisation","RIA~Colonne sèche","Le SDI collecte et signale les informations de détection."},
{"35","Quels équipements peuvent constituer des DAS adaptés à une fonction de sécurité ?","Porte télécommandée répondant aux exigences~Clapet coupe-feu commandé~Volet de désenfumage commandé","Extincteur portatif non commandé~Téléphone administratif","La fonction et la position de sécurité varient selon le dispositif."},
{"36","Quels phénomènes peuvent être détectés automatiquement selon le détecteur ?","Fumée~Chaleur~Rayonnement de flamme","Effectif administratif~Horaire de ronde","Le choix du détecteur dépend des phénomènes et de l'environnement."},
{"39","Quelles correspondances sont exactes ?","ZD : zone de détection~ZS : zone de mise en sécurité~ZA : zone de diffusion d'alarme","ZD : zone de distribution d'eau~ZA : zone de stationnement","Les limites des différentes zones ne coïncident pas nécessairement."},
{"40","Quelles familles font partie des moyens de secours en ERP ?","Moyens d'extinction~Service de sécurité incendie~Dispositions facilitant l'action des secours","Éclairage décoratif~Service commercial","Article MS 1 : le règlement comprend aussi SSI, dispositifs d'alarme et système d'alerte."},
{"42","Quelles affirmations sur les agents extincteurs sont exactes ?","L'eau agit principalement par refroidissement~Le CO₂ peut présenter un risque d'asphyxie~La poudre peut réduire la visibilité","L'eau convient toujours aux huiles de cuisson en feu~Tous les agents sont interchangeables","Choisir le matériel adapté aux classes et aux conditions d'utilisation."},
{"43","Quels éléments composent un RIA ?","Robinet~Tuyau semi-rigide~Diffuseur","Détecteur de fumée~BAES","Le RIA est un moyen fixe de première intervention alimenté en eau."},
{"44","Quels éléments sont associés à une colonne sèche ?","Raccord d'alimentation~Canalisation fixe~Prises d'incendie","Tête de détection optique~Diffuseur de poudre","La colonne sèche est normalement alimentée par les secours lorsqu'ils l'utilisent."},
{"46","Quelles affirmations décrivent une installation classique de sprinkleurs à têtes fermées ?","Les têtes concernées s'ouvrent sous l'effet de la chaleur~L'eau est l'agent extincteur habituel~Le système est dimensionné pour des risques définis","Toutes les têtes s'ouvrent toujours simultanément~Le système garantit l'extinction de tout feu possible","Les performances dépendent de la conception et de la maintenance."},
{"50","Quels éléments doivent être prévus pour un exercice pédagogique sur bac à feu ?","Analyse des risques~Encadrement compétent~Critères d'arrêt","Allumage improvisé sans matériel adapté~Absence de consignes","La manipulation réelle relève d'un encadrement et de matériel de formation adaptés."},
{"57","Quelles informations peuvent être utiles lors d'une alerte aux secours ?","Adresse et accès~Nature des faits~Localisation du sinistre si connue","Suppositions présentées comme des faits~Couleur des murs uniquement","Suivre les instructions de l'opérateur et transmettre les informations fiables."},
{"59","Quels éléments sont utiles pour structurer un cours SSIAP ?","Objectif observable~Illustration adaptée~Évaluation des acquis","Absence de correction~Suppression des objectifs","La pédagogie s'appuie sur les objectifs, la participation et la vérification des acquis."}
 };
 static final int TOTAL=OralQuiz.COUNT+MULTI.length;
 static final class Item {
  final int id,subject;final String question,explanation;final Set<String> correct;final List<String> options;
  Item(int id,Random rng){
   this.id=id;
   if(id<OralQuiz.COUNT){OralQuiz.Item old=new OralQuiz.Item(id,rng);subject=old.subject;question=old.question;explanation=old.explanation;correct=Collections.singleton(old.correct);options=old.options;}
   else{String[] r=MULTI[id-OralQuiz.COUNT];subject=Integer.parseInt(r[0]);question=r[1];explanation=r[4];correct=Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(r[2].split("~"))));ArrayList<String> all=new ArrayList<>(correct);Collections.addAll(all,r[3].split("~"));Collections.shuffle(all,rng);options=Collections.unmodifiableList(all);}
  }
  boolean multiple(){return correct.size()>1;}
  boolean matches(Set<String> selected){return correct.equals(selected);}
 }
 static List<Integer> series(int subject,int limit,Set<String> only,boolean mixed,Random rng){
  ArrayList<Integer> a=new ArrayList<>(),b=new ArrayList<>();
  for(int id=0;id<TOTAL;id++){if(id>=OralQuiz.COUNT&&!mixed)continue;int topic=id<OralQuiz.COUNT?id/5:Integer.parseInt(MULTI[id-OralQuiz.COUNT][0]);if((subject<0||subject==topic)&&(only==null||only.contains(""+id)))(id<OralQuiz.COUNT?a:b).add(id);}
  Collections.shuffle(a,rng);Collections.shuffle(b,rng);ArrayList<Integer> result=new ArrayList<>();
  int multi=only==null&&mixed?Math.min(b.size(),Math.max(1,limit/4)):Math.min(b.size(),limit);result.addAll(b.subList(0,multi));result.addAll(a.subList(0,Math.min(a.size(),Math.max(0,limit-result.size()))));if(result.size()<limit)result.addAll(b.subList(multi,Math.min(b.size(),multi+limit-result.size())));Collections.shuffle(result,rng);return result;
 }
 static long secondsLeft(long deadline,long now){return Math.max(0,(deadline-now+999)/1000);}
}
