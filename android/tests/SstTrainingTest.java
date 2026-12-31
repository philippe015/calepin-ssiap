package fr.philou.calepinssiap;

import java.util.*;

public class SstTrainingTest {
    public static void main(String[] args){
        Set<String> prompts=new HashSet<>();
        Set<Integer> covered=new HashSet<>();
        if(SstTraining.LESSONS.length!=16 || SstTraining.QUESTIONS.length!=240 || SstTraining.SCENES.length!=20 || SstTraining.FIRST_CASE+SstTraining.SCENES.length*SstTraining.STEPS>200)throw new AssertionError();
        if(SstTraining.VISUALS.length!=SstTraining.LESSONS.length)throw new AssertionError();
        if(SstTraining.PLS_STEPS.length!=14 || SstTraining.PLS_SITUATIONS.length!=10 || SstTraining.PLS_SCENES.length!=8)throw new AssertionError();
        if(SstTraining.PLS_FIRST_CASE!=200 || SstTraining.PLS_FIRST_CASE+SstTraining.PLS_SCENES.length*SstTraining.PLS_STEPS_PER_SCENE>SstTraining.QUESTIONS.length)throw new AssertionError();
        if(SstTraining.PLS_SOURCE.isBlank() || !SstTraining.PLS_SOURCE.contains("INRS"))throw new AssertionError();
        for(int i=0;i<SstTraining.PLS_STEPS.length;i++){
            SstTraining.PlsStep s=SstTraining.PLS_STEPS[i];
            if(s.order!=i+1 || s.phase.isBlank() || s.action.isBlank() || s.rationale.isBlank())throw new AssertionError("PLS step "+i);
        }
        Set<String> sitTitles=new HashSet<>();
        for(SstTraining.PlsSituation sit:SstTraining.PLS_SITUATIONS){
            if(sit.title.isBlank()||sit.context.isBlank()||sit.conduct.isBlank()||sit.vigilance.isBlank()||sit.sourceRef.isBlank()||!sitTitles.add(sit.title))
                throw new AssertionError(sit.title);
        }
        for(String sc:SstTraining.PLS_SCENES)if(sc.isBlank())throw new AssertionError();
        for(SstTraining.Visual v:SstTraining.VISUALS)
            if(v.caption.isBlank()||v.prompt.isBlank()||v.explanation.isBlank()||!prompts.add(v.prompt))throw new AssertionError();
        for(SstTraining.Question q:SstTraining.QUESTIONS){
            SstTraining.Lesson l=SstTraining.LESSONS[q.lesson];
            if(l.paragraphs.length!=3 || l.title.isBlank() || q.reason.isBlank() || !prompts.add(q.prompt))
                throw new AssertionError(q.prompt);
            Set<String> choices=new HashSet<>(Arrays.asList(q.answers));
            if(choices.size()!=3 || !choices.contains(q.correct))throw new AssertionError(q.prompt);
            covered.add(q.lesson);
        }
        if(covered.size()!=SstTraining.LESSONS.length)throw new AssertionError();
    }
}
