package fr.philou.calepinssiap;
import java.util.*;
public final class SmartLearningTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(SmartLearning.cards(1).size()==103&&SmartLearning.cards(2).size()==47);
  Set<String> ids=new HashSet<>();for(SmartLearning.Card c:SmartLearning.cards(0))check(ids.add(c.id)&&SmartLearning.validKey("smart-"+c.id)&&!c.question.isEmpty()&&!c.answer.isEmpty());
  check(!SmartLearning.validKey("smart-2-4.2-2"));
  check(SmartLearning.validKey("smart-1-tech-ke-detecteur-optique")&&SmartLearning.validKey("smart-2-tech-ke-briefing"));
  check(!SmartLearning.validKey("smart-2-tech-ke-detecteur-optique"));
  check(SmartLearning.extraMemos(1).size()==10&&SmartLearning.extraMemos(2).size()==10);
  for(SsiapOneProgram.Lesson l:SsiapTwoProgram.LESSONS)check(SsiapTwoMemos.forId(l.id()).points.length==4);
  check(SsiapTwoMemos.MEMOS.length==16);
  SmartLearning.State s=SmartLearning.State.empty();
  int day=20000;for(int delay:new int[]{1,3,7,14,30,30}){s=s.rate(true,day);check(s.due==day+delay);s=SmartLearning.State.parse(s.encode());}
  s=s.rate(false,day);check(s.stage==0&&s.due==day&&s.seen==7&&s.known==6);
  List<SmartLearning.Card> cards=SmartLearning.cards(1);Map<String,SmartLearning.State> states=new HashMap<>();
  states.put(cards.get(0).id,SmartLearning.State.empty().rate(true,day));states.put(cards.get(1).id,s);
  List<SmartLearning.Card> due=SmartLearning.due(cards,states,day);
  check(due.size()==102&&due.get(0).id.equals(cards.get(1).id));
  List<SmartLearning.Card> weak=SmartLearning.weak(cards,states);
  check(weak.size()==1&&weak.get(0).id.equals(cards.get(1).id));
  Set<String> terms=new HashSet<>();for(String[] g:SmartLearning.GLOSSARY)check(terms.add(g[0])&&!g[1].isBlank());
  for(String bad:new String[]{"6|0|0|0","1|1|0|0","0|1|2|3","x","0|-1|0|0"}){boolean rejected=false;try{SmartLearning.State.parse(bad);}catch(IllegalArgumentException ex){rejected=true;}check(rejected);}
  check(SmartLearning.GLOSSARY.length==200);
  System.out.println("PASS: 16 mémos SSIAP 2, 150 cartes, échéances, priorité et validation");
 }
}
