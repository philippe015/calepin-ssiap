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
        "Ronde : suivi d’une anomalie",
        "Détecteur optique : diffusion lumineuse",
        "Détecteur thermique : principe",
        "Détection linéaire : trajet optique",
        "Boucle SSI et isolateurs",
        "Report déporté : flux d’information",
        "Diffuseur lumineux : visibilité",
        "Porte et retenue électromagnétique",
        "Ferme-porte : fermeture du vantail",
        "Porte à deux vantaux : ordre de fermeture",
        "Clapet coupe-feu et conduit",
        "Alimentation normale et secours du SSI",
        "Commande et retour de position",
        "Pompe incendie : chaîne hydraulique",
        "Réserve d’eau et réseau incendie",
        "RIA dans son coffret",
        "Fumées et perte de visibilité",
        "Flux thermique par rayonnement",
        "Transmission radio : boucle de confirmation",
        "Consigne : suivi des versions",
        "Évaluation : cycle pédagogique"};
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
        "Observer, tracer, transmettre et suivre selon les consignes ; une clôture exige les vérifications prévues.",
        "Des particules dans la chambre peuvent diffuser la lumière vers un récepteur. Principe simplifié, non schéma constructeur.",
        "Un capteur thermique analyse la température ou son évolution selon sa technologie. Les seuils dépendent du matériel.",
        "Un faisceau traverse un volume surveillé ; son atténuation peut être analysée. Exemple avec émetteur et récepteur distincts.",
        "Les isolateurs d’une boucle compatible peuvent limiter les effets d’un court-circuit. Dessin logique, non câblage.",
        "Un tableau de report restitue certaines informations de l’équipement principal selon son périmètre.",
        "Le signal lumineux doit pouvoir être perçu dans les conditions prévues. Le dessin ne représente pas une couverture réglementaire.",
        "Un dispositif de retenue peut maintenir une porte ouverte et la libérer selon la commande prévue. Ne pas caler la porte.",
        "Le ferme-porte contribue au mouvement de retour vers la fermeture. L’absence d’obstacle est essentielle.",
        "Selon la conception, le sélecteur coordonne l’ordre des vantaux. Exemple sans prescription de réglage.",
        "Le clapet contribue au maintien de la séparation dans une traversée de conduit selon sa conception.",
        "Deux sources peuvent alimenter un équipement selon son architecture. Un défaut secteur et un arrêt complet sont distincts.",
        "L’ordre émis et l’état remonté sont deux informations différentes. Un ordre ne démontre pas l’exécution.",
        "La pompe contribue à l’alimentation du réseau ; la surveillance peut fournir des indications distinctes de la disponibilité réelle.",
        "Une réserve participe à l’alimentation prévue du réseau. Le dessin ne fixe ni volume ni débit.",
        "Le coffret peut protéger le matériel selon l’installation. L’accès et la disponibilité doivent être préservés.",
        "Une couche de fumée réduit la visibilité et peut exposer à des produits toxiques ; ce dessin ne définit aucune zone sûre.",
        "Le rayonnement transfère de l’énergie sans contact direct. Le dessin n’indique pas de distance de sécurité.",
        "Un message, sa reformulation et la confirmation contribuent à limiter les incompréhensions.",
        "Identifier la version applicable et informer les personnes concernées permet de limiter l’usage de documents obsolètes.",
        "Observer, comparer aux critères, expliquer les écarts et réévaluer permettent de suivre les acquis."};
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
        {"Arrêté SSIAP — annexe II"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"Règlement ERP — cadre d’approfondissement"},
        {"INRS — prévention du risque incendie"},
        {"INRS — prévention du risque incendie"},
        {"Arrêté SSIAP — référentiel pédagogique"},
        {"Arrêté SSIAP — référentiel pédagogique"},
        {"Arrêté SSIAP — référentiel pédagogique"}};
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
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983"},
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
        {"https://www.inrs.fr/risques/incendie-lieu-travail/ce-qu-il-faut-retenir.html"},
        {"https://www.inrs.fr/risques/incendie-lieu-travail/ce-qu-il-faut-retenir.html"},
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983"},
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983"},
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983"}};
    private final int kind, ink, line;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean interactive=false;
    private float zoom=1f,panX=0f,panY=0f,lastX,lastY;
    void enableInteraction(){interactive=true;}
    void setDiagramZoom(float value){zoom=Math.max(1f,Math.min(3f,value));if(zoom==1f){panX=0;panY=0;}clampPan();invalidate();}
    float diagramZoom(){return zoom;}
    private void clampPan(){
        float fit=Math.min(getWidth()/320f,getHeight()/190f)*zoom;
        float maxX=Math.max(0,(320*fit-getWidth())/2f),maxY=Math.max(0,(190*fit-getHeight())/2f);
        panX=Math.max(-maxX,Math.min(maxX,panX));panY=Math.max(-maxY,Math.min(maxY,panY));
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);clampPan();}
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
        if(!interactive)return super.onTouchEvent(e);
        switch(e.getActionMasked()){
            case android.view.MotionEvent.ACTION_DOWN:lastX=e.getX();lastY=e.getY();return true;
            case android.view.MotionEvent.ACTION_MOVE:
                if(zoom>1f){panX+=e.getX()-lastX;panY+=e.getY()-lastY;clampPan();invalidate();}
                lastX=e.getX();lastY=e.getY();return true;
            case android.view.MotionEvent.ACTION_UP:performClick();return true;
            case android.view.MotionEvent.ACTION_CANCEL:return true;
            default:return true;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}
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
            case "ke-detecteur-optique": return 30;
            case "ke-detecteur-thermique": return 31;
            case "ke-detecteur-lineaire": return 32;
            case "ke-isolateur": return 33;
            case "ke-report-deporte": return 34;
            case "ke-diffuseur-visuel": return 35;
            case "ke-ventouse": return 36;
            case "ke-ferme-porte": return 37;
            case "ke-selecteur": return 38;
            case "clapet": return 39;
            case "ke-ultra-defaut-secteur": return 40;
            case "ke-ultra-retour-position": return 41;
            case "ke-sprinkleur-pompe": return 42;
            case "ke-reserve-eau": return 43;
            case "ke-ultra-ria-coffret": return 44;
            case "ke-ultra-opacite-fumees": return 45;
            case "ke-chaleur-flux": return 46;
            case "ke-radio-reception": return 47;
            case "ke-consigne-version": return 48;
            case "ke-evaluation-critere": return 49;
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
        float scale=Math.min(getWidth()/320f,getHeight()/190f)*zoom;
        c.save();c.clipRect(0,0,getWidth(),getHeight());c.translate((getWidth()-320*scale)/2+panX,(getHeight()-190*scale)/2+panY);c.scale(scale,scale);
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

        else if(kind==30){
            box(c,30,25,260,135);box(c,48,69,53,40);box(c,219,69,53,40);text(c,"Source",74,93,11);text(c,"Capteur",245,93,11);
            arrow(c,101,89,152,89);stroke();for(int i=0;i<5;i++)c.drawCircle(150+i*7,69+(i%3)*15,3,p);arrow(c,176,86,219,89);
            text(c,"Particules",160,49,12);text(c,"Chambre optique",160,179,13);
        }else if(kind==31){
            box(c,98,22,124,52);text(c,"Capteur",160,53,15);for(int i=0;i<4;i++)arrow(c,100+i*40,145,115+i*30,77);
            text(c,"Évolution thermique",160,169,13);
        }else if(kind==32){
            box(c,8,60,78,54);box(c,234,60,78,54);text(c,"Émetteur",47,90,12);text(c,"Récepteur",273,90,12);arrow(c,86,87,234,87);
            stroke();for(int i=0;i<6;i++)c.drawCircle(131+i*11,68+(i%3)*17,3,p);text(c,"Trajet optique",160,43,14);text(c,"Atténuation analysée",160,150,13);
        }else if(kind==33){
            box(c,15,35,290,112);box(c,36,20,74,38);box(c,210,20,74,38);text(c,"Isolateur",73,44,11);text(c,"Isolateur",247,44,11);
            for(int x:new int[]{73,160,247}){box(c,x-19,96,38,35);segment(c,x,58,x,96);}text(c,"Points surveillés",160,175,13);
            text(c,"Portion de boucle",160,79,11);
        }else if(kind==34){
            box(c,10,50,132,70);box(c,178,50,132,70);text(c,"Équipement",76,77,13);text(c,"principal",76,96,13);text(c,"Report",244,88,15);
            arrow(c,142,84,178,84);text(c,"Informations sélectionnées",160,151,12);
        }else if(kind==35){
            box(c,125,21,70,40);text(c,"Flash",160,46,14);for(int x:new int[]{50,90,160,230,270})arrow(c,160,65,x,128);
            box(c,190,98,20,48);text(c,"Obstacle",233,164,12);text(c,"Signal visible",75,164,12);
        }else if(kind==36){
            segment(c,35,25,35,155);segment(c,35,155,265,155);segment(c,35,155,150,45);box(c,138,32,48,26);text(c,"Retenue",225,42,12);
            arrow(c,222,90,162,132);text(c,"Vantail libéré",223,115,12);text(c,"Principe de fermeture",160,179,13);
        }else if(kind==37){
            box(c,36,28,248,128);segment(c,60,146,170,55);segment(c,60,42,170,55);box(c,54,31,55,20);
            arrow(c,194,85,241,139);text(c,"Ferme-porte",180,20,13);text(c,"Retour du vantail",160,178,13);
        }else if(kind==38){
            box(c,30,30,260,126);segment(c,160,30,160,156);box(c,110,15,100,26);text(c,"Sélecteur",160,33,12);
            text(c,"Vantail 1",95,92,14);text(c,"Vantail 2",225,92,14);arrow(c,95,120,149,120);arrow(c,225,120,171,120);text(c,"Ordre selon conception",160,178,12);
        }else if(kind==39){
            box(c,133,16,54,150);segment(c,15,65,305,65);segment(c,15,111,305,111);box(c,127,59,66,58);
            segment(c,145,65,175,111);text(c,"Paroi",160,37,12);text(c,"Conduit",68,54,13);text(c,"Clapet",240,139,13);arrow(c,224,132,180,110);
        }else if(kind==40){
            box(c,12,18,134,50);box(c,174,18,134,50);text(c,"Source normale",79,48,12);text(c,"Source secours",241,48,12);
            arrow(c,79,68,132,106);arrow(c,241,68,188,106);box(c,96,108,128,50);text(c,"Équipement SSI",160,138,13);
        }else if(kind==41){
            box(c,10,30,126,60);box(c,184,30,126,60);text(c,"Commande",73,64,14);text(c,"Organe",247,64,14);arrow(c,136,52,184,52);
            arrow(c,247,90,247,130);arrow(c,247,130,73,130);arrow(c,73,130,73,90);text(c,"Retour d’état",160,153,13);
        }else if(kind==42){
            box(c,10,70,70,48);text(c,"Source",45,99,13);stroke();c.drawCircle(160,94,33,p);arrow(c,142,110,178,78);arrow(c,80,94,127,94);arrow(c,193,94,240,94);
            box(c,240,70,70,48);text(c,"Réseau",275,99,12);text(c,"Pompe",160,146,14);text(c,"Surveillance",160,30,13);arrow(c,160,61,160,38);
        }else if(kind==43){
            box(c,22,35,116,115);for(int y:new int[]{78,95,112,129})segment(c,29,y,131,y);text(c,"Réserve",80,58,14);
            arrow(c,138,128,203,128);box(c,203,101,105,54);text(c,"Réseau",255,133,14);text(c,"Volume non dimensionné",160,179,12);
        }else if(kind==44){
            box(c,58,18,204,150);stroke();c.drawCircle(132,84,43,p);c.drawCircle(132,84,29,p);c.drawCircle(132,84,15,p);
            segment(c,175,84,220,123);box(c,215,120,22,10);text(c,"Coffret",160,14,12);text(c,"Tuyau",132,145,13);text(c,"Lance",218,151,12);
        }else if(kind==45){
            box(c,18,25,284,130);p.setColor(line);p.setStyle(Paint.Style.FILL);p.setAlpha(65);c.drawRect(20,27,300,91,p);p.setAlpha(255);
            text(c,"Fumées opaques",160,59,15);for(int x:new int[]{52,104,156,208,260})arrow(c,x,94,x,126);text(c,"Visibilité dégradée",160,148,13);text(c,"Aucune zone sûre présumée",160,178,12);
        }else if(kind==46){
            box(c,20,43,70,102);text(c,"Source",55,89,13);text(c,"chaude",55,108,12);
            for(int y:new int[]{57,83,109,135})arrow(c,96,y,231,y);box(c,231,43,69,102);text(c,"Objet",265,98,14);text(c,"Rayonnement",160,173,14);
        }else if(kind==47){
            box(c,10,25,122,50);box(c,188,25,122,50);text(c,"Émetteur",71,55,14);text(c,"Récepteur",249,55,14);arrow(c,132,50,188,50);
            arrow(c,249,75,249,117);arrow(c,249,117,71,117);arrow(c,71,117,71,75);text(c,"Reformulation",160,110,12);text(c,"Confirmation",160,163,14);
        }else if(kind==48){
            box(c,12,32,130,99);box(c,178,32,130,99);text(c,"Ancienne",77,68,14);text(c,"version",77,87,12);text(c,"Version",243,68,14);text(c,"applicable",243,87,12);arrow(c,142,82,178,82);text(c,"Identifier · diffuser · tracer",160,162,12);
        }else if(kind==49){
            box(c,8,18,130,52);box(c,182,18,130,52);box(c,182,118,130,52);box(c,8,118,130,52);
            text(c,"Observer",73,49,14);text(c,"Comparer",247,49,14);text(c,"Expliquer",247,149,14);text(c,"Réévaluer",73,149,14);arrow(c,138,44,182,44);arrow(c,247,70,247,118);arrow(c,182,144,138,144);arrow(c,73,118,73,70);
        }
        c.restore();
    }
}
