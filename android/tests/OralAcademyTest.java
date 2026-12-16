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
  for(int id=0;id<300;id++){OralQuiz.Item item=new OralQuiz.Item(id,rng);if(item.options.size()<2||new HashSet<>(item.options).size()!=item.options.size()||Collections.frequency(item.options,item.correct)!=1||item.options.stream().filter(item::isCorrect).count()!=1)throw new AssertionError("QCU "+id);if(!item.explanation.equals(OralAcademyPro.questions(id/5)[id%5][1]))throw new AssertionError("Corrigé "+id);}
  for(int id=0;id<60;id++){final int subject=id;List<Integer> s=OralQuiz.series(subject,5,null,rng);if(s.size()!=5||s.stream().anyMatch(x->x/5!=subject))throw new AssertionError("Sujet");}
  List<Integer> all=OralQuiz.series(-1,300,null,rng);if(all.size()!=300||new HashSet<>(all).size()!=300)throw new AssertionError("Doublon QCM");
  if(OralQuiz.series(-1,40,null,rng).size()!=40||OralQuiz.series(-1,20,null,rng).size()!=20||OralQuiz.series(-1,300,new HashSet<>(Arrays.asList("1","9")),rng).size()!=2||OralQuiz.score(3,5)!=12.0)throw new AssertionError("Séries/score");
  if(OralExam.TOTAL!=330)throw new AssertionError("330 questions");
  for(int id=0;id<OralExam.TOTAL;id++){OralExam.Item item=new OralExam.Item(id,rng);if(item.subject<0||item.subject>=60||new HashSet<>(item.options).size()!=item.options.size()||!item.options.containsAll(item.correct)||!item.matches(item.correct)||item.matches(Collections.emptySet()))throw new AssertionError("Item "+id);if(id>=300&&(!item.multiple()||item.matches(Collections.singleton(item.correct.iterator().next()))||item.matches(new HashSet<>(item.options))))throw new AssertionError("Multiple "+id);}
  Set<String> images=new HashSet<>();
  for(int id=0;id<OralExam.TOTAL;id++){
   OralExam.Item item=new OralExam.Item(id,rng);
   OralImage scene=OralImage.forItem(item);
   if(scene==null||scene.description.trim().isEmpty())throw new AssertionError("Illustration "+id);
   if(scene!=OralImage.forItem(new OralExam.Item(id,rng)))throw new AssertionError("Illustration instable "+id);
   images.add(scene.asset);
  }
  if(images.size()!=OralImage.values().length)throw new AssertionError("Illustration inutilisée ou dupliquée");
  for(String image:images){
   java.io.File file=new java.io.File("android/app/src/main/assets",image);
   if(!file.isFile()||file.length()<12)throw new AssertionError("Image absente "+image);
  }
  if(OralImage.forItem(new OralExam.Item(32,rng))!=OralImage.MAGASIN ||
     OralImage.forItem(new OralExam.Item(33,rng))!=OralImage.HOTEL ||
     OralImage.forItem(new OralExam.Item(326,rng))!=OralImage.TETE)throw new AssertionError("Contexte visuel");
  System.out.println("Oral Academy : "+OralExam.TOTAL+" questions, "+images.size()+" illustrations locales");
  List<Integer> mix=OralExam.series(-1,40,null,true,rng);if(mix.size()!=40||new HashSet<>(mix).size()!=40||mix.stream().filter(x->x>=300).count()!=10)throw new AssertionError("Mixte");
  if(OralExam.series(-1,330,new HashSet<>(Arrays.asList("0","329")),true,rng).size()!=2||OralExam.series(-1,330,null,false,rng).size()!=300||OralExam.secondsLeft(30000,29999)!=1||OralExam.secondsLeft(30000,30000)!=0)throw new AssertionError("Erreurs et chrono");
 }
}