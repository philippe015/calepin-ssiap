package fr.philou.calepinssiap;
import java.util.*;
public final class SsiProQcmTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiProQcm.DATA.length==60&&SsiProQcm.SCENARIOS.length==20);
        for(int i=0;i<20;i++)check(SsiProQcm.series(i,30,new Random(1)).size()==3);
        List<SsiProQcm.Question> all=SsiProQcm.series(-1,60,new Random(1));check(new HashSet<>(all).size()==60);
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
        check(progress.size()==3&&SsiProQcm.count(progress,1,null)==1&&SsiProQcm.count(progress,2,null)==2&&SsiProQcm.count(progress,0,null)==57);
        check(SsiProQcm.key(SsiProQcm.DATA[0]).equals("qcm-progress-01")&&SsiProQcm.key(SsiProQcm.DATA[44]).equals("qcm-progress-45"));
        check(SsiProQcm.review(progress,1).size()==1);progress.putAll(retry.updates());check(SsiProQcm.review(progress,1).isEmpty()&&SsiProQcm.count(progress,2,null)==3);
        check(SsiProQcm.count(progress,2,SsiProQcm.SCENARIOS[0])==3);
        check(SsiProQcm.key(SsiProQcm.DATA[59]).equals("qcm-progress-60"));
        check(SsiProQcm.DATA[44].scenario.equals("Formation et signal réel"));
        check(SsiProQcm.DATA[45].scenario.equals("Lecture du plan de zonage"));
        Map<String,Integer> mixed=new HashMap<>();
        mixed.put(SsiProQcm.key(SsiProQcm.DATA[0]),2);
        mixed.put(SsiProQcm.key(SsiProQcm.DATA[1]),1);
        mixed.put(SsiProQcm.key(SsiProQcm.DATA[59]),1);
        List<SsiProQcm.Question> adaptive=SsiProQcm.smartSeries(mixed,10,new Random(2));
        check(adaptive.size()==10&&new HashSet<>(adaptive).size()==10);
        check(SsiProQcm.state(mixed,adaptive.get(0))==1&&SsiProQcm.state(mixed,adaptive.get(1))==1);
        for(int i=2;i<10;i++)check(SsiProQcm.state(mixed,adaptive.get(i))==0);
        List<SsiProQcm.Question> complete=SsiProQcm.smartSeries(mixed,100,new Random(3));
        check(complete.size()==60&&new HashSet<>(complete).size()==60&&complete.get(59)==SsiProQcm.DATA[0]);
        for(SsiProQcm.Question item:SsiProQcm.DATA)mixed.put(SsiProQcm.key(item),2);
        check(SsiProQcm.smartSeries(mixed,10,new Random(4)).size()==10);
        Set<String> prompts=new HashSet<>();for(SsiProQcm.Question item:SsiProQcm.DATA)check(prompts.add(item.scenario+"|"+item.prompt));
        System.out.println("PASS: SSI Pro QCM, 20 scenarios, 60 questions, multiple answers, correction and retry");
    }
}
