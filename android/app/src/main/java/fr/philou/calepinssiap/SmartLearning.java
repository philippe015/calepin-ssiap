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
 static List<Card> cards(int level){
  List<Card> a=new ArrayList<>();
  for(int l=1;l<=2;l++){if(level!=0&&level!=l)continue;
   for(SsiapOneProgram.Lesson x:l==1?SsiapOneProgram.LESSONS:SsiapTwoProgram.LESSONS){
    String id=l+"-"+x.id();a.add(new Card(l,id+"-0",x.title,x.question,x.correct,x.explanation));
    if(l==1){SsiapOneChapters.Quiz[] qs=SsiapOneChapters.forId(x.id()).questions;for(int i=0;i<qs.length;i++){SsiapOneChapters.Quiz q=qs[i];a.add(new Card(l,id+"-"+(i+1),x.title,q.question,q.correct,q.explanation));}}
   }
  }
  return a;
 }
 static boolean validKey(String key){for(Card c:cards(0))if(key.equals("smart-"+c.id))return true;return false;}
 static List<Card> due(List<Card> cards,Map<String,State> states,int today){
  List<Card> result=new ArrayList<>();
  for(Card c:cards)if(states.getOrDefault(c.id,State.empty()).due<=today)result.add(c);
  result.sort(Comparator.comparingInt((Card c)->{State s=states.getOrDefault(c.id,State.empty());return s.seen>0&&s.stage==0?0:s.seen==0?1:2;}).thenComparingInt(c->states.getOrDefault(c.id,State.empty()).due));return result;
 }
 static final String[][] GLOSSARY={
 {"ERP","Établissement recevant du public"},{"IGH","Immeuble de grande hauteur"},{"SSI","Système de sécurité incendie"},{"SDI","Système de détection incendie"},{"SMSI","Système de mise en sécurité incendie"},{"CMSI","Centralisateur de mise en sécurité incendie"},{"DAS","Dispositif actionné de sécurité"},{"ECS","Équipement de contrôle et de signalisation"},{"DM","Déclencheur manuel"},{"DA","Détecteur automatique"},{"ZD","Zone de détection"},{"ZA","Zone d’alarme"},{"ZS","Zone de mise en sécurité"},{"ZC","Zone de compartimentage"},{"ZF","Zone de désenfumage"},{"UGA","Unité de gestion d’alarme"},{"US","Unité de signalisation"},{"UCMC","Unité de commande manuelle centralisée"},{"BAES","Bloc autonome d’éclairage de sécurité"},{"RIA","Robinet d’incendie armé"},{"UP","Unité de passage"},{"PC","Poste de sécurité"},{"GTC","Gestion technique centralisée"},{"UAE","Unité d’aide à l’exploitation"},{"R","Capacité portante (résistance au feu)"},{"E","Étanchéité au feu"},{"I","Isolation thermique"},{"SSIAP","Service de sécurité incendie et d’assistance à personnes"},{"CCH","Code de la construction et de l’habitation"},{"CCN","Convention collective nationale"},{"IDCC","Identifiant de convention collective"},{"SST","Sauveteur secouriste du travail"}
 };
}
