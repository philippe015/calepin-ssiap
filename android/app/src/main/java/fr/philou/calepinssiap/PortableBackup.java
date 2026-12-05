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
    private static final String[] GROUPS={"profile","planning","library","qcm"};
    private static final String BANK="ssiap-qcm-bank.json";
    private PortableBackup(){}
    private static SharedPreferences prefs(Context context,SharedPreferences profile,String group){
        if(group.equals("profile"))return profile;
        return context.getSharedPreferences(group.equals("planning")?"planning-pro":group.equals("library")?"ssiap-library":"qcm-academy",Context.MODE_PRIVATE);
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
        JSONObject state=new JSONObject();state.put("schema",1);
        for(String group:GROUPS){
            JSONObject values=new JSONObject();
            for(Map.Entry<String,?> entry:prefs(c,profile,group).getAll().entrySet()){
                String key=entry.getKey(),type=BackupPolicy.type(group,key);if(type.isEmpty())continue;Object value=entry.getValue();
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
        if(group.equals("profile")){
            if(key.equals("profile")&&(value.trim().isEmpty()||value.length()>1024))throw new IOException("Profil");
            if(key.equals("themeMode")&&!Arrays.asList("auto","light","dark").contains(value))throw new IOException("Thème");
        }
        if(group.equals("qcm")){
            if(key.startsWith("history-")&&!key.endsWith("-chapters")){JSONArray list=new JSONArray(value);if(list.length()>100)throw new IOException("Historique");for(int i=0;i<list.length();i++)list.getJSONObject(i);}
            else if(key.startsWith("draft-")||key.endsWith("-chapters")||(key.startsWith("learning-v1-")&&!key.endsWith("-day")))new JSONObject(value);
            else if(key.endsWith("-day")){if(!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))throw new IOException("Date");java.time.LocalDate.parse(value);}
            else if(key.startsWith("last-")&&value.length()>40)throw new IOException("Note");
        }
    }
    static void validate(JSONObject state)throws Exception{
        if(state==null||state.optInt("schema")!=1||state.toString().getBytes(StandardCharsets.UTF_8).length>BackupPolicy.EXTRA_LIMIT)throw new IOException("Format ou taille Backup Pro");
        Iterator<String> groups=state.keys();while(groups.hasNext()){String k=groups.next();if(!Arrays.asList(GROUPS).contains(k)&&!k.equals("schema")&&!k.equals("personalBank"))throw new IOException("Groupe inconnu");}
        for(String group:GROUPS){
            JSONObject values=state.getJSONObject(group);if(values.length()>250)throw new IOException("Trop de paramètres");
            Iterator<String> keys=values.keys();while(keys.hasNext()){
                String key=keys.next(),type=BackupPolicy.type(group,key);Object value=values.get(key);
                switch(type){
                    case "boolean":if(!(value instanceof Boolean))throw new IOException("Booléen");break;
                    case "int":if(!(value instanceof Number)||((Number)value).doubleValue()!=((Number)value).intValue()||!BackupPolicy.number(group,key,((Number)value).intValue()))throw new IOException("Entier");break;
                    case "string":if(!(value instanceof String))throw new IOException("Texte");validateString(group,key,(String)value);break;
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
        for(String group:new String[]{"planning","library","qcm"}){
            for(String key:prefs(c,profile,group).getAll().keySet())if(!key.equals("personal-bank")||!group.equals("qcm"))return false;
        }
        return !prefs(c,profile,"qcm").getBoolean("personal-bank",false);
    }
    private static void writeBank(Context c,JSONObject state)throws Exception{
        if(!state.has("personalBank"))return;
        byte[] data=Base64.decode(state.getString("personalBank"),Base64.NO_WRAP);AtomicFile file=bank(c);FileOutputStream out=null;
        try{out=file.startWrite();out.write(data);file.finishWrite(out);}catch(Exception e){if(out!=null)file.failWrite(out);throw e;}finally{Arrays.fill(data,(byte)0);}
    }
    static void apply(Context c,SharedPreferences profile,JSONObject state)throws Exception{
        validate(state);writeBank(c,state);
        for(String group:GROUPS){
            SharedPreferences p=prefs(c,profile,group);SharedPreferences.Editor editor=p.edit();for(String key:p.getAll().keySet())if(!BackupPolicy.type(group,key).isEmpty())editor.remove(key);
            JSONObject values=state.getJSONObject(group);Iterator<String> keys=values.keys();
            while(keys.hasNext()){
                String k=keys.next();switch(BackupPolicy.type(group,k)){
                    case "boolean":editor.putBoolean(k,values.getBoolean(k));break;
                    case "int":editor.putInt(k,values.getInt(k));break;
                    case "string":editor.putString(k,values.getString(k));break;
                    case "set":Set<String> set=new HashSet<>();JSONArray a=values.getJSONArray(k);for(int i=0;i<a.length();i++)set.add(a.getString(i));editor.putStringSet(k,set);break;
                }
            }if(!editor.commit())throw new IOException("Paramètres non enregistrés : "+group);
        }
    }
    static void rollbackEmpty(Context c,SharedPreferences profile,JSONObject previous)throws Exception{
        // Only called after a restore attempted on an empty destination.
        bank(c).delete();apply(c,profile,previous);
    }
}
