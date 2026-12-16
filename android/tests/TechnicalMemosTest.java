package fr.philou.calepinssiap;
import java.util.*;
import java.io.*;
public final class TechnicalMemosTest {
    static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
    public static void main(String[] args)throws Exception{
        List<TechnicalMemos.Memo> all=TechnicalMemos.ALL;
        check(all.size()==20,"Nombre de mémos");
        Set<String> assets=new HashSet<>(),questions=new HashSet<>(),keys=new HashSet<>();
        for(int i=0;i<all.size();i++){
            TechnicalMemos.Memo m=all.get(i);
            check(m.level==i/10+1&&SmartLearning.extraMemos(m.level).get(i%10).id.equals(m.sheet.id),m.sheet.id);
            check(m.matches(m.sheet.title)&&m.matches("SSIAP "+m.level)&&!m.matches("zzzintrouvable"),m.sheet.title);
            for(String field:Arrays.asList(m.caption,m.principle,m.method,m.situation,m.solution,m.trap))
                check(field.length()>40,field);
            check(m.url.startsWith("https://")&&assets.add(m.asset),m.asset);
            File file=new File("android/app/src/main/assets",m.asset);
            try(DataInputStream in=new DataInputStream(new FileInputStream(file))){
                check(in.readInt()==0x52494646&&Integer.reverseBytes(in.readInt())+8==file.length()&&in.readInt()==0x57454250,m.asset);
            }
            for(TechnicalMemos.Quiz q:m.quizzes){
                check(questions.add(q.prompt)&&new HashSet<>(q.options).size()==3&&q.options.contains(q.answer)&&q.why.length()>25,q.prompt);
            }
        }
        check(all.get(0).matches("fumee optique")&&all.get(10).matches("briefing vacation"),"Recherche");
        List<TechnicalMemos.Item> items=TechnicalMemos.questions(all,Collections.emptyMap(),false);
        for(TechnicalMemos.Item item:items)check(keys.add(item.key),item.key);
        check(items.size()==40&&questions.size()==40,"Banque");
        Map<String,Boolean> scores=new HashMap<>();
        scores.put(items.get(1).key,false);scores.put(items.get(35).key,true);
        check(TechnicalMemos.questions(all,scores,true).size()==1,"Reprise");
        check(TechnicalMemos.questions(all.subList(10,20),scores,true).isEmpty(),"Filtre");
        scores.put(items.get(1).key,true);
        check(TechnicalMemos.questions(all,scores,true).isEmpty(),"Acquis");
        System.out.println("PASS : 20 mémos illustrés, 40 questions, liens aux fiches, recherche et erreurs");
    }
}
