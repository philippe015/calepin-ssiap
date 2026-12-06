package fr.philou.calepinssiap;
import java.util.*;
public class OralAcademyTest {
 public static void main(String[] args){
  if(OralAcademy.DATA.length!=60)throw new AssertionError("60 sujets attendus");
  Set<String> used=new HashSet<>(),titles=new HashSet<>();Random rng=new Random(42);
  for(int i=0;i<60;i++){int id=OralAcademy.draw(used,rng);if(id<0||!used.add(""+id)||!titles.add(OralAcademy.title(id)))throw new AssertionError("Doublon");if(!OralAcademy.course(id).contains("Corrigé :"))throw new AssertionError("Corrigé");}
  if(OralAcademy.draw(used,rng)!=-1)throw new AssertionError("Fin de série");
 }
}