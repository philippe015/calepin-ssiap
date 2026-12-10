package fr.philou.calepinssiap;
import java.util.*;
/** Local recall practice, stable identifiers and bounded scheduling. */
final class SmartLearning {
 static final int[] DAYS={0,1,3,7,14,30};
 static final class Card {
  final int level;final String id,title,question,answer,explanation;
  Card(int level,String id,String title,String q,String a,String e){this.level=level;this.id=id;this.title=title;question=q;answer=a;explanation=e;}
 }
 static final class State {
  final int stage,due,seen,known;
  State(int s,int d,int n,int k){stage=s;due=d;seen=n;known=k;}
  static State empty(){return new State(0,0,0,0);}
  String encode(){return stage+"|"+due+"|"+seen+"|"+known;}
  static State parse(String raw){
   String[] a=raw.split("\\|",-1);if(a.length!=4)throw new IllegalArgumentException("État");
   int s=Integer.parseInt(a[0]),d=Integer.parseInt(a[1]),n=Integer.parseInt(a[2]),k=Integer.parseInt(a[3]);
   if(s<0||s>5||d<0||d>100000||n<0||n>1000000||k<0||k>n||(n==0&&(s!=0||d!=0))||(s>0&&k<s))throw new IllegalArgumentException("État hors limites");
   return new State(s,d,n,k);
  }
  State rate(boolean ok,int day){int s=ok?Math.min(stage+1,5):0;return new State(s,Math.min(100000,day+DAYS[s]),Math.min(1000000,seen+1),Math.min(1000000,known+(ok?1:0)));}
 }
 // Explicit stable sheet IDs: never reorder or replace existing course card IDs.
 static final String[] TECH_1={"ke-detecteur-optique","ke-detecteur-thermique","ke-detecteur-lineaire","ke-aspiration","ke-isolateur","ke-adressage","ke-report-deporte","ke-erp-type-s","ke-erp-type-v","ke-erp-type-pa","ke-erp-type-cts","ke-erp-type-sg","ke-erp-type-ga","ke-pyrolyse","ke-inertie","ke-charge-calorifique","ke-auto-echauffement","ke-poussieres","ke-fuite-gaz","ke-ext-marquage","ke-ext-scellage","ke-ext-manometre","ke-ext-etiquette","ke-ria-tuyau","ke-ria-robinet","ke-appel-muet","ke-alarme-multiple","ke-plan-version","ke-releve-non-cloture","ke-radio-reception","ke-radio-indispo"};
 static final String[] TECH_2={"ke-briefing","ke-matrice-competences","ke-absence-imprevue","ke-charge-travail","ke-formation-prerequis","ke-formation-demonstration","ke-formation-erreur","ke-evaluation-critere","ke-evaluation-remediation","ke-conflit-trace","ke-consigne-version","ke-indispo-registre","ke-commission-observation","ke-crise-journal","ke-retex-action","ke-planning-relief","ke-ultra-objectif-mesurable","ke-ultra-question-ouverte","ke-ultra-question-reformulee","ke-ultra-exemple-contre","ke-ultra-progression-cours","ke-ultra-supports-lisibles","ke-ultra-temps-pedagogique","ke-ultra-exercice-criteres","ke-ultra-formation-pair","ke-ultra-evaluation-differee","ke-ultra-exercice-pause","ke-ultra-cas-fictif","ke-ultra-correction-argumentee","ke-ultra-formation-accessibilite","ke-ultra-retour-collectif"};
 private static final String[] GLOSSARY_SHEETS={"ke-detecteur-optique","ke-detecteur-thermique","ke-detecteur-lineaire","ke-aspiration","ke-isolateur","ke-adressage","ke-report-deporte","ke-diffuseur-visuel","ke-ventouse","ke-ferme-porte","ke-selecteur","ke-contact-position","ke-bouche-df","ke-amen-air","ke-ecran-cantonnement","ke-df-exutoire","ke-df-ouvrant","ke-df-conduit","ke-df-coffret","ke-df-ventilateur","ke-df-balancement","ke-df-rearmement","ke-ssi-liaison","ke-eclairage-test","ke-ascenseur-interphone","ke-ultra-journal-ssi","ke-ultra-horloge-ssi","ke-ultra-defaut-secteur","ke-erp-type-s","ke-erp-type-v","ke-erp-type-pa","ke-erp-type-cts","ke-erp-type-sg","ke-erp-type-ga","ke-erp-type-oa","ke-erp-type-ref","ke-erp-type-ef","ke-groupement-erp","ke-recoupement","ke-gaine-tech","ke-igh-sas","ke-igh-z","ke-igh-liaison","ke-erp-isolement","ke-erp-facade","ke-erp-baie","ke-erp-degagement-accessoire","ke-erp-cul-de-sac","ke-erp-porte-issue","ke-erp-local-technique","ke-erp-traversee","ke-igh-evac-phase","ke-igh-signalisation","ke-ultra-changement-activite","ke-ultra-zone-fermee","ke-ultra-effectif-evenement","ke-pyrolyse","ke-inertie","ke-charge-calorifique","ke-auto-echauffement","ke-poussieres","ke-fuite-gaz","ke-lithium-emballement","ke-lithium-charge","ke-lithium-dommage","ke-multiprise","ke-habilitation","ke-consignation-electrique","ke-faux-plafond","ke-film-protection","ke-dechets","ke-chaleur-flux","ke-fumee-stratification","ke-inflammation-eclair","ke-auto-inflammation","ke-combustion-incomplete","ke-surcharge-cables","ke-fds","ke-stock-incompatible","ke-chantier-issue","ke-chantier-poussiere","ke-ultra-feu-couvant","ke-ultra-combustion-vive","ke-ultra-opacite-fumees","ke-ext-marquage","ke-ext-scellage","ke-ext-manometre","ke-ext-etiquette","ke-ria-tuyau","ke-ria-robinet","ke-sprinkleur-obstacle","ke-sprinkleur-poste","ke-sprinkleur-pompe","ke-reserve-eau","ke-colonne-bouchon","ke-deci-acces","ke-couverture","ke-gaz-protection","ke-moyen-indispo","ke-ext-eau-additif","ke-ext-co2-tromblon","ke-ext-masse","ke-ext-fixation","ke-ria-pression","ke-sprinkleur-type","ke-sprinkleur-vannes","ke-sprinkleur-alarme","ke-colonne-signal","ke-secours-plan-eau","ke-ultra-extincteur-identite","ke-ultra-extincteur-corrosion","ke-ultra-extincteur-tuyau","ke-appel-muet","ke-alarme-multiple","ke-plan-version","ke-releve-non-cloture","ke-radio-reception","ke-radio-indispo","ke-acces-badge","ke-accueil-prestataire","ke-evacuation-retour","ke-evacuation-comptage","ke-esa-communication","ke-victime-localisation","ke-chrono-evenement","ke-photos-confidentialite","ke-limite-reconnaissance","ke-pc-uae","ke-pc-gtc","ke-pc-appel-interne","ke-ronde-non-realisee","ke-ronde-ecart-recurrent","ke-ronde-fin-travaux","ke-transmission-incertitude","ke-secours-accueil-plan","ke-sensibilisation-accessible","ke-visite-ecart","ke-ultra-pc-message-bref","ke-ultra-pc-source-message","ke-ultra-pc-rappel","ke-briefing","ke-matrice-competences","ke-absence-imprevue","ke-charge-travail","ke-formation-prerequis","ke-formation-demonstration","ke-formation-erreur","ke-evaluation-critere","ke-evaluation-remediation","ke-conflit-trace","ke-consigne-version","ke-indispo-registre","ke-commission-observation","ke-crise-journal","ke-retex-action","ke-planning-relief","ke-management-feedback","ke-pedagogie-diagnostic","ke-pedagogie-synthese","ke-conflit-cadre","ke-eval-indicateur","ke-hierarchie-priorite","ke-consigne-controle","ke-incident-retablissement","ke-crise-ressources","ke-ultra-objectif-mesurable","ke-ultra-question-ouverte","ke-ultra-question-reformulee"};
 static SsiapLibrary.Sheet sheet(String id){
  KnowledgeExpert.Entry e=KnowledgeExpert.find(id);
  if(e==null)throw new IllegalStateException("Fiche absente : "+id);
  return e.sheet;
 }
 static List<SsiapLibrary.Sheet> extraMemos(int level){
  if(level!=1&&level!=2)throw new IllegalArgumentException("Niveau");
  List<SsiapLibrary.Sheet> result=new ArrayList<>();
  String[] ids=level==1?TECH_1:TECH_2;
  for(int i=0;i<10;i++)result.add(sheet(ids[i]));
  return result;
 }
 static List<Card> cards(int level){
  List<Card> a=new ArrayList<>();
  for(int l=1;l<=2;l++){if(level!=0&&level!=l)continue;
   for(SsiapOneProgram.Lesson x:l==1?SsiapOneProgram.LESSONS:SsiapTwoProgram.LESSONS){
    String id=l+"-"+x.id();a.add(new Card(l,id+"-0",x.title,x.question,x.correct,x.explanation));
    if(l==1){SsiapOneChapters.Quiz[] qs=SsiapOneChapters.forId(x.id()).questions;for(int i=0;i<qs.length;i++){SsiapOneChapters.Quiz q=qs[i];a.add(new Card(l,id+"-"+(i+1),x.title,q.question,q.correct,q.explanation));}}
   }
  }
  for(int l=1;l<=2;l++){
   if(level!=0&&level!=l)continue;
   for(String id:l==1?TECH_1:TECH_2){
    SsiapLibrary.Sheet s=sheet(id);
    a.add(new Card(l,l+"-tech-"+id,s.title,s.question,s.answer,s.summary+"\nÀ retenir : "+s.tip));
   }
  }
  return a;
 }
 static List<Card> weak(List<Card> cards,Map<String,State> states){
  List<Card> result=new ArrayList<>();
  for(Card c:cards){State s=states.getOrDefault(c.id,State.empty());if(s.seen>0&&s.stage==0)result.add(c);}
  result.sort(Comparator.comparingInt((Card c)->states.get(c.id).known).thenComparing(c->c.id));
  return result;
 }
 static boolean validKey(String key){for(Card c:cards(0))if(key.equals("smart-"+c.id))return true;return false;}
 static List<Card> due(List<Card> cards,Map<String,State> states,int today){
  List<Card> result=new ArrayList<>();
  for(Card c:cards)if(states.getOrDefault(c.id,State.empty()).due<=today)result.add(c);
  result.sort(Comparator.comparingInt((Card c)->{State s=states.getOrDefault(c.id,State.empty());return s.seen>0&&s.stage==0?0:s.seen==0?1:2;}).thenComparingInt(c->states.getOrDefault(c.id,State.empty()).due));return result;
 }
 private static String[][] glossary(String[][] acronyms){
  List<String[]> result=new ArrayList<>(Arrays.asList(acronyms));
  for(String id:GLOSSARY_SHEETS){SsiapLibrary.Sheet s=sheet(id);result.add(new String[]{s.title,s.summary});}
  return result.toArray(new String[0][]);
 }
 static final String[][] GLOSSARY=glossary(new String[][]{
 {"ERP","Établissement recevant du public"},{"IGH","Immeuble de grande hauteur"},{"SSI","Système de sécurité incendie"},{"SDI","Système de détection incendie"},{"SMSI","Système de mise en sécurité incendie"},{"CMSI","Centralisateur de mise en sécurité incendie"},{"DAS","Dispositif actionné de sécurité"},{"ECS","Équipement de contrôle et de signalisation"},{"DM","Déclencheur manuel"},{"DA","Détecteur automatique"},{"ZD","Zone de détection"},{"ZA","Zone d’alarme"},{"ZS","Zone de mise en sécurité"},{"ZC","Zone de compartimentage"},{"ZF","Zone de désenfumage"},{"UGA","Unité de gestion d’alarme"},{"US","Unité de signalisation"},{"UCMC","Unité de commande manuelle centralisée"},{"BAES","Bloc autonome d’éclairage de sécurité"},{"RIA","Robinet d’incendie armé"},{"UP","Unité de passage"},{"PC","Poste de sécurité"},{"GTC","Gestion technique centralisée"},{"UAE","Unité d’aide à l’exploitation"},{"R","Capacité portante (résistance au feu)"},{"E","Étanchéité au feu"},{"I","Isolation thermique"},{"SSIAP","Service de sécurité incendie et d’assistance à personnes"},{"CCH","Code de la construction et de l’habitation"},{"CCN","Convention collective nationale"},{"IDCC","Identifiant de convention collective"},{"SST","Sauveteur secouriste du travail"}
 });
}
