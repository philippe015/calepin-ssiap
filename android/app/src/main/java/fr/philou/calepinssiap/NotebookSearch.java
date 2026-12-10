package fr.philou.calepinssiap;
import java.text.Normalizer;
import java.util.Locale;
final class NotebookSearch {
    private NotebookSearch(){}
    static String normalize(String s){
        return Normalizer.normalize(s==null?"":s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).trim();
    }
    static boolean matches(String query,String text){
        String q=normalize(query);if(q.isEmpty())return true;
        String hay=normalize(text);for(String term:q.split("\\s+"))if(!hay.contains(term))return false;
        return true;
    }
    static boolean folderMatches(String filter,String path){
        if(filter==null||filter.isEmpty())return true;
        if(filter.equals("\u0001"))return path.isEmpty();
        return path.equals(filter)||path.startsWith(filter+" / ");
    }
    static boolean mediaMatches(int mode,boolean pdf,boolean photo,boolean audio,boolean ink){
        switch(mode){case 0:return true;case 1:return pdf;case 2:return photo;case 3:return audio;case 4:return ink;case 5:return !pdf&&!photo&&!audio&&!ink;default:return false;}
    }
    static String suggestedFolder(String text){
        String s=normalize(text);String result="";
        String[] terms={"ssiap\\s*1","ssiap\\s*2","aps","sst","recyclage[s]?"};
        String[] folders={"SSIAP 1","SSIAP 2","APS","SST","Recyclages"};
        for(int i=0;i<terms.length;i++)if(java.util.regex.Pattern.compile("\\b"+terms[i]+"\\b").matcher(s).find()){
            if(!result.isEmpty())return "";result=folders[i];
        }
        return result;
    }
}
