package fr.philou.calepinssiap;
import java.util.*;
public final class SsiapExpandedProgramTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiapOneChapters.DETAILS.length==24);
        Set<String> ids=new HashSet<>(),questions=new HashSet<>();
        for(SsiapOneProgram.Lesson l:SsiapOneProgram.LESSONS){
            SsiapOneChapters.Detail d=SsiapOneChapters.forId(l.id());
            check(ids.add(d.id)&&d.titles.length==3&&d.paragraphs.length==3&&d.questions.length==2);
            check(questions.add(l.question));
            for(int i=0;i<3;i++){check(!d.titles[i].isEmpty()&&d.paragraphs[i].length()>80);}
            for(SsiapOneChapters.Quiz q:d.questions){check(questions.add(q.question)&&new HashSet<>(Arrays.asList(q.options())).size()==3&&!q.explanation.isEmpty());}
        }
        check(questions.size()==72);
        int[] counts={16,9,3,2,2},mins={4200,2280,600,360,960};
        ids.clear();
        for(int p=0;p<=4;p++)check(SsiapTwoProgram.count(p)==counts[p]&&SsiapTwoProgram.minutes(p)==mins[p]);
        for(SsiapOneProgram.Lesson l:SsiapTwoProgram.LESSONS){
            check(l.part>=1&&l.part<=4&&l.sequence>=1&&l.sequence<=counts[l.part]);
            check(ids.add(l.id())&&l.course.length()>100&&!l.practice.isEmpty()&&new HashSet<>(Arrays.asList(l.options())).size()==3);
            check(!ProfessionalSearch.search(l.title,"Cours SSIAP 2",30).isEmpty());
        }
        check(!ProfessionalSearch.search("Euroclasses","Cours SSIAP 1",30).isEmpty());
        check(!ProfessionalSearch.search("BAES","Cours SSIAP 1",30).isEmpty());
        check(!ProfessionalSearch.search("permis de feu","Cours SSIAP 2",30).isEmpty());
        System.out.println("PASS: 72 sous-chapitres, 72 questions SSIAP 1, 16 séquences SSIAP 2 et recherche");
    }
}
