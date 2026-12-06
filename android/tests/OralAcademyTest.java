package fr.philou.calepinssiap;
import java.util.*;
public class OralAcademyTest {
 public static void main(String[] args){
  if(OralAcademy.DATA.length!=60)throw new AssertionError("60 sujets attendus");
  Set<String> used=new HashSet<>(),titles=new HashSet<>();Random rng=new Random(42);
  for(int i=0;i<60;i++){int id=OralAcademy.draw(used,rng);if(id<0||!used.add(""+id)||!titles.add(OralAcademy.title(id)))throw new AssertionError("Doublon");if(!OralAcademy.course(id).contains("Corrigé :"))throw new AssertionError("Corrigé");}
  if(OralAcademy.draw(used,rng)!=-1)throw new AssertionError("Fin de série");
  int count=0,diagrams=0;Set<String> unique=new HashSet<>();
  if(OralAcademyPro.EXTRA.length!=60)throw new AssertionError("60 banques attendues");
  for(int id=0;id<60;id++){String[][] qs=OralAcademyPro.questions(id);if(qs.length!=5)throw new AssertionError("5 questions");for(String[] q:qs){if(q[0].trim().isEmpty()||q[1].trim().isEmpty()||!unique.add(id+":"+q[0].trim()))throw new AssertionError("Question vide ou répétée "+id);count++;}if(!OralAcademyPro.diagram(id).isEmpty())diagrams++;if(!OralAcademyPro.export(id).contains(qs[4][1])||OralAcademyPro.script(id).length()<250||OralAcademyPro.script(id).length()>3500)throw new AssertionError("Contenu "+id);}
  if(count!=300||diagrams!=19)throw new AssertionError("Banque PRO "+count+" / "+diagrams);
 }
}