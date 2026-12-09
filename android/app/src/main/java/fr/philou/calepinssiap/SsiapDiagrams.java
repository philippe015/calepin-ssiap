package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Offline, accessible native equivalents of the three diagrams on presentation/fiches.html. */
final class SsiapDiagrams extends View {
    static final String[] TITLES={"Triangle du feu","SSI de catégorie A","Classement ERP","Désenfumage","Compartimentage","CMSI","DAS","RIA","Sprinkleur","Colonne sèche","Colonne humide","Zones SSI","Dégagements","Éclairage de sécurité","Alarme et alerte","Détecteur automatique","Déclencheur manuel","Escalier protégé","Espace d’attente sécurisé","Extincteur",
        "Exutoire en toiture",
        "Ouvrant de désenfumage en façade",
        "Désenfumage mécanique : chaîne fonctionnelle",
        "Traversée de paroi protégée",
        "Isolement entre exploitations",
        "Surveillance du réseau sprinkler",
        "Détection par aspiration : principe",
        "Compartiments IGH : repérage",
        "PC : distinction entre information et décision",
        "Ronde : suivi d’une anomalie"};
    static final String[] DESCRIPTIONS={
        "Combustible + comburant + source d’inflammation (énergie d’activation) : trois conditions nécessaires au déclenchement de la combustion.",
        "Le SDI détecte et transmet les informations incendie ; le SMSI assure les fonctions de mise en sécurité prévues. Schéma de principe, non schéma de câblage.",
        "Type : activité. Catégorie : effectif selon les règles de classement. En 5e catégorie, le seuil de public dépend du type ; le personnel n’entre pas dans le classement.",
        "Principe : amenée d’air et extraction de fumées, naturelles ou mécaniques selon la conception.",
        "Une séparation résistante au feu et des communications protégées limitent la propagation. Les exigences varient selon le bâtiment.",
        "Le CMSI traite les informations et commande les fonctions de sécurité prévues.",
        "Un dispositif actionné de sécurité change d’état pour participer à une fonction de mise en sécurité : porte, clapet ou volet par exemple.",
        "Le robinet d’incendie armé est un moyen de secours alimenté en eau, avec tuyau et diffuseur. Utilisation selon formation et consignes.",
        "Schéma simplifié d’un réseau à eau avec tête thermosensible ; le déclenchement dépend du type d’installation.",
        "Conduite fixe alimentée par les sapeurs-pompiers en intervention, avec prises aux niveaux desservis.",
        "Conduite fixe maintenue en charge par un dispositif d’alimentation en eau.",
        "Les zones de détection et les zones de mise en sécurité répondent à des fonctions différentes. Leur correspondance dépend du dossier SSI.",
        "Le cheminement vers une sortie doit respecter les prescriptions du classement de l’établissement et demeurer utilisable.",
        "L’éclairage d’évacuation facilite le repérage des sorties ; l’éclairage d’ambiance limite la panique.",
        "L’alarme avertit les occupants ou personnels désignés ; l’alerte sollicite les services de secours.",
        "Le détecteur transmet une information au système de détection en fonction de sa technologie.",
        "Le déclencheur manuel est un équipement de signalement par action volontaire, intégré selon la conception du système.",
        "Un escalier protégé contribue à la mise à l’abri des fumées et au cheminement d’évacuation.",
        "Une solution de mise à l’abri temporaire peut faire partie de la stratégie d’évacuation des personnes en difficulté.",
        "Moyen mobile de premier secours. Le choix dépend du risque, de la formation et des consignes.",
        "Principe d’évacuation haute des fumées par un exutoire et d’amenée d’air basse. Non dimensionné.",
        "L’ouvrant prévu participe à l’extraction naturelle. Le dessin ne fixe ni position réglementaire ni surface.",
        "Commande, coffret et ventilateur : les informations de surveillance sont distinctes de la commande.",
        "Une traversée technique doit préserver la fonction de séparation selon les prescriptions applicables.",
        "Une séparation appropriée limite la propagation entre deux volumes. Les performances sont propres au bâtiment.",
        "Source, vanne surveillée et réseau : l’état de chaque organe contribue à la disponibilité.",
        "Un réseau de prélèvement amène des échantillons d’air à un équipement d’analyse.",
        "Repérer les volumes et niveaux sur les plans ; aucune stratégie opérationnelle universelle n’est déduite de ce dessin.",
        "Le PC reçoit des informations et coordonne selon les consignes ; une transmission n’est pas une preuve d’exécution.",
        "Observer, tracer, transmettre et suivre selon les consignes ; une clôture exige les vérifications prévues."};
    static final String[][] REFERENCES={
        {"Arrêté du 2 mai 2005, annexe II — référentiel SSIAP 1","INRS — conditions de survenue (ressource pédagogique)"},
        {"Arrêté du 25 juin 1980, MS 53 — principes du SSI","MS 56 — détection incendie","MS 59 — mise en sécurité incendie"},
        {"Arrêté du 25 juin 1980, GN 1 — classement ERP","CCH, R. 143-19 — catégories et effectifs"},
        {"DF 1 — objectif","DF 2 — dossier"}, {"CO 25 — compartiments"}, {"MS 59 — mise en sécurité (cadre général)"}, {"MS 53 — fonctions du SSI (cadre général)"}, {"MS 14 à MS 17 — RIA"},
        {"MS 25 — extinction automatique à eau"},
        {"MS 18 à MS 21 — colonnes sèches"},
        {"MS 22 à MS 24 — colonnes en charge"},
        {"MS 54 et MS 55 — zonage"},
        {"CO 34 à CO 42 — dégagements"},
        {"EC 7 à EC 10 — éclairage de sécurité"},
        {"MS 61 et MS 70"},
        {"MS 56 — détection"},
        {"MS 65 — équipements d’alarme"},
        {"DF 5 — désenfumage des escaliers"},
        {"GN 8 et CO 57 à CO 60"},
        {"MS 38 et MS 39 — appareils mobiles"},
        {"Règlement ERP — cadre général"},
        {"Règlement ERP — cadre général"},
        {"Règlement ERP — cadre général"},
        {"Règlement ERP — cadre général"},
        {"Règlement ERP — cadre général"},
        {"Règlement ERP — cadre général"},
        {"Règlement ERP — cadre général"},
        {"Règlement IGH — cadre général"},
        {"Arrêté SSIAP — annexe II"},
        {"Arrêté SSIAP — annexe II"}};
    static final String[][] URLS={
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983","https://www.inrs.fr/risques/incendie-lieu-travail/ce-qu-il-faut-retenir.html"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317726","https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000020317738","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317740"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000045143487","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000043818977"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020304549","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020304550"}, {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020304244"}, {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317740"}, {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317726"}, {"https://www.legifrance.gouv.fr/codes/section_lc/JORFTEXT000000290033/LEGISCTA000020317640/"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000290033"},
        {"https://www.legifrance.gouv.fr/loda/id/JORFTEXT000025167121"},
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983"},
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983"}};
    private final int kind, ink, line;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    SsiapDiagrams(Context context,int kind,int ink,int line){
        super(context);this.kind=kind;this.ink=ink;this.line=line;
        setContentDescription("Schéma : "+TITLES[kind]+". "+DESCRIPTIONS[kind]);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }
    static int forSheet(String id){
        switch(id){
            case "triangle": return 0;
            case "ssi": case "ssi-cat": case "ssi-a-b": case "sdi": case "smsi": return 1;
            case "erp-def": case "erp-cat": case "erp-types": case "erp-groupe": return 2;
            case "desenfumage": case "df-principe": case "df-naturel": return 3;
            case "cmsi": return 5;
            case "das": return 6;
            case "ria": return 7;
            case "sprinkleur": return 8;
            case "colonne-seche": case "colonnes-seches": return 9;
            case "colonne-humide": case "colonnes-humides": return 10;
            case "zones": case "za": case "zc-zf": return 11;
            case "degagements": return 12;
            case "baes": return 13;
            case "alarme": return 14;
            case "da": return 15;
            case "dm": return 16;
            case "extincteurs": return 19;
            case "ke-df-exutoire": return 20;
            case "ke-df-ouvrant": return 21;
            case "ke-df-coffret": return 22;
            case "ke-erp-traversee": return 23;
            case "ke-erp-isolement": return 24;
            case "ke-sprinkleur-vannes": return 25;
            case "ke-aspiration": return 26;
            case "ke-igh-signalisation": return 27;
            case "ke-pc-appel-interne": return 28;
            case "ke-ronde-ecart-recurrent": return 29;
            case "ke-df-ventilateur": return 22;
            case "ke-df-conduit": return 22;
            case "ke-sprinkleur-type": return 25;
            default: return -1;
        }
    }
    private void stroke(){p.setColor(line);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);}
    private void box(Canvas c,float x,float y,float w,float h){stroke();c.drawRoundRect(x,y,x+w,y+h,8,8,p);}
    private void segment(Canvas c,float x,float y,float x2,float y2){stroke();c.drawLine(x,y,x2,y2,p);}
    private void arrow(Canvas c,float x,float y,float a,float b){segment(c,x,y,a,b);float angle=(float)Math.atan2(b-y,a-x);for(float d:new float[]{-.6f,.6f})segment(c,a,b,a-9*(float)Math.cos(angle+d),b-9*(float)Math.sin(angle+d));}
    private void text(Canvas c,String s,float x,float y,float size){
        p.setColor(ink);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);c.drawText(s,x,y,p);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float scale=Math.min(getWidth()/320f,getHeight()/190f);
        c.save();c.translate((getWidth()-320*scale)/2,(getHeight()-190*scale)/2);c.scale(scale,scale);
        if(kind==0){
            stroke();Path triangle=new Path();triangle.moveTo(160,34);triangle.lineTo(32,148);triangle.lineTo(288,148);triangle.close();c.drawPath(triangle,p);
            text(c,"ÉNERGIE D’ACTIVATION",160,20,12);text(c,"FEU",160,119,24);text(c,"COMBUSTIBLE",77,170,13);text(c,"COMBURANT",243,170,13);
        }else if(kind==1){
            text(c,"SSI A · PRINCIPE",160,29,15);
            box(c,10,57,126,60);box(c,184,57,126,60);
            segment(c,136,87,180,87);segment(c,180,87,171,80);segment(c,180,87,171,94);
            text(c,"SDI",73,81,18);text(c,"Détection",73,101,12);
            text(c,"SMSI",247,81,18);text(c,"Mise en sécurité",247,101,12);
            text(c,"Schéma pédagogique simplifié",160,149,12);
        }else if(kind==2){
            box(c,87,12,146,42);text(c,"CLASSEMENT ERP",160,38,13);
            segment(c,160,54,160,74);segment(c,78,74,242,74);segment(c,78,74,78,94);segment(c,242,74,242,94);
            box(c,12,94,132,62);box(c,176,94,132,62);
            text(c,"TYPE",78,119,16);text(c,"Activité",78,139,13);
            text(c,"CATÉGORIE",242,119,16);text(c,"Effectif",242,139,13);
        }else if(kind==3){
            box(c,45,38,230,123);text(c,"LOCAL",160,100,16);
            text(c,"Fumées",160,61,13);arrow(c,160,50,160,9);text(c,"Extraction",235,20,12);
            arrow(c,5,140,75,140);text(c,"Amenée d’air",83,180,12);
        }else if(kind==4){
            box(c,12,30,296,125);segment(c,160,30,160,82);segment(c,160,118,160,155);
            stroke();c.drawRect(154,82,166,118,p);
            text(c,"Volume A",80,76,15);text(c,"Volume B",240,76,15);
            text(c,"Séparation / passage protégé",160,177,12);
        }else if(kind==5){
            box(c,8,55,96,60);box(c,114,55,92,60);box(c,216,55,96,60);
            text(c,"Informations",56,79,12);text(c,"et commandes",56,97,11);
            text(c,"CMSI",160,90,18);text(c,"Fonctions",264,79,13);text(c,"de sécurité",264,97,12);
            arrow(c,104,85,114,85);arrow(c,206,85,216,85);
        }else if(kind==6){
            box(c,10,57,130,60);box(c,180,57,130,60);arrow(c,140,87,180,87);
            text(c,"Commande",75,90,15);text(c,"DAS",245,80,18);text(c,"État de sécurité",245,101,12);
        }else if(kind==7){
            segment(c,30,30,30,95);segment(c,30,95,89,95);stroke();c.drawCircle(130,95,41,p);
            c.drawCircle(130,95,29,p);c.drawCircle(130,95,17,p);
            segment(c,171,95,251,95);box(c,251,89,34,12);
            text(c,"Eau",35,20,14);text(c,"Dévidoir / tuyau",130,158,13);text(c,"Diffuseur",267,78,13);
        }else if(kind==8){
            segment(c,18,42,302,42);segment(c,160,42,160,72);box(c,142,72,36,18);
            for(int dx=-3;dx<=3;dx++)segment(c,160,95,160+dx*26,151);
            text(c,"Réseau à eau",160,26,15);text(c,"Tête thermosensible",160,174,13);
        }else if(kind==9||kind==10){
            box(c,82,12,165,150);for(int y:new int[]{50,91,132}){segment(c,82,y,247,y);segment(c,160,y,213,y);box(c,213,y-7,17,14);}
            segment(c,160,18,160,147);segment(c,16,147,160,147);box(c,8,138,22,18);
            text(c,kind==9?"Alimentation secours":"Alimentation en eau",160,180,13);text(c,"Prises",265,80,13);
        }else if(kind==11){
            box(c,12,22,296,128);box(c,24,35,126,44);box(c,170,35,126,44);box(c,24,96,272,42);
            text(c,"ZD 1",87,62,16);text(c,"ZD 2",233,62,16);text(c,"Zone de mise en sécurité",160,121,13);
            text(c,"Exemple de zonage",160,174,12);
        }else if(kind==12){
            box(c,12,30,296,130);segment(c,90,30,90,120);segment(c,230,30,230,120);
            arrow(c,44,85,44,137);arrow(c,44,137,274,137);arrow(c,274,137,307,137);
            text(c,"SORTIE",276,117,13);text(c,"Cheminement",160,178,14);
        }else if(kind==13){
            box(c,20,36,280,115);box(c,235,52,48,55);text(c,"SORTIE",259,85,10);
            box(c,36,50,62,23);text(c,"BAES",67,66,12);
            for(int x:new int[]{39,59,79,97})segment(c,x,79,x,100);
            arrow(c,90,123,232,123);text(c,"Évacuation",160,173,14);
        }else if(kind==14){
            box(c,100,12,120,42);text(c,"Événement",160,38,15);
            arrow(c,160,54,75,92);arrow(c,160,54,245,92);box(c,8,94,134,55);box(c,178,94,134,55);
            text(c,"ALARME",75,116,15);text(c,"Occupants",75,136,12);text(c,"ALERTE",245,116,15);text(c,"Secours",245,136,12);
        }else if(kind==15){
            segment(c,30,37,290,37);box(c,128,37,64,23);
            for(int i=0;i<3;i++)arrow(c,120+i*40,134,135+i*25,66);
            text(c,"Détecteur",160,24,14);text(c,"Phénomène détecté",160,164,14);
        }else if(kind==16){
            box(c,112,25,96,105);box(c,132,49,56,45);text(c,"DM",160,41,13);text(c,"ACTION",160,75,12);
            arrow(c,28,70,128,70);text(c,"Signalement manuel",160,158,14);
        }else if(kind==17){
            box(c,80,12,160,150);for(int i=0;i<5;i++){float x=96+i*26,y=142-i*24;segment(c,x,y,x+26,y);segment(c,x+26,y,x+26,y-24);}
            arrow(c,160,24,160,3);text(c,"Escalier protégé",160,180,14);
        }else if(kind==18){
            box(c,20,20,280,140);box(c,175,42,105,98);
            text(c,"Circulation",95,87,14);arrow(c,92,115,174,115);text(c,"EAS",227,80,20);text(c,"Mise à l’abri",227,102,12);
        }else if(kind==19){
            box(c,110,58,64,99);segment(c,142,58,142,33);segment(c,130,33,168,33);
            segment(c,168,33,201,52);segment(c,201,52,201,90);text(c,"Extincteur",142,179,14);text(c,"Diffuseur",247,91,13);
        }

        else if(kind==20){
            box(c,15,45,290,120);segment(c,115,45,115,25);segment(c,205,45,205,25);segment(c,115,25,205,8);
            for(int x:new int[]{130,160,190})arrow(c,x,100,x,19);
            arrow(c,2,145,73,145);text(c,"Amenée d’air",60,184,11);text(c,"Exutoire",245,29,12);text(c,"Fumées",245,92,12);
        }else if(kind==21){
            box(c,22,25,250,138);segment(c,272,46,300,22);arrow(c,192,60,308,40);arrow(c,2,142,78,142);
            text(c,"Ouvrant",220,17,13);text(c,"Fumées",130,64,13);text(c,"Amenée d’air",75,184,12);
        }else if(kind==22){
            box(c,10,26,88,49);box(c,116,26,88,49);box(c,222,26,88,49);
            text(c,"Commande",54,55,12);text(c,"Coffret",160,55,13);text(c,"Ventilateur",266,55,12);
            arrow(c,98,50,116,50);arrow(c,204,50,222,50);arrow(c,266,75,266,120);arrow(c,266,120,54,120);arrow(c,54,120,54,76);
            text(c,"Informations de surveillance",160,143,12);text(c,"Principe, non câblage",160,169,12);
        }else if(kind==23){
            box(c,135,12,50,150);segment(c,20,76,135,76);segment(c,185,76,300,76);segment(c,20,98,135,98);segment(c,185,98,300,98);box(c,128,67,64,40);
            text(c,"Paroi",160,31,13);text(c,"Conduit",73,63,12);text(c,"Traitement",249,119,12);arrow(c,225,112,192,99);text(c,"Continuité de la séparation",160,179,12);
        }else if(kind==24){
            box(c,12,30,135,126);box(c,173,30,135,126);box(c,147,30,26,126);text(c,"Volume A",80,76,15);text(c,"Volume B",240,76,15);
            arrow(c,80,112,140,112);text(c,"Séparation",160,177,13);
        }else if(kind==25){
            box(c,12,62,70,50);box(c,120,62,80,50);box(c,238,62,70,50);text(c,"Source",47,91,13);text(c,"Vanne",160,83,13);text(c,"surveillée",160,99,10);text(c,"Réseau",273,91,13);
            arrow(c,82,87,120,87);arrow(c,200,87,238,87);arrow(c,160,62,160,28);text(c,"Report d’état",160,20,13);text(c,"Disponibilité à vérifier",160,160,13);
        }else if(kind==26){
            segment(c,22,36,268,36);for(int x:new int[]{45,95,145,195,245}){segment(c,x,36,x,65);arrow(c,x,100,x,66);}
            segment(c,268,36,268,111);box(c,191,111,118,49);text(c,"Analyse",250,140,13);text(c,"Prélèvements d’air",112,126,12);text(c,"Réseau de prélèvement",160,18,13);
        }else if(kind==27){
            box(c,52,10,216,150);for(int y:new int[]{60,110})segment(c,52,y,268,y);for(int i=0;i<3;i++){text(c,"Niveau "+(3-i),100,39+i*50,12);box(c,151,17+i*50,108,36);text(c,"Volume "+(3-i),205,39+i*50,12);}
            text(c,"Exemple de repérage sur plan",160,180,12);
        }else if(kind==28){
            box(c,10,25,106,52);box(c,204,25,106,52);box(c,107,117,106,52);text(c,"Information",63,55,12);text(c,"PC",257,55,15);text(c,"Mission",160,147,13);
            arrow(c,116,51,204,51);arrow(c,257,77,213,117);arrow(c,107,143,63,77);text(c,"Retour factuel",62,161,10);
        }else if(kind==29){
            box(c,10,20,132,52);box(c,178,20,132,52);box(c,178,118,132,52);box(c,10,118,132,52);
            text(c,"Observer",76,51,14);text(c,"Tracer",244,51,14);text(c,"Transmettre",244,149,14);text(c,"Suivre",76,149,14);
            arrow(c,142,46,178,46);arrow(c,244,72,244,118);arrow(c,178,144,142,144);text(c,"Anomalie",160,100,12);
        }
        c.restore();
    }
}
