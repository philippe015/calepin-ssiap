package fr.philou.calepinssiap;
import java.util.*;
import java.nio.file.*;
public class TerrainAcademyTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args) throws Exception {
        check(TerrainAcademy.DATA.length==140,"140 cases");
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
        check(count[1]==70&&count[2]==70,"balanced");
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
        check(TerrainAcademy.DUOS.length==20,"20 duos");
        Set<String> themes=new HashSet<>();Set<TerrainAcademy.Case> paired=new HashSet<>();
        for(TerrainAcademy.Duo d:TerrainAcademy.DUOS){
            check(themes.add(d.title)&&d.agent.scene==d.chief.scene,"duo "+d.title);
            check(d.agent.level==1&&d.chief.level==2,"levels");
            check(d.agent.scene.asset.startsWith("terrain/"),"duo illustration "+d.title);
            check(TerrainAcademy.pairedSeries(d,new Random()).equals(Arrays.asList(d.agent,d.chief)),"selected pair");
            check(paired.add(d.agent)&&paired.add(d.chief),"duplicate member");
        }
        List<TerrainAcademy.Case> mixed=TerrainAcademy.pairedSeries(null,new Random(23));
        check(mixed.size()==40&&paired.equals(new HashSet<>(mixed)),"all pairs");
        for(int i=0;i<40;i+=2)check(mixed.get(i).level==1&&mixed.get(i+1).level==2&&mixed.get(i).scene==mixed.get(i+1).scene,"pair order");
        for(int level=1;level<=2;level++)check(TerrainAcademy.series(level,70,new Random(2)).size()==70,"intensive");
        List<TerrainAcademy.Case> all=TerrainAcademy.series(0,140,new Random(2));
        check(all.size()==140&&new HashSet<>(all).size()==140&&all.containsAll(paired),"all cases");
        System.out.println("PASS "+assets.size()+" images, 20 duos, 140 cas et 420 choix");
        check(TerrainAcademy.series(0,100,new Random(2)).size()==100,"all cases");
        System.out.println("PASS Terrain Academy : 140 cas, niveaux, séries uniques, score et verrouillage.");
    }
}
