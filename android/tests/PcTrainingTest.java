package fr.philou.calepinssiap;

import java.nio.file.*;
import java.util.*;

public final class PcTrainingTest {
    static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args) throws Exception {
        Set<String> assets=new HashSet<>(),questions=new HashSet<>();
        for(PcSimulator.Scenario s:PcSimulator.DATA){
            PcTraining.Session training=new PcTraining.Session(s,false,null,1000);
            PcTraining.Session exam=new PcTraining.Session(s,true,null,1000);
            StringBuilder expectedJournal=new StringBuilder();
            int critical=0;
            for(int i=0;i<s.steps.length;i++){
                PcTraining.Scene scene=training.scenes[i];
                check(assets.add(scene.asset)&&questions.add(scene.question));
                check(!scene.fact.equals(scene.assumption)&&!scene.caption.isEmpty()&&!scene.source.isEmpty());
                byte[] bytes=Files.readAllBytes(Paths.get("android/app/src/main/assets",scene.asset));
                check(bytes.length>1000&&new String(bytes,8,4,"US-ASCII").equals("WEBP"));
                PcSimulator.Step step=s.steps[i];
                if(step.critical)critical++;
                check(!training.decide(i,"unknown",1200));
                check(training.decide(i,step.wrong1,62000));
                check(!training.decide(i,step.correct,62001));
                check(training.needsRadio(i)&&!training.canAdvance(i));
                check(!training.transmit(i,scene.assumption)&&!training.canAdvance(i));
                check(training.transmit(i,scene.fact)&&training.canAdvance(i));
                check(!training.transmit(i,scene.fact)&&training.radioAttempts[i]==2);
                check(training.journal().contains("T+01:01")&&training.journal().contains(scene.fact));
                check(exam.decide(i,step.wrong2,2000));
                check(!exam.needsRadio(i)&&exam.canAdvance(i));
                expectedJournal.append("T+00:01 · ").append(scene.source).append("\n")
                    .append(step.signal).append("\n").append(step.event)
                    .append("\nDécision : ").append(step.wrong2).append("\n\n");
                check(exam.journal().equals(expectedJournal.toString()));
                if(i+1<s.steps.length){training.cursor++;exam.cursor++;}
            }
            check(training.critical==critical&&training.correct==0&&training.missed().length==4);
            check(exam.critical==critical&&exam.answered()==4);
            PcTraining.Session timed=new PcTraining.Session(s,true,null,2000);
            check(timed.decide(0,s.steps[0].correct,1201999));
            timed.cursor++;
            check(!timed.decide(1,s.steps[1].correct,1202000)&&timed.expired(1202000));
            check(Arrays.equals(timed.missed(),new int[]{1,2,3}));
            PcTraining.Session retry=new PcTraining.Session(s,true,timed.missed(),0);
            check(!retry.exam&&retry.review&&retry.total()==3&&!retry.expired(1300000));
            check(retry.index()==1&&!retry.decide(0,s.steps[0].correct,1000));
            for(int i:retry.order){
                check(retry.decide(i,s.steps[i].correct,1300000));
                check(!retry.needsRadio(i)&&retry.canAdvance(i));
                if(i!=3)retry.cursor++;
            }
            check(retry.missed().length==0&&retry.correct==3&&timed.correct==1);
        }
        check(assets.size()==32&&questions.size()==32);
        System.out.println("PASS : 32 scènes, relances et corrections, examen sans indice, expiration et reprise ciblée");
    }
}
