package fr.philou.calepinssiap;
import java.util.*;
final class ExpertExamRules {
    static int questions(int level){if(level==1)return 30;if(level==2)return 40;throw new IllegalArgumentException("Niveau");}
    static long durationMs(int level){return questions(level)*60000L;}
    static double grade(int correct,int total){return total<=0?0:20.0*Math.max(0,Math.min(correct,total))/total;}
    static boolean writtenThreshold(int correct,int total){return total>0&&correct*5L>=total*3L;}
    static boolean correct(Set<Integer> expected,Set<Integer> selected){return !expected.isEmpty()&&expected.equals(selected);}
    static List<Integer> draw(int size,int count,Random random){
        if(count<1||size<count)throw new IllegalArgumentException("Banque insuffisante");
        ArrayList<Integer> ids=new ArrayList<>();for(int i=0;i<size;i++)ids.add(i);
        Collections.shuffle(ids,random);return new ArrayList<>(ids.subList(0,count));
    }
    static String recommendation(int correct,int total){
        if(total==0)return "Non évalué";
        return writtenThreshold(correct,total)?"À consolider":"Priorité de révision";
    }
    static final String SOURCE="https://www.legifrance.gouv.fr/loda/id/JORFTEXT000000448223";
}
