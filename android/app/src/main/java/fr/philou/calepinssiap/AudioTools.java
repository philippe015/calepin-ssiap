package fr.philou.calepinssiap;

import android.media.MediaDataSource;
import android.util.Base64;
import java.io.*;
import java.util.*;
import org.json.*;

final class AudioTools {
    static final int MAX_BYTES=StorageBudget.MAX_AUDIO_BYTES,MAX_CLIPS=6;
    static final long MAX_DURATION=StorageBudget.MAX_AUDIO_DURATION;
    static final int TRANSCRIPT_LIMIT=24000;
    static String cleanTranscript(String s){if(s==null)return "";int end=Math.min(s.length(),TRANSCRIPT_LIMIT);if(end>0&&Character.isHighSurrogate(s.charAt(end-1)))end--;return s.substring(0,end);}
    private AudioTools(){}
    static int count(JSONObject note){JSONArray a=note.optJSONArray("audio");return a==null?0:a.length();}
    static String cleanName(String s){s=s==null?"":s.replaceAll("[\\p{Cntrl}/\\\\]"," ").trim();if(s.length()>100)s=s.substring(0,100);return s.isEmpty()?"Enregistrement audio":s;}
    static String duration(long ms){long seconds=Math.max(0,ms)/1000;return String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60);}
    static String searchText(JSONObject note){JSONArray a=note.optJSONArray("audio");StringBuilder b=new StringBuilder();if(a!=null)for(int i=0;i<a.length();i++){JSONObject c=a.optJSONObject(i);if(c!=null)b.append(c.optString("name")).append(' ').append(cleanTranscript(c.optString("transcript"))).append(' ');}return b.toString();}
    static void cleanCache(File dir){File[] files=dir.listFiles();if(files!=null)for(File f:files)if(f.isFile()&&f.getName().startsWith("calepin-audio-")&&f.getName().endsWith(".m4a"))f.delete();}
    static byte[] bytes(JSONObject clip)throws IOException{
        String data=clip.optString("data","");
        if(data.isEmpty()||data.length()>((MAX_BYTES+2)/3)*4)throw new IOException("Taille audio");
        byte[] raw;try{raw=Base64.decode(data,Base64.NO_WRAP);}catch(IllegalArgumentException e){throw new IOException("Audio invalide",e);}
        if(raw.length<16||raw.length>MAX_BYTES||raw[4]!='f'||raw[5]!='t'||raw[6]!='y'||raw[7]!='p')throw new IOException("Format M4A");
        return raw;
    }
    static JSONObject fromFile(File file,long duration)throws Exception{
        if(file.length()<16||file.length()>MAX_BYTES)throw new IOException("Taille audio");
        byte[] raw;
        try(InputStream in=new FileInputStream(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n,total=0;
            while((n=in.read(buf))!=-1){total+=n;if(total>MAX_BYTES)throw new IOException("Audio trop volumineux");out.write(buf,0,n);}raw=out.toByteArray();
        }
        try{
            JSONObject clip=new JSONObject();clip.put("id",UUID.randomUUID().toString());clip.put("name","Audio "+new java.text.SimpleDateFormat("dd-MM-yyyy HH-mm-ss",Locale.FRANCE).format(new Date()));clip.put("durationMs",duration);clip.put("createdAt",System.currentTimeMillis());clip.put("data",Base64.encodeToString(raw,Base64.NO_WRAP));bytes(clip);return clip;
        }finally{Arrays.fill(raw,(byte)0);}
    }
    static JSONArray importClips(JSONObject note)throws Exception{
        JSONArray a=note.optJSONArray("audio"),out=new JSONArray();if(a==null)return out;
        if(a.length()>MAX_CLIPS)throw new IOException("Trop d’audios");
        Set<String> ids=new HashSet<>();
        for(int i=0;i<a.length();i++){
            JSONObject raw=a.getJSONObject(i);byte[] decoded=bytes(raw);Arrays.fill(decoded,(byte)0);
            long duration=raw.optLong("durationMs",-1);if(duration<0||duration>MAX_DURATION+1000)throw new IOException("Durée audio");
            String id=raw.optString("id");if(id.isEmpty()||id.length()>100||!ids.add(id)){id=UUID.randomUUID().toString();ids.add(id);}
            JSONObject c=new JSONObject();c.put("id",id);c.put("name",cleanName(raw.optString("name")));c.put("durationMs",duration);c.put("createdAt",Math.max(0,raw.optLong("createdAt")));c.put("data",raw.getString("data"));c.put("transcript",cleanTranscript(raw.optString("transcript","")));out.put(c);
        }
        return out;
    }
    static final class MemorySource extends MediaDataSource{
        private byte[] data;
        MemorySource(byte[] data){this.data=data;}
        @Override public synchronized int readAt(long pos,byte[] buffer,int offset,int size)throws IOException{
            if(data==null)throw new IOException("Closed");if(pos<0)throw new IOException("Position");if(size==0)return 0;if(pos>=data.length)return -1;int n=Math.min(size,data.length-(int)pos);System.arraycopy(data,(int)pos,buffer,offset,n);return n;
        }
        @Override public synchronized long getSize(){return data==null?0:data.length;}
        @Override public synchronized void close(){if(data!=null){Arrays.fill(data,(byte)0);data=null;}}
    }
}
