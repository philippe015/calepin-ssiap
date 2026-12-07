package fr.philou.calepinssiap;
import java.util.*;
public final class PcSimulatorTest {
    static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args){
        check(PcSimulator.DATA.length==8);check(PcSimulator.EXAM_SECONDS==1200);
        Set<String> ids=new HashSet<>();int steps=0;boolean igh=false;
        for(PcSimulator.Scenario scenario:PcSimulator.DATA){
            check(ids.add(scenario.id));check(scenario.steps.length==4);
            igh|=scenario.site.equals("IGH");int critical=0;
            for(PcSimulator.Step step:scenario.steps){
                steps++;if(step.critical)critical++;
                List<String> choices=step.choices(new Random(steps));
                check(choices.size()==3&&new HashSet<>(choices).size()==3);
                check(choices.contains(step.correct)&&step.accepts(step.correct)&&!step.accepts(step.wrong1)&&!step.accepts(step.wrong2));
                check(!step.reference.isEmpty()&&!step.feedback.isEmpty()&&!step.event.isEmpty());
            }
            check(critical>=2);
        }
        check(steps==32&&igh);
        check(PcSimulator.score(4,4)==20&&PcSimulator.score(3,4)==15&&PcSimulator.score(0,4)==0&&PcSimulator.score(0,0)==0);
        check(PcSimulator.verdict(0,3,4).equals("Exercice incomplet"));
        check(PcSimulator.verdict(1,4,4).equals("Priorités critiques à revoir"));
        check(PcSimulator.verdict(0,4,4).contains("Aucune erreur critique"));
        for(int i=0;i<100;i++){int n=PcSimulator.choose(new Random(i));check(n>=0&&n<PcSimulator.DATA.length);}
        System.out.println("PASS: 8 scénarios, 32 décisions, scores et erreurs critiques");
    }
}
