package fr.philou.calepinssiap;

import java.util.*;

/** Deliberately fictitious training model. No hardware, network, or real SSI interface. */
final class SsiSimulator {
    static final String NOTICE="Centrale fictive générique · aucun équipement réel commandé. Les automatismes, temporisations et droits représentés sont propres à cet exercice, pas à un constructeur. En situation réelle : appliquer les consignes et le dossier SSI du site.";
    static final String SOURCE="https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317726";
    static final String TRAINING="https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000023142208";
    static final String[] ZONES={"ZD 01 · Réserve","ZD 02 · Accueil","ZD 03 · Local technique"};
    static final String[] FUNCTIONS={"ZA · Évacuation","ZC · Compartimentage","ZF · Désenfumage"};
    enum Action { DETECT, MANUAL, FAULT, SOUND_STOP, IDENTIFY, REPORT, ACCESS, EVAC, COMPARTMENT, SMOKE, RESET, INSTRUCTOR, CHECK_FAULT, CHECK_DAS, END }
    enum ErrorKind {
        ACCESS("Accès non adapté","Le modèle réserve cette action au niveau fictif 2. Aucun code ni droit réel n’est représenté.","À retenir : une possibilité technique ne vaut pas autorisation. Les droits réels dépendent de l’installation et des consignes."),
        REPORT("Bilan sans identification","Le bilan de cet exercice exige d’abord une identification des événements affichés.","À retenir : distinguer origine, zone, alarme et défaut dans une transmission. Ce n’est pas une règle d’ordre des actions en situation réelle."),
        PREREQUISITE("Conditions fictives non réunies","Le scénario impose un événement feu et un bilan fictif pour ces commandes d’entraînement.","À retenir : les fonctions disponibles et les conditions de commande dépendent du scénario et du dossier du site ; ne pas transposer cette séquence à une centrale réelle."),
        OUTSIDE_GOAL("Fonction hors scénario","Cette fonction ne fait pas partie des objectifs du scénario sélectionné.","À retenir : les fonctions de mise en sécurité dépendent de la conception et de la situation. Une commande supplémentaire n’est pas un objectif de cet exercice."),
        NO_COMMAND("Retour examiné sans commande","Aucune commande de sécurité n’a été demandée dans ce modèle.","À retenir : distinguer une demande de commande, son indication et le retour de position effectivement connu."),
        RESET("Réarmement non autorisé dans l’exercice","La situation fictive n’est pas clôturée par le formateur, ou le scénario évalué ne prévoit pas de réarmement.","À retenir : effacer une indication n’établit pas que le danger a disparu. Les consignes et autorisations réelles restent propres au site.");
        final String title,why,lesson;
        ErrorKind(String t,String w,String l){title=t;why=w;lesson=l;}
        String explanation(){return why+"\n\n"+lesson;}
    }
    static String objectiveTitle(Action a){
        switch(a){
            case IDENTIFY:return "Identifier les événements";
            case REPORT:return "Transmettre le bilan fictif";
            case CHECK_FAULT:return "Examiner le dérangement";
            case EVAC:return "Comprendre la fonction ZA";
            case COMPARTMENT:return "Comprendre la fonction ZC";
            case SMOKE:return "Comprendre la fonction ZF";
            case CHECK_DAS:return "Examiner les retours DAS";
            default:return a.name();
        }
    }
    static String lesson(Action a){
        switch(a){
            case SOUND_STOP:return "L’arrêt du signal interne ne supprime ni l’alarme ni le défaut.";
            case IDENTIFY:return "Séparer les informations affichées : zone, origine et nature du signal. Une indication ne constitue pas à elle seule une confirmation de la situation physique.";
            case REPORT:return "Une transmission factuelle distingue les informations affichées et celles encore inconnues.";
            case CHECK_FAULT:return "Un dérangement et une alarme feu sont deux informations distinctes ; elles peuvent coexister.";
            case EVAC:return "ZA : le modèle représente une demande liée à l’évacuation, pas la preuve que les occupants ont évacué.";
            case COMPARTMENT:return "ZC : la demande de compartimentage n’est pas la preuve de la fermeture effective des dispositifs.";
            case SMOKE:return "ZF : une demande de désenfumage ne démontre pas l’efficacité physique de l’installation.";
            case CHECK_DAS:return "Un retour indisponible ne prouve ni la position de sécurité ni l’absence de mouvement. Distinguer commande et retour.";
            case ACCESS:return "Le niveau d’accès est fictif et ne constitue pas une habilitation.";
            case RESET:return "Le retour en veille du simulateur ne représente pas une autorisation de réarmement réelle.";
            case INSTRUCTOR:return "Seul le modèle fictif est modifié ; aucun équipement n’est connecté.";
            default:return "";
        }
    }
    static final class Exercise {
        final String title,description,reference;
        final int zone;final boolean fire,fault,manual,dasFault;
        final Action[] goals;
        Exercise(String title,String description,String reference,int zone,boolean fire,boolean fault,boolean manual,boolean dasFault,Action...goals){
            this.title=title;this.description=description;this.reference=reference;this.zone=zone;this.fire=fire;this.fault=fault;this.manual=manual;this.dasFault=dasFault;this.goals=goals;
        }
    }
    static final Exercise[] EXERCISES={
        new Exercise("Détection automatique","Une détection est signalée dans la réserve. Localiser et interpréter les informations, puis faire le bilan.","MS 53, MS 54, MS 56",0,true,false,false,false,Action.IDENTIFY,Action.REPORT),
        new Exercise("Déclencheur manuel","Un signalement manuel apparaît à l’accueil. Identifier l’origine et transmettre les faits.","MS 54, MS 56",1,true,false,true,false,Action.IDENTIFY,Action.REPORT),
        new Exercise("Dérangement seul","Un défaut de détection est signalé sans alarme feu. Distinguer les états et signaler le défaut.","MS 56 à MS 58",2,false,true,false,false,Action.IDENTIFY,Action.CHECK_FAULT,Action.REPORT),
        new Exercise("Alarme et dérangement simultanés","Une alarme est présente et un défaut est signalé dans une autre zone. Les deux événements sont indépendants.","MS 53 à MS 59",0,true,true,false,false,Action.IDENTIFY,Action.CHECK_FAULT,Action.REPORT),
        new Exercise("Fonctions de mise en sécurité","Observer les fonctions fictives demandées et les retours de position ; le dossier simulé prévoit ZA, ZC et ZF. Le formateur virtuel autorise ces fonctions après transmission.","MS 53, MS 59, MS 60",1,true,false,false,false,Action.IDENTIFY,Action.REPORT,Action.EVAC,Action.COMPARTMENT,Action.SMOKE,Action.CHECK_DAS),
        new Exercise("Retour de position indisponible","Une commande fictive de compartimentage présente un retour de position indisponible. Observer, signaler, ne pas conclure que le DAS est en sécurité.","MS 59, MS 60",2,true,false,false,true,Action.IDENTIFY,Action.REPORT,Action.COMPARTMENT,Action.CHECK_DAS),
        new Exercise("Accueil — alarme manuelle et défaut distinct","Deux informations apparaissent simultanément dans des zones différentes du bâtiment fictif. Distinguer leur origine et leurs états.","Repères pédagogiques : SDI et signalisation",1,true,true,true,false,Action.IDENTIFY,Action.CHECK_FAULT,Action.REPORT),
        new Exercise("Réserve — compartimentage et retour inconnu","Le retour de compartimentage du modèle est indisponible. Comparer les indications de commande et de position, sans présumer du résultat physique.","Repères pédagogiques : CMSI et DAS",0,true,false,false,true,Action.IDENTIFY,Action.REPORT,Action.COMPARTMENT,Action.CHECK_DAS),
        new Exercise("Accueil — défaut sans feu","Le tableau indique uniquement un dérangement dans une zone occupée. Ne pas confondre défaut et alarme incendie.","Repères pédagogiques : états du SDI",1,false,true,false,false,Action.IDENTIFY,Action.CHECK_FAULT,Action.REPORT),
        new Exercise("Local technique — mise en sécurité et défaut distinct","Le scénario fictif comporte deux événements indépendants et une demande de comparaison des trois fonctions simulées.","Repères pédagogiques : SDI et CMSI",2,true,true,false,false,Action.IDENTIFY,Action.CHECK_FAULT,Action.REPORT,Action.EVAC,Action.COMPARTMENT,Action.SMOKE,Action.CHECK_DAS)
    };
    static final class Model {
        final Exercise exercise;
        final boolean[] fire=new boolean[3],fault=new boolean[3],manual=new boolean[3],requested=new boolean[3];
        final boolean[] positionKnown={true,true,true};
        final EnumSet<Action> completed=EnumSet.noneOf(Action.class);
        final ArrayList<String> log=new ArrayList<>();
        final EnumMap<ErrorKind,Integer> errorCounts=new EnumMap<>(ErrorKind.class);
        ErrorKind lastError;
        String lastLesson="";
        String correction(){
            StringBuilder out=new StringBuilder();
            if(errorCounts.isEmpty())out.append("Aucun refus pédagogique enregistré.\n");
            for(Map.Entry<ErrorKind,Integer> entry:errorCounts.entrySet()){
                ErrorKind kind=entry.getKey();
                out.append(kind.title).append(" — ").append(entry.getValue()).append(" fois\n").append(kind.explanation()).append("\n\n");
            }
            if(exercise!=null){
                out.append("OBJECTIFS ET REPÈRES\n");
                for(Action a:exercise.goals)out.append(completed.contains(a)?"Acquis dans cet exercice : ":"À revoir : ").append(objectiveTitle(a)).append("\n").append(lesson(a)).append("\n\n");
            }
            return out.toString().trim();
        }
        private final long started=System.nanoTime();
        int access=1,errors=0;boolean buzzer,authorization,finished;
        String feedback="";
        Model(Exercise exercise){
            this.exercise=exercise;
            if(exercise==null){record("Initialisation · veille générale");return;}
            if(exercise.fire){fire[exercise.zone]=true;manual[exercise.zone]=exercise.manual;}
            if(exercise.fault)fault[exercise.fire?(exercise.zone+1)%3:exercise.zone]=true;
            if(exercise.dasFault)positionKnown[1]=false;
            buzzer=anyFire()||anyFault();record("Début : "+exercise.title);
        }
        boolean anyFire(){for(boolean x:fire)if(x)return true;return false;}
        boolean anyFault(){for(boolean x:fault)if(x)return true;return false;}
        boolean anySafety(){for(boolean x:requested)if(x)return true;return false;}
        int countGoals(){if(exercise==null)return 0;int n=0;for(Action a:exercise.goals)if(completed.contains(a))n++;return n;}
        int totalGoals(){return exercise==null?0:exercise.goals.length;}
        double score(){return totalGoals()==0?0:Math.max(0,20.0*countGoals()/totalGoals()-2.0*errors);}
        int fireCount(){int n=0;for(boolean x:fire)if(x)n++;return n;}
        int faultCount(){int n=0;for(boolean x:fault)if(x)n++;return n;}
        int commandCount(){int n=0;for(boolean x:requested)if(x)n++;return n;}
        int unknownCount(){int n=0;for(int i=0;i<requested.length;i++)if(requested[i]&&!positionKnown[i])n++;return n;}
        String elapsed(){long sec=Math.max(0,(System.nanoTime()-started)/1000000000L);return String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60);}
        void record(String s){if(log.size()>=100)log.remove(0);log.add("["+elapsed()+"] "+s);feedback=s;}
        private void reject(ErrorKind kind,String s){errors++;lastError=kind;errorCounts.put(kind,errorCounts.getOrDefault(kind,0)+1);lastLesson=kind.lesson;record("Refus pédagogique : "+s);}
        private boolean requireAccess(){if(access!=2){reject(ErrorKind.ACCESS,"Commande réservée au niveau 2 fictif.");return false;}return true;}
        void event(Action a,int zone){
            if(finished||exercise!=null||zone<0||zone>=3)return;
            lastError=null;lastLesson="";
            if(a==Action.DETECT||a==Action.MANUAL){completed.remove(Action.IDENTIFY);completed.remove(Action.REPORT);fire[zone]=true;manual[zone]=a==Action.MANUAL;buzzer=true;authorization=false;record((manual[zone]?"Déclencheur manuel : ":"Détection automatique : ")+ZONES[zone]);}
            else if(a==Action.FAULT){completed.remove(Action.IDENTIFY);completed.remove(Action.REPORT);fault[zone]=true;buzzer=true;authorization=false;record("Dérangement : "+ZONES[zone]);}
        }
        void act(Action a){
            if(finished)return;
            lastError=null;lastLesson=lesson(a);
            switch(a){
                case SOUND_STOP:buzzer=false;record("Signal sonore interne arrêté. Les événements restent actifs.");break;
                case IDENTIFY:
                    if(!anyFire()&&!anyFault()){record("Aucun événement actif à localiser.");break;}
                    completed.add(a);record("Localisation consignée dans le journal fictif.");break;
                case REPORT:
                    if(!completed.contains(Action.IDENTIFY)){reject(ErrorKind.REPORT,"Identifier les événements avant le bilan fictif.");break;}
                    completed.add(a);record("Transmission fictive enregistrée : alarme et défaut distingués.");break;
                case ACCESS:access=access==1?2:1;record("Niveau d’accès fictif "+access+" · aucun code réel.");break;
                case EVAC:case COMPARTMENT:case SMOKE:
                    if(!requireAccess())break;
                    if(!anyFire()||!completed.contains(Action.REPORT)){reject(ErrorKind.PREREQUISITE,"Exercice : transmission préalable et événement feu requis pour cette commande fictive.");break;}
                    if(exercise!=null&&!Arrays.asList(exercise.goals).contains(a)){reject(ErrorKind.OUTSIDE_GOAL,"Cette fonction n’est pas demandée dans le scénario fictif.");break;}
                    int f=a==Action.EVAC?0:a==Action.COMPARTMENT?1:2;
                    if(!requested[f])completed.remove(Action.CHECK_DAS);
                    requested[f]=true;completed.add(a);record(FUNCTIONS[f]+" · "+(positionKnown[f]?"retour simulé reçu":"retour indisponible : ne pas conclure à la position de sécurité"));break;
                case CHECK_FAULT:
                    if(!anyFault()){record("Aucun dérangement actif.");break;}
                    completed.add(a);record("Dérangement identifié et à transmettre ; aucune neutralisation.");break;
                case CHECK_DAS:
                    if(!anySafety()){reject(ErrorKind.NO_COMMAND,"Aucune commande fictive à examiner.");break;}
                    completed.add(a);record("Retours examinés : distinguer commande et position effectivement connue.");break;
                case INSTRUCTOR:
                    if(exercise!=null){record("Le formateur ne modifie pas le scénario évalué.");break;}
                    Arrays.fill(fire,false);Arrays.fill(manual,false);Arrays.fill(fault,false);buzzer=false;authorization=true;record("Formateur virtuel : causes simulées levées, remise en veille autorisée dans ce modèle.");break;
                case RESET:
                    if(!requireAccess())break;
                    if(exercise!=null||!authorization||anyFire()||anyFault()){reject(ErrorKind.RESET,"Réarmement refusé : situation non clôturée par le formateur virtuel.");break;}
                    Arrays.fill(requested,false);completed.clear();authorization=false;buzzer=false;access=1;record("Retour en veille du modèle fictif.");break;
                case END:finished=true;record("Bilan pédagogique terminé.");break;
                default:break;
            }
        }
        String state(){return anyFire()?"ALARME FEU":anyFault()?"DÉRANGEMENT":anySafety()?"MISE EN SÉCURITÉ SIMULÉE":"VEILLE GÉNÉRALE";}
        String zoneState(int i){return (fire[i]?(manual[i]?"FEU · manuel":"FEU · automatique"):"Veille")+(fault[i]?" · DÉFAUT":"");}
        String functionState(int i){return !requested[i]?"Non commandée":positionKnown[i]?"Retour simulé reçu":"Retour indisponible";}
    }
}
