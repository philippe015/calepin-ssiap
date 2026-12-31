package fr.philou.calepinssiap;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public final class SstTrainingTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(SstTraining.LESSONS.length==16);
        check(SstTraining.VISUALS.length==SstTraining.LESSONS.length);
        check(SstTraining.SCENES.length==20);
        check(SstTraining.PLS_STEPS.length==14);
        check(SstTraining.PLS_SITUATIONS.length==10);
        check(SstTraining.PLS_SCENES.length==8);
        check(SstTraining.PLS_QUESTION_COUNT==40);
        check(SstTraining.QUESTIONS.length==272);
        check(SstTraining.FIRST_CASE+SstTraining.SCENES.length*SstTraining.STEPS<=SstTraining.PLS_FIRST_CASE);
        check(SstTraining.PLS_FIRST_CASE+SstTraining.PLS_SCENES.length*SstTraining.PLS_STEPS_PER_SCENE<=SstTraining.PLS_FIRST_CASE+SstTraining.PLS_QUESTION_COUNT);
        check(SstTraining.PLS_FIRST_CASE+SstTraining.PLS_QUESTION_COUNT<=SstTraining.QUESTIONS.length);
        check(SstTraining.INITIAL_HOURS==14);
        check(SstTraining.MAC_HOURS==7);
        check(SstTraining.MAC_VALIDITY_MONTHS==24);
        check(SstTraining.COMPETENCES.length==6);
        check(SstTraining.CRITERIA.length==18);

        for(int i=0;i<SstTraining.PLS_STEPS.length;i++){
            SstTraining.PlsStep s=SstTraining.PLS_STEPS[i];
            check(s.order==i+1&&!s.phase.isEmpty()&&!s.action.isEmpty()&&!s.rationale.isEmpty());
        }
        for(SstTraining.PlsSituation sit:SstTraining.PLS_SITUATIONS){
            check(!sit.title.isEmpty()&&!sit.context.isEmpty()&&!sit.conduct.isEmpty()&&!sit.vigilance.isEmpty()&&!sit.sourceRef.isEmpty());
        }
        Set<String> prompts=new HashSet<>();
        for(SstTraining.Lesson l:SstTraining.LESSONS)check(!l.title.isEmpty()&&l.paragraphs.length>=3);
        for(SstTraining.Visual v:SstTraining.VISUALS)check(!v.caption.isEmpty()&&!v.prompt.isEmpty()&&!v.explanation.isEmpty());
        for(SstTraining.Question q:SstTraining.QUESTIONS){
            check(q.lesson>=0&&q.lesson<SstTraining.LESSONS.length);
            check(!q.prompt.isEmpty()&&prompts.add(q.prompt));
            check(!q.correct.isEmpty()&&!q.reason.isEmpty()&&q.answers.length==3);
            check(new HashSet<>(java.util.Arrays.asList(q.answers)).size()==3);
            check(q.answers[0].equals(q.correct));
        }

        // Verify official INRS V9 competences mapping & QCM coverage
        Set<Integer> mappedLessons=new HashSet<>();
        for(int i=0;i<SstTraining.COMPETENCES.length;i++){
            SstTraining.Competence c=SstTraining.COMPETENCES[i];
            check(!c.code.isEmpty()&&!c.domain.isEmpty()&&!c.title.isEmpty()&&!c.objective.isEmpty()&&!c.v8Mapping.isEmpty());
            check(c.lessonIndices.length>=1&&c.sceneIndices.length>=1);
            for(int l:c.lessonIndices){check(l>=0&&l<SstTraining.LESSONS.length);mappedLessons.add(l);}
            for(int s:c.sceneIndices)check(s>=0&&s<SstTraining.SCENES.length);
            check(SstTraining.questionsForCompetence(i).length>=6);
        }
        check(mappedLessons.size()==SstTraining.LESSONS.length);

        // Verify certification grid self-assessment logic
        boolean[] none=new boolean[SstTraining.CRITERIA.length];
        check(!SstTraining.isCompetenceAcquired(0,none));
        boolean[] partial=new boolean[SstTraining.CRITERIA.length];
        partial[0]=true;partial[1]=true; // missing essential criterion 2
        check(!SstTraining.isCompetenceAcquired(0,partial));
        partial[2]=true; // both essential criteria acquired
        check(SstTraining.isCompetenceAcquired(0,partial));

        // Verify date parsing & MAC 24-month calculation
        check(SstTraining.parseUserDate("15/06/2025").equals("2025-06-15"));
        check(SstTraining.parseUserDate("2025-06-15").equals("2025-06-15"));
        check(SstTraining.parseUserDate("31/02/2025").isEmpty());
        check(SstTraining.parseUserDate("invalide").isEmpty());

        LocalDate today=LocalDate.of(2026,12,31);
        check(SstTraining.evaluateMac("",today).code.equals("UNSET"));
        SstTraining.MacStatus valid=SstTraining.evaluateMac("2026-01-15",today);
        check(valid.code.equals("VALID")&&valid.dueDateIso.equals("2028-01-15")&&valid.dueDateFr.equals("15/01/2028")&&valid.daysRemaining>90);
        SstTraining.MacStatus soon=SstTraining.evaluateMac("2025-02-01",today);
        check(soon.code.equals("SOON")&&soon.dueDateIso.equals("2027-02-01")&&soon.daysRemaining>=0&&soon.daysRemaining<=90);
        SstTraining.MacStatus expired=SstTraining.evaluateMac("2024-06-01",today);
        check(expired.code.equals("EXPIRED")&&expired.dueDateIso.equals("2026-06-01")&&expired.daysRemaining<0);

        System.out.println("PASS : SST Academy (16 fiches, 6 compétences INRS V9, 18 critères, suivi MAC 24 mois, 20 cas, PLS 14 étapes / 10 situations / 8 cas, 272 QCM)");
    }
}
