package fr.philou.calepinssiap;

import java.util.*;
import java.nio.file.*;
import java.net.URI;

public class ApsTrainingTest {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    public static void main(String[] args) throws Exception {
        Set<String> ids=new HashSet<>(),texts=new HashSet<>(),images=new HashSet<>();
        check(ApsTraining.LESSONS.length==12,"cours");
        for(ApsTraining.Lesson lesson:ApsTraining.LESSONS){
            check(lesson.sources.length>0 && lesson.asText().contains(lesson.memo) && lesson.course.length()>100,lesson.id);
            for(ApsTraining.Source source:lesson.sources){
                URI url=URI.create(source.url);
                check("https".equals(url.getScheme()) && Arrays.asList("www.legifrance.gouv.fr","www.cnil.fr","www.inrs.fr","www.service-public.gouv.fr").contains(url.getHost()),source.url);
            }
            byte[] bytes=Files.readAllBytes(Paths.get("android/app/src/main/assets",lesson.asset()));
            check(new String(bytes,8,4,"US-ASCII").equals("WEBP")&&images.add(Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256").digest(bytes))),lesson.asset());
            check(ApsTraining.series(lesson,true).size()==1 && ApsTraining.series(lesson,false).size()==3,lesson.id);
        }
        for(boolean practical:new boolean[]{true,false}){
            List<ApsTraining.Item> series=ApsTraining.series(null,practical);
            check(series.size()==(practical?12:36),"taille");
            ApsTraining.Session test=new ApsTraining.Session(series);
            check(!test.submit(series.get(1),series.get(1).question.correct),"ordre");
            for(ApsTraining.Item item:series){
                ApsTraining.Question q=item.question;
                check(ids.add(item.key)&&texts.add(q.prompt)&&q.why.length()>20,item.key);
                check(item.practical==practical && new HashSet<>(q.choices()).size()==3,item.key);
                check(!test.submit(item,"inconnu"),item.key);
                check(test.submit(item,test.answered%2==0?q.other:q.correct),"choix");
                check(!test.submit(item,q.correct),"double appui");
            }
            check(test.grade()==10.0&&test.errors.size()==series.size()/2,"barème");
            ApsTraining.Session retry=new ApsTraining.Session(test.errors);
            for(ApsTraining.Item item:retry.items)check(retry.submit(item,item.question.correct),"reprise");
            check(retry.errors.isEmpty() && retry.grade()==20.0,"bilan");
        }
        System.out.println("PASS : 12 chapitres APS, 12 images, 12 cas, 36 questions, liens, barème et reprise des erreurs.");
    }
}
