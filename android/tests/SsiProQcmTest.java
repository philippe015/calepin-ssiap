package fr.philou.calepinssiap;
import java.util.*;
public final class SsiProQcmTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiProQcm.DATA.length==30&&SsiProQcm.SCENARIOS.length==10);
        for(int i=0;i<10;i++)check(SsiProQcm.series(i,30,new Random(1)).size()==3);
        List<SsiProQcm.Question> all=SsiProQcm.series(-1,30,new Random(1));check(new HashSet<>(all).size()==30);
        int multi=0;for(SsiProQcm.Question q:all){check(q.mask>0&&q.mask<(1<<q.choices.length)&&!q.explanation.isEmpty());if(q.multiple())multi++;}
        check(multi>0);
        SsiProQcm.Session s=new SsiProQcm.Session(SsiProQcm.series(0,3,new Random(1)));
        try{s.next();throw new AssertionError();}catch(IllegalStateException expected){}
        check(!s.answer(2));try{s.answer(1);throw new AssertionError();}catch(IllegalStateException expected){}
        s.next();check(s.current().multiple());check(s.answer(3));s.next();check(s.answer(2));s.next();
        check(s.finished()&&s.correct()==2&&s.mistakes().size()==1&&Math.abs(s.grade()-40.0/3)<0.001);
        check(s.report().contains("Réponse incorrecte")&&s.report().contains("Explication :"));
        SsiProQcm.Session retry=new SsiProQcm.Session(s.mistakes());check(retry.answer(1));retry.next();check(retry.grade()==20&&s.correct()==2);
        System.out.println("PASS: SSI Pro QCM, 10 scenarios, 30 questions, multiple answers, correction and retry");
    }
}
