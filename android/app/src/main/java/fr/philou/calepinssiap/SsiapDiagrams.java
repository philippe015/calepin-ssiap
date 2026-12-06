package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Offline, accessible native equivalents of the three diagrams on presentation/fiches.html. */
final class SsiapDiagrams extends View {
    static final String[] TITLES={"Triangle du feu","SSI de catégorie A","Classement ERP","Désenfumage","Compartimentage","CMSI","DAS","RIA"};
    static final String[] DESCRIPTIONS={
        "Combustible + comburant + source d’inflammation (énergie d’activation) : trois conditions nécessaires au déclenchement de la combustion.",
        "Le SDI détecte et transmet les informations incendie ; le SMSI assure les fonctions de mise en sécurité prévues. Schéma de principe, non schéma de câblage.",
        "Type : activité. Catégorie : effectif selon les règles de classement. En 5e catégorie, le seuil de public dépend du type ; le personnel n’entre pas dans le classement.",
        "Principe : amenée d’air et extraction de fumées, naturelles ou mécaniques selon la conception.",
        "Une séparation résistante au feu et des communications protégées limitent la propagation. Les exigences varient selon le bâtiment.",
        "Le CMSI traite les informations et commande les fonctions de sécurité prévues.",
        "Un dispositif actionné de sécurité change d’état pour participer à une fonction de mise en sécurité : porte, clapet ou volet par exemple.",
        "Le robinet d’incendie armé est un moyen de secours alimenté en eau, avec tuyau et diffuseur. Utilisation selon formation et consignes."};
    static final String[][] REFERENCES={
        {"Arrêté du 2 mai 2005, annexe II — référentiel SSIAP 1","INRS — conditions de survenue (ressource pédagogique)"},
        {"Arrêté du 25 juin 1980, MS 53 — principes du SSI","MS 56 — détection incendie","MS 59 — mise en sécurité incendie"},
        {"Arrêté du 25 juin 1980, GN 1 — classement ERP","CCH, R. 143-19 — catégories et effectifs"},
        {"DF 1 — objectif","DF 2 — dossier"}, {"CO 25 — compartiments"}, {"MS 59 — mise en sécurité (cadre général)"}, {"MS 53 — fonctions du SSI (cadre général)"}, {"MS 14 à MS 17 — RIA"}};
    static final String[][] URLS={
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983","https://www.inrs.fr/risques/incendie-lieu-travail/ce-qu-il-faut-retenir.html"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317726","https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000020317738","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317740"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000045143487","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000043818977"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020304549","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020304550"}, {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020304244"}, {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317740"}, {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317726"}, {"https://www.legifrance.gouv.fr/codes/section_lc/JORFTEXT000000290033/LEGISCTA000020317640/"}};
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
        }
        c.restore();
    }
}
