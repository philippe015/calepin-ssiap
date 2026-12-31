package fr.philou.calepinssiap;

import java.io.IOException;
import java.util.*;

public final class TrainingBackupTest {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        for(TechnicalMemos.Memo m:TechnicalMemos.ALL){
            check(TrainingBackup.type("technical","fav/"+m.sheet.id).equals("boolean"));
            for(int i=0;i<2;i++)check(TrainingBackup.type("technical",new TechnicalMemos.Item(m,i).key).equals("boolean"));
            check(TrainingBackup.type("technical","question/"+m.sheet.id+"/2").isEmpty());
        }
        check(TrainingBackup.type("technical","securityLog").isEmpty());
        check(TrainingBackup.type("legal","flagrance").equals("boolean"));
        check(TrainingBackup.type("collective","Champ d’application").equals("boolean"));
        for(Workshops.Mode mode:Workshops.Mode.values())for(Workshops.Card c:mode.cards())
            check(TrainingBackup.type("workshop"+mode.name(),c.id).equals("boolean"));
        for(ApsTraining.Mode mode:ApsTraining.Mode.values()){
            ApsTraining.Session session=new ApsTraining.Session(mode.draw(),mode);
            ApsTraining.Item item=session.items.get(0);
            session.submit(item,item.question.correct);
            TrainingBackup.validateSession("aps","session."+mode.name(),session.snapshot());
            check(TrainingBackup.type("aps","miss."+item.key).equals("boolean"));
        }
        check(TrainingBackup.type("sst","error.199").equals("boolean"));
        check(TrainingBackup.type("sst","error.271").equals("boolean"));
        check(TrainingBackup.type("sst","error.272").isEmpty());
        check(TrainingBackup.type("sst","pls.step.read").equals("boolean"));
        check(TrainingBackup.type("sst","pls.sit.0").equals("boolean"));
        check(TrainingBackup.type("sst","pls.sit.9").equals("boolean"));
        check(TrainingBackup.type("sst","pls.sit.10").isEmpty());
        check(TrainingBackup.type("sst","pls.done.0").equals("boolean"));
        check(TrainingBackup.type("sst","pls.done.7").equals("boolean"));
        check(TrainingBackup.type("sst","pls.done.8").isEmpty());
        check(TrainingBackup.type("sst","cert.0").equals("boolean"));
        check(TrainingBackup.type("sst","cert.17").equals("boolean"));
        check(TrainingBackup.type("sst","cert.18").isEmpty());
        check(TrainingBackup.type("sst","path.init.done").equals("boolean"));
        check(TrainingBackup.type("sst","path.type").equals("string"));
        check(TrainingBackup.type("sst","path.date").equals("string"));
        TrainingBackup.validateSession("sst","last","199 / 200");
        TrainingBackup.validateSession("sst","last","272 / 272");
        TrainingBackup.validateSession("sst","path.type","");
        TrainingBackup.validateSession("sst","path.type","initial");
        TrainingBackup.validateSession("sst","path.type","mac");
        try{TrainingBackup.validateSession("sst","path.type","autre");throw new AssertionError();}
        catch(java.io.IOException expected){}
        TrainingBackup.validateSession("sst","path.date","");
        TrainingBackup.validateSession("sst","path.date","2025-06-15");
        try{TrainingBackup.validateSession("sst","path.date","15/06/2025");throw new AssertionError();}
        catch(java.io.IOException expected){}
        try{TrainingBackup.validateSession("sst","path.date","2025-02-30");throw new AssertionError();}
        catch(java.io.IOException expected){}
        try{TrainingBackup.validateSession("sst","last","5 / 4");throw new AssertionError();}
        catch(java.io.IOException expected){}
        TrainingBackup.validateSession("aps","last","8 / 10   ·   16,0 / 20");
        for(TerrainAcademy.Case c:TerrainAcademy.DATA)check(TrainingBackup.type("terrain",c.title).equals("boolean"));
        for(TerrainAcademy.Duo d:TerrainAcademy.DUOS)check(TrainingBackup.type("terrain","series/"+d.title).equals("string"));
        TerrainAcademy.Session s=new TerrainAcademy.Session(Arrays.asList(TerrainAcademy.DATA));
        s.answer(0);
        TrainingBackup.validateSession("terrain","series/Tous les 160 cas",s.snapshot());
        for(String group:new String[]{"terrain","aps"}){
            try{TrainingBackup.validateSession(group,group.equals("aps")?"session.EXPRESS":"series/Transmissions","invalide");throw new AssertionError();}
            catch(IOException expected){}
        }
        System.out.println("PASS : favoris, mémos, ateliers, APS et Terrain Academy, reprises valides et invalides");
    }
}
