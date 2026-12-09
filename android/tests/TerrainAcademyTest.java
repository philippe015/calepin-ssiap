package fr.philou.calepinssiap;
import java.util.*;
public class TerrainAcademyTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        check(TerrainAcademy.DATA.length==40,"40 cases");
        Set<String> titles=new HashSet<>();int[] count=new int[3];
        for(TerrainAcademy.Case c:TerrainAcademy.DATA){
            check(c.level==1||c.level==2,"level");count[c.level]++;
            check(titles.add(c.title),"duplicate");
            check(!c.prompt.isBlank()&&!c.explanation.isBlank(),"empty");
            check(c.choices.length==3&&new HashSet<>(Arrays.asList(c.choices)).size()==3&&c.correct>=0&&c.correct<3,"choices");
        }
        check(count[1]==20&&count[2]==20,"balanced");
        List<TerrainAcademy.Case> list=TerrainAcademy.series(2,10,new Random(42));
        check(list.size()==10&&new HashSet<>(list).size()==10&&list.stream().allMatch(c->c.level==2),"series");
        TerrainAcademy.Session s=new TerrainAcademy.Session(list);
        try{s.next();throw new AssertionError("advance without answer");}catch(IllegalStateException expected){}
        check(s.answer(s.current().correct),"correct");
        try{s.answer(0);throw new AssertionError("double answer");}catch(IllegalStateException expected){}
        check(s.answeredCount()==1,"answered");
        s.next();
        while(!s.finished()){s.answer((s.current().correct+1)%3);s.next();}
        check(s.correct()==1&&s.answeredCount()==10&&s.grade()==2.0,"score");
        System.out.println("PASS Terrain Academy : 40 cas, niveaux, séries uniques, score et verrouillage.");
    }
}
