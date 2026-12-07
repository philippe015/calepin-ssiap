package fr.philou.calepinssiap;
import java.util.*;
public final class ExpertExamRulesTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(ExpertExamRules.questions(1)==30&&ExpertExamRules.questions(2)==40);
        check(ExpertExamRules.durationMs(1)==1800000&&ExpertExamRules.durationMs(2)==2400000);
        check(ExpertExamRules.writtenThreshold(18,30)&&!ExpertExamRules.writtenThreshold(17,30));
        check(ExpertExamRules.writtenThreshold(24,40)&&!ExpertExamRules.writtenThreshold(23,40));
        check(ExpertExamRules.grade(24,40)==12&&ExpertExamRules.grade(30,30)==20);
        check(ExpertExamRules.correct(new HashSet<>(Arrays.asList(0,2)),new HashSet<>(Arrays.asList(2,0))));
        check(!ExpertExamRules.correct(new HashSet<>(Arrays.asList(0,2)),Collections.singleton(0)));
        check(!ExpertExamRules.correct(Collections.singleton(0),Collections.emptySet()));
        for(int n:new int[]{30,40}){List<Integer> draw=ExpertExamRules.draw(100,n,new Random(n));check(draw.size()==n&&new HashSet<>(draw).size()==n);for(int i:draw)check(i>=0&&i<100);}
        boolean rejected=false;try{ExpertExamRules.draw(29,30,new Random(1));}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        System.out.println("PASS: formats SSIAP 1/2, durée, seuil, réponses multiples et tirage unique");
    }
}
