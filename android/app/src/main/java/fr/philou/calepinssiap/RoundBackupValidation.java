package fr.philou.calepinssiap;
import org.json.*;
import java.util.*;
import java.io.IOException;
/** Bounds and structural checks before restoring the structured rounds store. */
final class RoundBackupValidation {
    static void require(boolean b)throws IOException{if(!b)throw new IOException("Structure Rondes Pro invalide");}
    static String str(JSONObject o,String k,int max)throws Exception{Object v=o.get(k);require(v instanceof String&&((String)v).length()<=max);return (String)v;}
    static String identifier(JSONObject o,String k)throws Exception{String v=str(o,k,100);require(v.matches("[A-Za-z0-9-]{1,100}"));return v;}
    static JSONArray array(JSONObject o,String k,int max)throws Exception{JSONArray a=o.getJSONArray(k);require(a.length()<=max);return a;}
    static void points(JSONArray a)throws Exception{require(a.length()>0);for(int i=0;i<a.length();i++){JSONObject p=a.getJSONObject(i);require(!str(p,"place",120).trim().isEmpty()&&!str(p,"check",160).trim().isEmpty());}}
    static void validate(JSONObject root)throws Exception{
        require(root.toString().length()<=1500000);
        Set<String> ids=new HashSet<>();JSONArray routes=array(root,"routes",30),runs=array(root,"rounds",100),issues=array(root,"issues",200);
        for(int i=0;i<routes.length();i++){JSONObject o=routes.getJSONObject(i);require(ids.add(identifier(o,"id")));identifier(o,"qrId");str(o,"name",100);points(array(o,"points",30));}
        ids.clear();int active=0;
        for(int i=0;i<runs.length();i++){
            JSONObject o=runs.getJSONObject(i);require(ids.add(identifier(o,"id")));str(o,"routeId",100);identifier(o,"qrId");str(o,"name",100);str(o,"start",100);if(str(o,"end",100).isEmpty())active++;require(o.get("training") instanceof Boolean);
            JSONArray p=array(o,"points",30),c=array(o,"checks",30);points(p);require(c.length()<=p.length());if(o.getBoolean("training"))require(p.length()==4);
            for(int j=0;j<c.length();j++){JSONObject x=c.getJSONObject(j);require(Arrays.asList("Conforme","Anomalie","Non contrôlé").contains(str(x,"result",30)));str(x,"at",100);str(x,"note",600);str(x,"method",100);if(x.has("issueId"))identifier(x,"issueId");}
        }
        require(active<=1);ids.clear();
        for(int i=0;i<issues.length();i++){JSONObject o=issues.getJSONObject(i);require(ids.add(identifier(o,"id")));identifier(o,"roundId");str(o,"place",120);str(o,"check",160);str(o,"description",600);str(o,"created",100);require(o.get("training") instanceof Boolean);
            require(Arrays.asList("Faible","Modérée","Élevée","Critique").contains(str(o,"severity",30)));require(Arrays.asList("Ouverte","En cours","Résolue").contains(str(o,"status",30)));
            JSONArray e=array(o,"events",50);for(int j=0;j<e.length();j++)require(e.get(j) instanceof String&&e.getString(j).length()<=1000);
        }
    }
}
