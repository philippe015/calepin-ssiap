package fr.philou.calepinssiap;
import java.util.*;
public class TerrainAcademyTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        check(TerrainAcademy.DATA.length==100,"100 cases");
        Set<String> titles=new HashSet<>();int[] count=new int[3];
        for(TerrainAcademy.Case c:TerrainAcademy.DATA){
            check(c.level==1||c.level==2,"level");count[c.level]++;
            check(titles.add(c.title),"duplicate");
            check(!c.prompt.isBlank()&&!c.explanation.isBlank(),"empty");
            check(c.choices.length==3&&new HashSet<>(Arrays.asList(c.choices)).size()==3&&c.correct>=0&&c.correct<3,"choices");
        }
        check(count[1]==50&&count[2]==50,"balanced");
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
        check(s.mistakes().size()==9&&s.totalFor(2)==10&&s.correctFor(2)==1&&s.totalFor(1)==0,"review and level stats");
        TerrainAcademy.Session retry=new TerrainAcademy.Session(s.mistakes());
        while(!retry.finished()){retry.answer(retry.current().correct);retry.next();}
        check(retry.grade()==20.0&&retry.mistakes().isEmpty()&&s.mistakes().size()==9,"retry isolated");
        check(TerrainAcademy.series(1,50,new Random(2)).size()==50,"intensive");
        check(TerrainAcademy.series(0,100,new Random(2)).size()==100,"all cases");
        System.out.println("PASS Terrain Academy : 100 cas, niveaux, séries uniques, score et verrouillage.");
    }
}
