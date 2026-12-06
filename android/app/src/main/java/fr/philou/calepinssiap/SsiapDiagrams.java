package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Offline, accessible native equivalents of the three diagrams on presentation/fiches.html. */
final class SsiapDiagrams extends View {
    static final String[] TITLES={"Triangle du feu","SSI de catégorie A","Classement ERP"};
    static final String[] DESCRIPTIONS={
        "Combustible + comburant + source d’inflammation (énergie d’activation) : trois conditions nécessaires au déclenchement de la combustion.",
        "Le SDI détecte et transmet les informations incendie ; le SMSI assure les fonctions de mise en sécurité prévues. Schéma de principe, non schéma de câblage.",
        "Type : activité. Catégorie : effectif selon les règles de classement. En 5e catégorie, le seuil de public dépend du type ; le personnel n’entre pas dans le classement."};
    static final String[][] REFERENCES={
        {"Arrêté du 2 mai 2005, annexe II — référentiel SSIAP 1","INRS — conditions de survenue (ressource pédagogique)"},
        {"Arrêté du 25 juin 1980, MS 53 — principes du SSI","MS 56 — détection incendie","MS 59 — mise en sécurité incendie"},
        {"Arrêté du 25 juin 1980, GN 1 — classement ERP","CCH, R. 143-19 — catégories et effectifs"}};
    static final String[][] URLS={
        {"https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000049957983","https://www.inrs.fr/risques/incendie-lieu-travail/ce-qu-il-faut-retenir.html"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317726","https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000020317738","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000020317740"},
        {"https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000045143487","https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000043818977"}};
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
            default: return -1;
        }
    }
    private void stroke(){p.setColor(line);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);}
    private void box(Canvas c,float x,float y,float w,float h){stroke();c.drawRoundRect(x,y,x+w,y+h,8,8,p);}
    private void segment(Canvas c,float x,float y,float x2,float y2){stroke();c.drawLine(x,y,x2,y2,p);}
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
        }else{
            box(c,87,12,146,42);text(c,"CLASSEMENT ERP",160,38,13);
            segment(c,160,54,160,74);segment(c,78,74,242,74);segment(c,78,74,78,94);segment(c,242,74,242,94);
            box(c,12,94,132,62);box(c,176,94,132,62);
            text(c,"TYPE",78,119,16);text(c,"Activité",78,139,13);
            text(c,"CATÉGORIE",242,119,16);text(c,"Effectif",242,139,13);
        }
        c.restore();
    }
}
