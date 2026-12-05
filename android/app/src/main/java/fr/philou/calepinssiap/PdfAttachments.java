package fr.philou.calepinssiap;
import android.util.Base64;
import org.json.*;
import java.io.*;
import java.util.*;

final class PdfAttachments {
    static final int MAX_COUNT=3,MAX_BYTES=StorageBudget.MAX_PDF_BYTES;
    private PdfAttachments(){}
    static int count(JSONObject n){JSONArray a=n.optJSONArray("pdfAttachments");return a==null?0:a.length();}
    static long size(JSONObject n){return StorageBudget.estimatedDecodedBytes(n.optString("data").length());}
    static String name(String value){
        String n=value==null?"":value.replaceAll("[\\p{Cntrl}/\\\\]"," ").trim();
        if(n.length()>100)n=n.substring(0,100);
        if(n.isEmpty())n="Document";
        return n.toLowerCase(Locale.ROOT).endsWith(".pdf")?n:n+".pdf";
    }
    static void validate(byte[] bytes)throws IOException{
        if(bytes.length<8||bytes.length>MAX_BYTES||bytes[0]!='%'||bytes[1]!='P'||bytes[2]!='D'||bytes[3]!='F'||bytes[4]!='-')throw new IOException("En-tête PDF invalide");
    }
    static byte[] bytes(JSONObject doc)throws IOException{
        String encoded=doc.optString("data");if(encoded.isEmpty()||encoded.length()>((MAX_BYTES+2)/3)*4)throw new IOException("Taille");
        byte[] raw;try{raw=Base64.decode(encoded,Base64.NO_WRAP);}catch(IllegalArgumentException e){throw new IOException("Base64",e);}
        try{validate(raw);return raw;}catch(IOException e){Arrays.fill(raw,(byte)0);throw e;}
    }
    static JSONObject fromStream(InputStream stream,String filename,int budget)throws Exception{
        if(stream==null)throw new IOException("Source");
        try(InputStream in=stream;ByteArrayOutputStream out=new ByteArrayOutputStream()){
            int limit=Math.min(budget,MAX_BYTES),n,total=0;byte[] buffer=new byte[16384];
            while((n=in.read(buffer))!=-1){total+=n;if(total>limit)throw new IOException("Taille");out.write(buffer,0,n);}
            byte[] raw=out.toByteArray();try{validate(raw);JSONObject doc=new JSONObject();doc.put("id",UUID.randomUUID().toString());doc.put("name",name(filename));doc.put("data",Base64.encodeToString(raw,Base64.NO_WRAP));return doc;}finally{Arrays.fill(raw,(byte)0);}
        }
    }
    static JSONArray importClips(JSONObject note)throws Exception{
        JSONArray a=note.optJSONArray("pdfAttachments"),out=new JSONArray();if(a==null)return out;
        if(a.length()>MAX_COUNT)throw new IOException("Trop de PDF");Set<String> ids=new HashSet<>();
        for(int i=0;i<a.length();i++){JSONObject raw=a.getJSONObject(i);byte[] decoded=bytes(raw);Arrays.fill(decoded,(byte)0);String id=raw.optString("id");if(id.isEmpty()||id.length()>100||!ids.add(id)){id=UUID.randomUUID().toString();ids.add(id);}
            JSONObject doc=new JSONObject();doc.put("id",id);doc.put("name",name(raw.optString("name")));doc.put("data",raw.getString("data"));out.put(doc);}
        return out;
    }
    static long cleanTemp(File cache,long now){
        long freed=0;File[][] groups={cache.listFiles(),new File(cache,"camera").listFiles()};
        for(int i=0;i<groups.length;i++)if(groups[i]!=null)for(File f:groups[i]){
            String n=f.getName();boolean eligible=i==0?n.matches("calepin-audio-[A-Za-z0-9_-]+\\.m4a"):n.matches("calepin-[A-Za-z0-9_-]+\\.jpg");
            if(eligible&&f.isFile()&&f.lastModified()>0&&now-f.lastModified()>86400000L){long size=f.length();if(f.delete())freed+=size;}
        }return freed;
    }
}
