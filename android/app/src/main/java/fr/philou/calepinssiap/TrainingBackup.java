package fr.philou.calepinssiap;

import java.io.IOException;
import java.util.*;

/** Only transfer known training identifiers and validated sessions. */
final class TrainingBackup {
    private TrainingBackup(){}
    private static final Map<String,Map<String,String>> TYPES=new HashMap<>();
    private static void allow(String group,String key,String type){
        TYPES.computeIfAbsent(group,k->new HashMap<>()).put(key,type);
    }
    private static void terrainSeries(String name){
        allow("terrain","series/"+name,"string");
        allow("terrain","time/series/"+name,"long");
    }
    static {
        for(TechnicalMemos.Memo memo:TechnicalMemos.ALL){
            allow("technical","fav/"+memo.sheet.id,"boolean");
            for(int i=0;i<memo.quizzes.length;i++)allow("technical",new TechnicalMemos.Item(memo,i).key,"boolean");
        }
        for(ApsTraining.Lesson lesson:ApsTraining.LESSONS){
            allow("aps","read."+lesson.id,"boolean");
            for(int i=-1;i<lesson.quiz.length;i++)allow("aps","miss."+new ApsTraining.Item(lesson,i).key,"boolean");
        }
        for(ApsTraining.Mode mode:ApsTraining.Mode.values())allow("aps","session."+mode.name(),"string");
        allow("aps","last","string");
        allow("sst","last","string");
        for(int i=0;i<SstTraining.LESSONS.length;i++)allow("sst","read."+i,"boolean");
        for(int i=0;i<SstTraining.SCENES.length;i++)allow("sst","done."+i,"boolean");
        for(int i=0;i<SstTraining.QUESTIONS.length;i++)allow("sst","error."+i,"boolean");
        allow("sst","pls.step.read","boolean");
        for(int i=0;i<SstTraining.PLS_SITUATIONS.length;i++)allow("sst","pls.sit."+i,"boolean");
        for(int i=0;i<SstTraining.PLS_SCENES.length;i++)allow("sst","pls.done."+i,"boolean");
        for(int i=0;i<SstTraining.CRITERIA.length;i++)allow("sst","cert."+i,"boolean");
        allow("sst","path.init.done","boolean");
        allow("sst","path.type","string");
        allow("sst","path.date","string");
        for(TerrainAcademy.Case item:TerrainAcademy.DATA)allow("terrain",item.title,"boolean");
        for(TerrainAcademy.Duo duo:TerrainAcademy.DUOS)terrainSeries(duo.title);
        for(String name:new String[]{"Révision ciblée","Erreurs SSIAP 1","Erreurs SSIAP 2","Transmissions",
                "SSIAP 1 — 10 cas","SSIAP 2 — 10 cas","Mixte — 20 cas","Intensif SSIAP 1 — 80 cas",
                "Intensif SSIAP 2 — 80 cas","Tous les 160 cas","5 duos","Les 30 duos","Reprise des erreurs"})terrainSeries(name);
        for(Workshops.Mode mode:Workshops.Mode.values())
            for(Workshops.Card card:mode.cards())allow("workshop"+mode.name(),card.id,"boolean");
        for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES)allow("collective",e.title,"boolean");
        for(LegalGuide.Card card:LegalGuide.CARDS)allow("legal",card.key,"boolean");
    }
    static String type(String group,String key){
        Map<String,String> types=TYPES.get(group);
        return types==null?BackupPolicy.type(group,key):types.getOrDefault(key,"");
    }
    static void validateSession(String group,String key,String value)throws IOException{
        if(group.equals("sst")){
            if(key.equals("last")){
                if(!value.matches("[0-9]{1,3} / [1-9][0-9]{0,2}"))throw new IOException("Bilan SST invalide");
                String[] parts=value.split(" / ");
                int total=Integer.parseInt(parts[1]);
                if(total>SstTraining.QUESTIONS.length||Integer.parseInt(parts[0])>total)throw new IOException("Score SST invalide");
                return;
            }
            if(key.equals("path.type")){
                if(!value.isEmpty()&&!value.equals("initial")&&!value.equals("mac"))throw new IOException("Type de parcours SST invalide");
                return;
            }
            if(key.equals("path.date")){
                if(!value.isEmpty()&&!SstTraining.isValidIsoDate(value))throw new IOException("Date de parcours SST invalide");
                return;
            }
            throw new IOException("Paramètre texte SST invalide");
        }
        if(group.equals("terrain")&&TerrainAcademy.Session.restore(value)==null)
            throw new IOException("Série Terrain Academy invalide");
        if(group.equals("aps")){
            if(key.equals("last")){
                if(value.length()>60||!value.matches("[0-9]{1,2} / [0-9]{1,2}   ·   [0-9]{1,2},[0-9] / 20"))
                    throw new IOException("Bilan APS invalide");
            }else if(value.length()>8192||ApsTraining.Mode.valueOf(key.substring(8)).restore(value)==null)
                throw new IOException("Série APS invalide");
        }
    }
}
