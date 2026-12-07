package fr.philou.calepinssiap;
import org.json.*;
public final class RoundBackupValidationTest {
    private static void reject(JSONObject root)throws Exception{
        boolean failed=false;try{RoundBackupValidation.validate(root);}catch(Exception e){failed=true;}
        if(!failed)throw new AssertionError("Structure invalide acceptée");
    }
    private static JSONObject fixture()throws Exception{
        JSONObject root=new JSONObject();
        JSONArray points=new JSONArray().put(new JSONObject().put("place","Accueil").put("check","Dégagements"));
        root.put("routes",new JSONArray().put(new JSONObject().put("id","route-1").put("qrId","qr-1").put("name","Test").put("points",points)));
        JSONObject check=new JSONObject().put("at","07/12/2026 10:00:00").put("result","Anomalie").put("note","Obstacle fictif").put("method","Manuel").put("issueId","issue-1");
        JSONObject run=new JSONObject().put("id","run-1").put("routeId","route-1").put("qrId","qr-1").put("name","Test").put("start","07/12/2026 10:00:00").put("end","").put("training",false).put("points",points).put("checks",new JSONArray().put(check));
        root.put("rounds",new JSONArray().put(run));
        root.put("issues",new JSONArray().put(new JSONObject().put("id","issue-1").put("roundId","run-1").put("place","Accueil").put("check","Dégagements").put("description","Obstacle fictif").put("created","07/12/2026 10:00:00").put("training",false).put("severity","Élevée").put("status","Ouverte").put("events",new JSONArray())));
        return root;
    }
    public static void main(String[] args)throws Exception{
        RoundBackupValidation.validate(new JSONObject("{\"routes\":[],\"rounds\":[],\"issues\":[]}"));
        JSONObject good=fixture();RoundBackupValidation.validate(good);
        JSONObject bad=fixture();bad.getJSONArray("issues").getJSONObject(0).put("status","Inconnu");reject(bad);
        bad=fixture();bad.getJSONArray("rounds").getJSONObject(0).getJSONArray("checks").put(new JSONObject());reject(bad);
        bad=fixture();bad.getJSONArray("routes").put(bad.getJSONArray("routes").getJSONObject(0));reject(bad);
        bad=fixture();JSONObject other=new JSONObject(bad.getJSONArray("rounds").getJSONObject(0).toString());other.put("id","run-2");bad.getJSONArray("rounds").put(other);reject(bad);
        bad=fixture();bad.getJSONArray("rounds").getJSONObject(0).put("training",true);reject(bad);
        System.out.println("PASS: structure rondes, anomalies, doublons et reprise unique");
    }
}
