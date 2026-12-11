package fr.philou.calepinssiap;
import java.util.*;
public final class SsiSimulatorTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static void act(SsiSimulator.Model m,SsiSimulator.Action... actions){for(SsiSimulator.Action a:actions)m.act(a);}
    public static void main(String[] args){
        check(SsiSimulator.EXERCISES.length==10);
        SsiSimulator.Model m=new SsiSimulator.Model(null);
        check(m.state().equals("VEILLE GÉNÉRALE")&&m.access==1);
        m.event(SsiSimulator.Action.DETECT,0);m.event(SsiSimulator.Action.FAULT,1);
        check(m.anyFire()&&m.anyFault()&&m.buzzer);
        check(m.fireCount()==1&&m.faultCount()==1&&m.commandCount()==0);
        check(m.log.get(0).matches("\\[\\d{2,}:\\d{2}\\].+"));
        act(m,SsiSimulator.Action.SOUND_STOP);check(!m.buzzer&&m.anyFire()&&m.anyFault());
        act(m,SsiSimulator.Action.RESET);check(m.errors==1&&m.anyFire());
        act(m,SsiSimulator.Action.ACCESS,SsiSimulator.Action.RESET);check(m.errors==2&&m.anyFault());
        act(m,SsiSimulator.Action.IDENTIFY,SsiSimulator.Action.REPORT,SsiSimulator.Action.EVAC);
        check(m.requested[0]);
        m.event(SsiSimulator.Action.MANUAL,2);check(m.manual[2]&&!m.completed.contains(SsiSimulator.Action.REPORT));
        act(m,SsiSimulator.Action.INSTRUCTOR,SsiSimulator.Action.RESET);
        check(!m.anyFire()&&!m.anyFault()&&!m.anySafety()&&m.access==1&&!m.buzzer);
        for(SsiSimulator.Exercise e:SsiSimulator.EXERCISES){
            m=new SsiSimulator.Model(e);
            check(m.totalGoals()>0&&m.score()==0);
            for(SsiSimulator.Action a:e.goals){
                if((a==SsiSimulator.Action.EVAC||a==SsiSimulator.Action.COMPARTMENT||a==SsiSimulator.Action.SMOKE)&&m.access==1)m.act(SsiSimulator.Action.ACCESS);
                m.act(a);
            }
            check(m.countGoals()==m.totalGoals()&&m.errors==0&&m.score()==20);
            if(e.dasFault)check(m.functionState(1).equals("Retour indisponible")&&m.unknownCount()==1);
            else check(m.unknownCount()==0);
            act(m,SsiSimulator.Action.END);check(m.finished);
        }
        m=new SsiSimulator.Model(SsiSimulator.EXERCISES[0]);
        act(m,SsiSimulator.Action.REPORT,SsiSimulator.Action.IDENTIFY,SsiSimulator.Action.REPORT);
        check(m.errors==1&&m.score()==18);
        check(m.errorCounts.get(SsiSimulator.ErrorKind.REPORT)==1&&m.lastError==null);
        check(m.correction().contains("Bilan sans identification")&&m.correction().contains("Acquis dans cet exercice"));
        m=new SsiSimulator.Model(SsiSimulator.EXERCISES[0]);
        act(m,SsiSimulator.Action.REPORT,SsiSimulator.Action.REPORT,SsiSimulator.Action.CHECK_DAS);
        check(m.errors==3&&m.errorCounts.get(SsiSimulator.ErrorKind.REPORT)==2&&m.errorCounts.get(SsiSimulator.ErrorKind.NO_COMMAND)==1);
        check(m.lastError==SsiSimulator.ErrorKind.NO_COMMAND&&m.correction().contains("À revoir"));
        act(m,SsiSimulator.Action.END,SsiSimulator.Action.REPORT);check(m.errors==3);
        m=new SsiSimulator.Model(SsiSimulator.EXERCISES[4]);
        act(m,SsiSimulator.Action.IDENTIFY,SsiSimulator.Action.REPORT,SsiSimulator.Action.ACCESS,SsiSimulator.Action.EVAC,SsiSimulator.Action.CHECK_DAS,SsiSimulator.Action.COMPARTMENT);
        check(!m.completed.contains(SsiSimulator.Action.CHECK_DAS));
        act(m,SsiSimulator.Action.SMOKE,SsiSimulator.Action.CHECK_DAS);
        check(m.score()==20);
        for(SsiSimulator.ErrorKind kind:SsiSimulator.ErrorKind.values())check(!kind.explanation().isEmpty());
        System.out.println("PASS: corrections structurées, répétitions, objectifs manquants et nouvelle commande invalidant le contrôle DAS");
        System.out.println("PASS: dix exercices SSI, droits fictifs, signal sonore, événements indépendants et score");
    }
}
