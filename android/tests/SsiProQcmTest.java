package fr.philou.calepinssiap;
import java.util.*;
public final class SsiProQcmTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiProQcm.DATA.length==45&&SsiProQcm.SCENARIOS.length==15);
        for(int i=0;i<15;i++)check(SsiProQcm.series(i,30,new Random(1)).size()==3);
        List<SsiProQcm.Question> all=SsiProQcm.series(-1,45,new Random(1));check(new HashSet<>(all).size()==45);
        int multi=0;for(SsiProQcm.Question q:all){check(q.mask>0&&q.mask<(1<<q.choices.length)&&!q.explanation.isEmpty());if(q.multiple())multi++;}
        check(multi>0);
        SsiProQcm.Session s=new SsiProQcm.Session(SsiProQcm.series(0,3,new Random(1)));
        try{s.next();throw new AssertionError();}catch(IllegalStateException expected){}
        check(!s.answer(2));try{s.answer(1);throw new AssertionError();}catch(IllegalStateException expected){}
        s.next();check(s.current().multiple());check(s.answer(3));s.next();check(s.answer(2));s.next();
        check(s.finished()&&s.correct()==2&&s.mistakes().size()==1&&Math.abs(s.grade()-40.0/3)<0.001);
        check(s.report().contains("Réponse incorrecte")&&s.report().contains("Explication :"));
        SsiProQcm.Session retry=new SsiProQcm.Session(s.mistakes());check(retry.answer(1));retry.next();check(retry.grade()==20&&s.correct()==2);
        Map<String,Integer> progress=s.updates();
        check(progress.size()==3&&SsiProQcm.count(progress,1,null)==1&&SsiProQcm.count(progress,2,null)==2&&SsiProQcm.count(progress,0,null)==42);
        check(SsiProQcm.key(SsiProQcm.DATA[0]).equals("qcm-progress-01")&&SsiProQcm.key(SsiProQcm.DATA[44]).equals("qcm-progress-45"));
        check(SsiProQcm.review(progress,1).size()==1);progress.putAll(retry.updates());check(SsiProQcm.review(progress,1).isEmpty()&&SsiProQcm.count(progress,2,null)==3);
        check(SsiProQcm.count(progress,2,SsiProQcm.SCENARIOS[0])==3);
        System.out.println("PASS: SSI Pro QCM, 15 scenarios, 45 questions, multiple answers, correction and retry");
    }
}
