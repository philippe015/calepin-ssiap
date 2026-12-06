package fr.philou.calepinssiap;
import android.content.Context;
import android.graphics.*;
import android.view.View;
/** Three original schematic drawings; not installation plans. */
final class OralVisual extends View {
 private final int id;private final boolean dark;private final Paint p=new Paint(3);
 OralVisual(Context c,int id,boolean dark){super(c);this.id=id;this.dark=dark;setContentDescription(id==10?"Désenfumage par balayage : air neuf en partie basse, fumées extraites en partie haute":id==30?"SSI : détection, traitement, fonctions de mise en sécurité":"Moyens de secours : extinction, aide aux secours, service de sécurité, SSI et alarme, alerte");}
 static boolean supports(int id){return id==10||id==30||id==40;}
 private void text(Canvas c,String s,float x,float y,int color,float size){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
 private void rect(Canvas c,float x,float y,float w,float h,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRoundRect(x,y,x+w,y+h,6,6,p);}
 private void arrow(Canvas c,float x,float y,float x2,float y2,int color){p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawLine(x,y,x2,y2,p);double a=Math.atan2(y2-y,x2-x);c.drawLine(x2,y2,(float)(x2-10*Math.cos(a-.5)),(float)(y2-10*Math.sin(a-.5)),p);c.drawLine(x2,y2,(float)(x2-10*Math.cos(a+.5)),(float)(y2-10*Math.sin(a+.5)),p);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float scale=Math.min(getWidth()/320f,getHeight()/200f);c.translate((getWidth()-320*scale)/2,(getHeight()-200*scale)/2);c.scale(scale,scale);int fg=dark?0xffe2e8f0:0xff172554,bg=dark?0xff172234:0xffeaf1fa;rect(c,0,0,320,200,bg);
 if(id==10){text(c,"Désenfumage par balayage",160,20,fg,13);p.setColor(fg);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawRect(45,48,275,166,p);rect(c,47,50,226,40,0xff6b7280);text(c,"Fumées",160,75,0xffffffff,13);arrow(c,6,145,98,145,0xff0284c7);text(c,"Air neuf",51,132,fg,11);arrow(c,218,87,218,32,0xffdc2626);text(c,"Extraction",264,38,fg,10);rect(c,135,125,40,40,0xffea580c);text(c,"Feu",155,151,0xffffffff,12);text(c,"Schéma de principe — non contractuel",160,190,fg,10);}
 else if(id==30){text(c,"Chaîne fonctionnelle du SSI",160,20,fg,14);String[] names={"Détection / signalement","Traitement des informations","Fonctions de mise en sécurité"};int[] colors={0xff075985,0xff6d28d9,0xff047857};for(int i=0;i<3;i++){rect(c,25,30+i*53,270,37,colors[i]);text(c,names[i],160,53+i*53,0xffffffff,12);if(i<2)arrow(c,160,67+i*53,160,82+i*53,fg);}text(c,"Selon la configuration du SSI",160,193,fg,10);}
 else{text(c,"Moyens de secours — ERP",160,19,fg,14);String[] names={"Extinction","Aide à l'action des secours","Service de sécurité incendie","SSI et dispositifs d'alarme","Système d'alerte"};int[] colors={0xffb91c1c,0xff075985,0xff047857,0xff6d28d9,0xff92400e};for(int i=0;i<5;i++){rect(c,17,28+i*29,286,24,colors[i]);text(c,names[i],160,44+i*29,0xffffffff,12);}text(c,"MS 1 — dispositions selon établissement",160,190,fg,10);}
 c.restore();}
}
