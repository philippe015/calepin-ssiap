package fr.philou.calepinssiap;
import java.util.*;
public final class SsiapOneMemosTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiapOneMemos.MEMOS.length==24);
        Set<String> ids=new HashSet<>();
        for(SsiapOneProgram.Lesson l:SsiapOneProgram.LESSONS){
            SsiapOneMemos.Memo m=SsiapOneMemos.forId(l.id());
            check(ids.add(m.id)&&m.points.length==4&&!m.trap.isEmpty()&&!m.recall.isEmpty());
            for(String point:m.points)check(!point.trim().isEmpty());
        }
        check(ids.size()==24);
        System.out.println("PASS: 24 fiches mémo, 96 points clés, 24 pièges et 24 rappels");
    }
}
