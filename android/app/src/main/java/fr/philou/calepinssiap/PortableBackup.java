package fr.philou.calepinssiap;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.AtomicFile;
import android.util.Base64;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class PortableBackup {
    private static final String[] V2={"profile","planning","library","qcm","regulation","oral","oralQcm","pc","ssi","rounds","expert"};
    static final String[] GROUPS,V4;
    static {
        List<String> groups=new ArrayList<>(Arrays.asList(V2));
        Collections.addAll(groups,"technical","aps","terrain","collective","legal","workshopAPS","workshopPC","workshopTERRAIN");
        V4=groups.toArray(new String[0]);
        groups.add("sst");
        GROUPS=groups.toArray(new String[0]);
    }
    private static final String[] LEGACY={"profile","planning","library","qcm"};
    private static final String BANK="ssiap-qcm-bank.json";
    private PortableBackup(){}
    private static SharedPreferences prefs(Context context,SharedPreferences profile,String group){
        if(group.equals("profile"))return profile;
        String name;
        switch(group){
            case "planning":name="planning-pro";break;case "library":name="ssiap-library";break;case "qcm":name="qcm-academy";break;
            case "regulation":name="ssiap-regulation";break;case "oral":name="ssiap-oral";break;case "oralQcm":name="ssiap-oral-qcm";break;
            case "pc":name="ssiap-pc";break;case "ssi":name="ssiap-ssi-simulator";break;case "rounds":name="ssiap-rounds";break;case "expert":name="ssiap-expert-exam";break;
            case "technical":name="technical-memos";break;
            case "sst":name="formation-sst-v1";break;
            case "aps":name="formation-aps";break;
            case "terrain":name="terrain-academy-v1";break;
            case "collective":name="ccn-bookmarks";break;
            case "legal":name="legal-favorites";break;
            case "workshopAPS":name="ateliers-APS";break;
            case "workshopPC":name="ateliers-PC";break;
            case "workshopTERRAIN":name="ateliers-TERRAIN";break;
            default:throw new IllegalArgumentException("Groupe inconnu");
        }
        return context.getSharedPreferences(name,Context.MODE_PRIVATE);
    }
    private static AtomicFile bank(Context c){return new AtomicFile(new File(c.getFilesDir(),BANK));}
    private static byte[] readBank(Context c)throws Exception{
        AtomicFile file=bank(c);
        try(InputStream in=file.openRead();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[16384];int n,total=0;
            while((n=in.read(buf))!=-1){total+=n;if(total>4*1024*1024)throw new IOException("Banque trop volumineuse");out.write(buf,0,n);}
            byte[] bytes=out.toByteArray();QcmAcademy.validatePortableBank(bytes);return bytes;
        }catch(FileNotFoundException e){if(file.getBaseFile().exists()||new File(file.getBaseFile().getPath()+".bak").exists())throw e;return null;}
    }
    static JSONObject capture(Context c,SharedPreferences profile)throws Exception{
        JSONObject state=new JSONObject();state.put("schema",BackupPolicy.PORTABLE_SCHEMA);
        for(String group:GROUPS){
            JSONObject values=new JSONObject();
            for(Map.Entry<String,?> entry:prefs(c,profile,group).getAll().entrySet()){
                String key=entry.getKey(),type=TrainingBackup.type(group,key);if(type.isEmpty())continue;Object value=entry.getValue();
                if(type.equals("set")){
                    if(!(value instanceof Set))throw new IOException("Type");
                    JSONArray arr=new JSONArray();ArrayList<String> sorted=new ArrayList<>();for(Object o:(Set<?>)value){if(!(o instanceof String))throw new IOException("Type");sorted.add((String)o);}Collections.sort(sorted);for(String v:sorted)arr.put(v);values.put(key,arr);
                }else values.put(key,value);
            }
            state.put(group,values);
        }
        byte[] raw=readBank(c);
        if(raw!=null){try{state.put("personalBank",Base64.encodeToString(raw,Base64.NO_WRAP));}finally{Arrays.fill(raw,(byte)0);}}
        validate(state);
        return state;
    }
    private static void validateString(String group,String key,String value)throws Exception{
        if(value.length()>2*1024*1024)throw new IOException("Valeur trop longue");
        if(group.equals("library")&&key.startsWith("smart-")){if(value.length()>40||!SmartLearning.validKey(key))throw new IOException("Carte inconnue");SmartLearning.State.parse(value);}
        if(group.equals("profile")){
            if(key.equals("profile")&&(value.trim().isEmpty()||value.length()>1024))throw new IOException("Profil");
            if(key.equals("themeMode")&&!Arrays.asList("auto","light","dark").contains(value))throw new IOException("Thème");
            if(key.equals("aiBackendMode")&&!Arrays.asList("auto","cpu","gpu").contains(value))throw new IOException("Mode IA");
        }
        if(group.equals("qcm")){
            if(key.startsWith("history-")&&!key.endsWith("-chapters")){JSONArray list=new JSONArray(value);if(list.length()>100)throw new IOException("Historique");for(int i=0;i<list.length();i++)list.getJSONObject(i);}
            else if(key.startsWith("draft-")||key.endsWith("-chapters")||(key.startsWith("learning-v1-")&&!key.endsWith("-day")))new JSONObject(value);
            else if(key.endsWith("-day")){if(!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))throw new IOException("Date");java.time.LocalDate.parse(value);}
            else if(key.startsWith("last-")&&value.length()>40)throw new IOException("Note");
        }
    }
    private static void validateNew(String group,String key,String value)throws Exception{
        if(group.equals("rounds")){RoundBackupValidation.validate(new JSONObject(value));return;}
        if(group.equals("expert")){
            JSONArray list=new JSONArray(value);if(list.length()>50)throw new IOException("Historique Expert");
            for(int i=0;i<list.length();i++){JSONObject row=list.getJSONObject(i);row.getString("date");row.getString("grade");JSONObject chapters=row.getJSONObject("chapters");if(chapters.length()>100)throw new IOException("Chapitres");
                Iterator<String> keys=chapters.keys();while(keys.hasNext()){JSONObject c=chapters.getJSONObject(keys.next());int good=c.getInt("correct"),total=c.getInt("total");if(total<1||total>40||good<0||good>total)throw new IOException("Score");}}
            return;
        }
        if(Arrays.asList("regulation","oralQcm","pc","ssi").contains(group)&&key.equals("history")){
            JSONArray list=new JSONArray(value);if(list.length()>50)throw new IOException("Historique");
            for(int i=0;i<list.length();i++)if(!(list.get(i) instanceof String)||list.getString(i).length()>2000)throw new IOException("Historique");
        }else if(group.equals("oralQcm")&&key.equals("last-result")&&value.length()>100)throw new IOException("Résultat");
    }
    static String[] groups(JSONObject state){int schema=state.optInt("schema");return schema==1?LEGACY:schema<4?V2:schema==4?V4:GROUPS;}
    static void validate(JSONObject state)throws Exception{
        if(state==null||(state.optInt("schema")<1||state.optInt("schema")>BackupPolicy.PORTABLE_SCHEMA)||state.toString().getBytes(StandardCharsets.UTF_8).length>BackupPolicy.EXTRA_LIMIT)throw new IOException("Format ou taille Backup Pro");
        Iterator<String> groups=state.keys();while(groups.hasNext()){String k=groups.next();if(!Arrays.asList(groups(state)).contains(k)&&!k.equals("schema")&&!k.equals("personalBank"))throw new IOException("Groupe inconnu");}
        for(String group:groups(state)){
            JSONObject values=state.getJSONObject(group);if(values.length()>(group.equals("sst")?400:group.equals("terrain")?320:250))throw new IOException("Trop de paramètres");
            Iterator<String> keys=values.keys();while(keys.hasNext()){
                String key=keys.next(),type=TrainingBackup.type(group,key);Object value=values.get(key);
                switch(type){
                    case "boolean":if(!(value instanceof Boolean))throw new IOException("Booléen");break;
                    case "long":
                        if(!(value instanceof Long||value instanceof Integer)||((Number)value).longValue()<0||((Number)value).longValue()>4102444800000L)
                            throw new IOException("Date de série");
                        break;
                    case "int":if(!(value instanceof Number)||((Number)value).doubleValue()!=((Number)value).intValue()||!BackupPolicy.number(group,key,((Number)value).intValue()))throw new IOException("Entier");break;
                    case "string":if(!(value instanceof String))throw new IOException("Texte");validateString(group,key,(String)value);validateNew(group,key,(String)value);TrainingBackup.validateSession(group,key,(String)value);break;
                    case "set":if(!(value instanceof JSONArray))throw new IOException("Liste");JSONArray list=(JSONArray)value;if(list.length()>5000)throw new IOException("Liste");Set<String> unique=new HashSet<>();for(int i=0;i<list.length();i++){Object item=list.get(i);if(!(item instanceof String)||((String)item).length()>100||!unique.add((String)item))throw new IOException("Identifiant");}break;
                    default:throw new IOException("Paramètre interdit");
                }
            }
        }
        if(state.has("personalBank")){
            Object o=state.get("personalBank");if(!(o instanceof String)||((String)o).length()>((4*1024*1024+2)/3)*4)throw new IOException("Banque");
            byte[] data=Base64.decode((String)o,Base64.NO_WRAP);try{QcmAcademy.validatePortableBank(data);}finally{Arrays.fill(data,(byte)0);}
        }else if(state.getJSONObject("qcm").optBoolean("personal-bank"))throw new IOException("Banque personnelle absente");
    }
    static boolean emptyDestination(Context c,SharedPreferences profile){
        AtomicFile file=bank(c);if(file.getBaseFile().exists()||new File(file.getBaseFile().getPath()+".bak").exists()||new File(file.getBaseFile().getPath()+".new").exists())return false;
        for(String group:GROUPS){if(!group.equals("profile")&&!emptyGroup(c,profile,group))return false;}
        return !prefs(c,profile,"qcm").getBoolean("personal-bank",false);
    }
    static boolean emptyGroup(Context c,SharedPreferences profile,String group){
        if(group.equals("profile"))return true; // explicitly selected preferences, never security keys
        if(group.equals("qcm")){
            File f=bank(c).getBaseFile();if(f.exists()||new File(f.getPath()+".bak").exists()||new File(f.getPath()+".new").exists())return false;
        }
        for(Map.Entry<String,?> entry:prefs(c,profile,group).getAll().entrySet()){
            if(group.equals("qcm")&&entry.getKey().equals("personal-bank")&&Boolean.FALSE.equals(entry.getValue()))continue;
            return false;
        }
        return true;
    }
    private static void writeBank(Context c,JSONObject state)throws Exception{
        if(!state.has("personalBank"))return;
        byte[] data=Base64.decode(state.getString("personalBank"),Base64.NO_WRAP);AtomicFile file=bank(c);FileOutputStream out=null;
        try{out=file.startWrite();out.write(data);file.finishWrite(out);}catch(Exception e){if(out!=null)file.failWrite(out);throw e;}finally{Arrays.fill(data,(byte)0);}
    }
    static void apply(Context c,SharedPreferences profile,JSONObject state)throws Exception{
        applySelected(c,profile,state,new LinkedHashSet<>(Arrays.asList(groups(state))));
    }
    static void applySelected(Context c,SharedPreferences profile,JSONObject state,Set<String> selected)throws Exception{
        validate(state);
        if(!Arrays.asList(groups(state)).containsAll(selected))throw new IOException("Groupe absent");
        if(selected.contains("qcm"))writeBank(c,state);
        for(String group:groups(state)){
            if(!selected.contains(group))continue;
            SharedPreferences p=prefs(c,profile,group);SharedPreferences.Editor editor=p.edit();for(String key:p.getAll().keySet())if(!TrainingBackup.type(group,key).isEmpty()&&(!group.equals("profile")||state.getJSONObject(group).has(key)))editor.remove(key);
            JSONObject values=state.getJSONObject(group);Iterator<String> keys=values.keys();
            while(keys.hasNext()){
                String k=keys.next();switch(TrainingBackup.type(group,k)){
                    case "boolean":editor.putBoolean(k,values.getBoolean(k));break;
                    case "long":editor.putLong(k,values.getLong(k));break;
                    case "int":editor.putInt(k,values.getInt(k));break;
                    case "string":editor.putString(k,values.getString(k));break;
                    case "set":Set<String> set=new HashSet<>();JSONArray a=values.getJSONArray(k);for(int i=0;i<a.length();i++)set.add(a.getString(i));editor.putStringSet(k,set);break;
                }
            }if(!editor.commit())throw new IOException("Paramètres non enregistrés : "+group);
        }
    }
    static void rollbackSelected(Context c,SharedPreferences profile,JSONObject previous,Set<String> selected)throws Exception{
        if(selected.contains("qcm")&&!previous.has("personalBank"))bank(c).delete();
        if(selected.contains("profile")){
            SharedPreferences.Editor editor=profile.edit();
            for(String key:profile.getAll().keySet())if(!TrainingBackup.type("profile",key).isEmpty())editor.remove(key);
            if(!editor.commit())throw new IOException("Annulation profil");
        }
        applySelected(c,profile,previous,selected);
    }
    static void rollbackEmpty(Context c,SharedPreferences profile,JSONObject previous)throws Exception{
        // Only called after a restore attempted on an empty destination.
        bank(c).delete();apply(c,profile,previous);
    }
}
