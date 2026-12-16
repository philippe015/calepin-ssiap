package fr.philou.calepinssiap;

import java.io.File;
import java.util.*;

public class WorkshopsTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        Random rng=new Random(27);
        int[] counts={12,12,16};
        Set<String> titles=new HashSet<>();
        for(Workshops.Mode mode:Workshops.Mode.values()){
            Workshops.Card[] cards=mode.cards();
            check(cards.length==counts[mode.ordinal()],mode.title);
            Set<String> ids=new HashSet<>();
            for(Workshops.Card c:cards){
                check(ids.add(c.id)&&titles.add(c.title)&&!c.prompt.isEmpty()&&c.why.length()>30,c.title);
                check(c.answers.length==(mode==Workshops.Mode.PC?4:3),c.title);
                check(new HashSet<>(Arrays.asList(c.answers)).size()==c.answers.length,c.title);
                if(mode==Workshops.Mode.TERRAIN){
                    check(new File("android/app/src/main/assets",c.asset()).length()>100,c.asset());
                    int[] b=c.box;
                    check(b.length==4&&b[0]>=0&&b[1]>=0&&b[2]<=100&&b[3]<=100&&b[0]<b[2]&&b[1]<b[3],c.title);
                    check(c.hit((b[0]+b[2])/2f,(b[1]+b[3])/2f)&&!c.hit(-1,-1)&&!c.hit(101,101),c.title);
                }else check(!c.hit(50,50),c.title);
                for(int n=0;n<50;n++){
                    List<Integer> order=c.shuffled(rng);
                    check(order.size()==c.answers.length&&!Workshops.chronological(order),c.title);
                    for(int i=0;i<order.size();i++)check(order.contains(i),c.title);
                }
            }
            Map<String,Boolean> results=new HashMap<>();
            check(Workshops.series(mode,results,true,100,rng).isEmpty(),mode.title);
            results.put(cards[0].id,true);results.put(cards[1].id,false);
            List<Workshops.Card> quick=Workshops.series(mode,results,false,5,rng);
            check(quick.size()==5&&quick.get(0)==cards[1]&&!quick.contains(cards[0]),mode.title);
            check(Workshops.series(mode,results,true,100,rng).equals(Collections.singletonList(cards[1])),mode.title);
            results.put(cards[1].id,true);
            check(Workshops.series(mode,results,true,100,rng).isEmpty(),mode.title);
            check(new HashSet<>(Workshops.series(mode,results,false,100,rng)).size()==cards.length,mode.title);
            System.out.println(mode.title+" · "+cards.length+" exercices validés");
        }
        check(Workshops.chronological(Arrays.asList(0,1,2,3))&&!Workshops.chronological(Arrays.asList(1,0,2,3))&&!Workshops.chronological(Arrays.asList(0,1,2)),"Chronologie");
        check(Workshops.Mode.TERRAIN.cards()[0].hit(43,65)&&!Workshops.Mode.TERRAIN.cards()[0].hit(90,10),"Gaine");
    }
}
