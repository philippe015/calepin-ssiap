package fr.philou.calepinssiap;
import java.util.*;
/** Pure rules shared by the Android rounds module and JVM tests. */
final class RoundRules {
    static final String[] CHECKS={"Dégagements","Portes et compartimentage","Éclairage de sécurité","Moyens de secours","Signalisation et SSI","Autre contrôle"};
    static final String[] RESULTS={"Conforme","Anomalie","Non contrôlé"};
    static final String[] PRIORITIES={"Faible","Modérée","Élevée","Critique"};
    static final String[] STATES={"Ouverte","En cours","Résolue"};
    static final String NOTICE="Carnet personnel : utiliser uniquement avec l’autorisation de l’employeur. Ne remplace pas le registre, les consignes ni le système de pointage officiel. Ne pas enregistrer de données sensibles. Un QR photographié ou saisi ne prouve pas une présence physique.";
    static String token(String id,int point){return "CALEPIN-ROUND:"+id+":"+(point+1);}
    static boolean matches(String id,int point,String raw){return raw!=null&&token(id,point).equals(raw.trim());}
    static String clean(String value,int max){String s=value==null?"":value.trim();return s.length()<=max?s:s.substring(0,max);}
    static boolean validPoint(String place,String check){return !clean(place,120).isEmpty()&&!clean(check,160).isEmpty();}
    static boolean validResult(int result,String note){return result>=0&&result<RESULTS.length&&(result==0||!clean(note,600).isEmpty());}
    static boolean validTransition(String from,String to,String note){return Arrays.asList(STATES).contains(from)&&Arrays.asList(STATES).contains(to)&&!from.equals(to)&&!clean(note,600).isEmpty();}
    static int percent(int checked,int total){return total<=0?0:(int)Math.round(100.0*Math.max(0,Math.min(checked,total))/total);}
}
