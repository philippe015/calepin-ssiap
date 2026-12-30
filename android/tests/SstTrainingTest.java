package fr.philou.calepinssiap;

import java.util.*;

public class SstTrainingTest {
    public static void main(String[] args){
        Set<String> prompts=new HashSet<>();
        Set<Integer> covered=new HashSet<>();
        if(SstTraining.LESSONS.length!=16 || SstTraining.QUESTIONS.length!=200 || SstTraining.SCENES.length!=20 || SstTraining.FIRST_CASE+SstTraining.SCENES.length*SstTraining.STEPS>200)throw new AssertionError();
        if(SstTraining.VISUALS.length!=SstTraining.LESSONS.length)throw new AssertionError();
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
