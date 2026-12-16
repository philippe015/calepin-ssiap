package fr.philou.calepinssiap;
import java.util.*;
import java.nio.file.*;
public class TerrainAcademyTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args) throws Exception {
        check(TerrainAcademy.DATA.length==160,"160 cases");
        Set<String> titles=new HashSet<>(),assets=new HashSet<>(),prompts=new HashSet<>();int[] count=new int[3];
        for(TerrainAcademy.Case c:TerrainAcademy.DATA){
            check(c.level==1||c.level==2,"level");count[c.level]++;
            check(titles.add(c.title)&&prompts.add(c.prompt),"duplicate "+c.title);
            check(c.scene!=null&&!c.scene.caption.isBlank(),"caption "+c.title);
            if(assets.add(c.scene.asset)){
                byte[] data=Files.readAllBytes(Paths.get("android/app/src/main/assets",c.scene.asset));
                check(data.length>1000&&new String(data,0,4,"US-ASCII").equals("RIFF")&&new String(data,8,4,"US-ASCII").equals("WEBP"),c.scene.asset);
            }
            List<Integer> order=TerrainAcademy.answerOrder(c,new Random(titles.size()));
            check(order.size()==3&&order.containsAll(Arrays.asList(0,1,2)),"permutation");
            for(int choice:order){
                TerrainAcademy.Session single=new TerrainAcademy.Session(Collections.singletonList(c));
                check(single.answer(choice)==(choice==c.correct)&&single.answered(),"answer "+c.title);
            }
            check(!c.prompt.isBlank()&&!c.explanation.isBlank(),"empty");
            check(c.choices.length==3&&new HashSet<>(Arrays.asList(c.choices)).size()==3&&c.correct>=0&&c.correct<3,"choices");
        }
        check(count[1]==80&&count[2]==80,"balanced");
        List<TerrainAcademy.Case> list=TerrainAcademy.series(2,10,new Random(42));
        check(list.size()==10&&new HashSet<>(list).size()==10&&list.stream().allMatch(c->c.level==2),"series");
        TerrainAcademy.Session s=new TerrainAcademy.Session(list);
        try{s.next();throw new AssertionError("advance without answer");}catch(IllegalStateException expected){}
        check(s.answer(s.current().correct),"correct");
        try{s.answer(0);throw new AssertionError("double answer");}catch(IllegalStateException expected){}
        check(s.answeredCount()==1,"answered");
        s.next();
        while(!s.finished()){s.answer((s.current().correct+1)%3);s.next();}
        check(s.correct()==1&&s.answeredCount()==10&&s.grade()==2.0,"score");
        check(s.mistakes().size()==9&&s.totalFor(2)==10&&s.correctFor(2)==1&&s.totalFor(1)==0,"review and level stats");
        TerrainAcademy.Session retry=new TerrainAcademy.Session(s.mistakes());
        while(!retry.finished()){retry.answer(retry.current().correct);retry.next();}
        check(retry.grade()==20.0&&retry.mistakes().isEmpty()&&s.mistakes().size()==9,"retry isolated");
        check(assets.stream().filter(a->a.startsWith("terrain/")).count()==40,"new images");
        check(TerrainAcademy.DUOS.length==30,"30 duos");
        Set<String> themes=new HashSet<>();Set<TerrainAcademy.Case> paired=new HashSet<>();
        for(TerrainAcademy.Duo d:TerrainAcademy.DUOS){
            check(themes.add(d.title)&&d.agent.scene==d.chief.scene,"duo "+d.title);
            check(d.agent.level==1&&d.chief.level==2,"levels");
            check(d.agent.scene.asset.startsWith("terrain/"),"duo illustration "+d.title);
            check(TerrainAcademy.pairedSeries(d,new Random()).equals(Arrays.asList(d.agent,d.chief)),"selected pair");
            check(paired.add(d.agent)&&paired.add(d.chief),"duplicate member");
        }
        List<TerrainAcademy.Case> mixed=TerrainAcademy.pairedSeries(null,new Random(23));
        check(mixed.size()==60&&paired.equals(new HashSet<>(mixed)),"all pairs");
        for(int i=0;i<60;i+=2)check(mixed.get(i).level==1&&mixed.get(i+1).level==2&&mixed.get(i).scene==mixed.get(i+1).scene,"pair order");
        for(int level=1;level<=2;level++)check(TerrainAcademy.series(level,80,new Random(2)).size()==80,"intensive");
        List<TerrainAcademy.Case> all=TerrainAcademy.series(0,160,new Random(2));
        check(all.size()==160&&new HashSet<>(all).size()==160&&all.containsAll(paired),"all cases");
        check(TerrainAcademy.TRANSMISSIONS.length==10,"10 duos de transmission");
        List<TerrainAcademy.Case> shortSet=TerrainAcademy.pairedSeries(TerrainAcademy.DUOS,5,new Random(17));
        check(shortSet.size()==10&&new HashSet<>(shortSet).size()==10,"5 duos");
        for(int i=0;i<10;i+=2)check(shortSet.get(i).scene==shortSet.get(i+1).scene,"ordre du duo");
        Map<String,Boolean> results=new HashMap<>();
        TerrainAcademy.Progress stats=new TerrainAcademy.Progress(results);
        check(stats.remaining(0)==160&&stats.missed(1)==0&&stats.passed(2)==0,"nouveau profil");
        TerrainAcademy.Duo first=TerrainAcademy.TRANSMISSIONS[0];
        results.put(first.agent.title,false);
        results.put(first.chief.title,true);
        check(stats.status(first).equals("À revoir")&&stats.remaining(0)==158,"dernier essai");
        check(stats.review(1,new Random()).equals(Collections.singletonList(first.agent)),"erreur agent");
        check(stats.review(2,new Random()).isEmpty(),"pas de fausse erreur");
        for(int seed=0;seed<40;seed++){
            List<TerrainAcademy.Case> practice=stats.practice(new Random(seed));
            check(practice.size()==10&&new HashSet<>(practice).size()==10,"10 uniques");
            check(practice.stream().filter(c->c.level==1).count()==5,"équilibre");
            check(practice.contains(first.agent)&&!practice.contains(first.chief),"erreurs puis inédits");
        }
        results.put(first.agent.title,true);
        check(stats.status(first).equals("Duo réussi")&&stats.missed(0)==0,"correction");
        for(TerrainAcademy.Case c:all)results.put(c.title,true);
        check(stats.practice(new Random()).size()==10&&stats.passed(1)==80,"tout réussi");
        for(TerrainAcademy.Case c:all)results.put(c.title,false);
        check(stats.practice(new Random()).size()==10&&stats.missed(2)==80,"tout à revoir");
        TerrainAcademy.Session longRun=new TerrainAcademy.Session(all);
        int expected=0;
        for(int i=0;i<all.size();i++){
            TerrainAcademy.Case question=all.get(i);
            int pick=i%3;
            if(question.correct==pick)expected++;
            longRun.answer(pick);
            longRun=TerrainAcademy.Session.restore(longRun.snapshot());
            check(longRun!=null&&longRun.answeredCount()==i+1&&longRun.correct()==expected,"reprise "+i);
            check(longRun.choiceFor(question)==pick&&longRun.cases.equals(all),"choix et ordre");
            if(i+1<all.size())check(longRun.current()==all.get(i+1),"question en attente");
        }
        check(longRun.finished()&&longRun.mistakes().size()==160-expected,"bilan différé");
        String title=first.agent.title;
        for(String invalid:new String[]{"","v1","v1\nabsent\t0","v1\n"+title+"\t9","v1\n"+title+"\t1\n"+title+"\t2",
                "v1\n"+title+"\t-1\n"+first.chief.title+"\t0"})
            check(TerrainAcademy.Session.restore(invalid)==null,"sauvegarde invalide");
        System.out.println("PASS RC25 : révision ciblée, suivi et reprise des 160 cas.");
        System.out.println("PASS "+assets.size()+" images, 30 duos, 160 cas et 480 choix");
        check(TerrainAcademy.series(0,100,new Random(2)).size()==100,"all cases");
        System.out.println("PASS Terrain Academy : 160 cas, niveaux, séries uniques, score et verrouillage.");
    }
}
