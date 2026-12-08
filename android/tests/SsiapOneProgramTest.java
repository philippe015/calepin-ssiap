package fr.philou.calepinssiap;
import java.util.*;
public final class SsiapOneProgramTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        int[] counts={24,2,8,5,7,2},minutes={4020,360,1020,540,1080,1020};
        Set<String> ids=new HashSet<>(),questions=new HashSet<>();
        for(int p=0;p<=5;p++){check(SsiapOneProgram.count(p)==counts[p]);check(SsiapOneProgram.minutes(p)==minutes[p]);}
        for(SsiapOneProgram.Lesson l:SsiapOneProgram.LESSONS){
            check(l.part>=1&&l.part<=5&&l.sequence>=1&&l.sequence<=counts[l.part]);
            check(ids.add(l.id())&&questions.add(l.question)&&l.minutes>0&&l.course.length()>100&&!l.practice.isEmpty()&&!l.objective.isEmpty()&&!l.explanation.isEmpty());
            check(new HashSet<>(Arrays.asList(l.options())).size()==3);
            check(!ProfessionalSearch.search(l.title,"Cours SSIAP 1",30).isEmpty());
        }
        check(SsiapOneProgram.SOURCE.contains("LEGIARTI000049957983"));
        System.out.println("PASS: annexe II, 24 séquences, 4020 minutes, exercices et recherche");
    }
}
