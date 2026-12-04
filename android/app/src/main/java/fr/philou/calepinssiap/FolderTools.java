package fr.philou.calepinssiap;
import org.json.JSONObject;
import android.graphics.Color;

final class FolderTools {
    static final String[] DEFAULTS={"SSIAP 1","SSIAP 2","APS","SST","Recyclages"};
    static final String[] COLOR_NAMES={"Cyan","Bleu","Vert","Orange","Violet","Rose"};
    private static final String[] DARK={"#67E8F9","#93C5FD","#86EFAC","#FDBA74","#D8B4FE","#F9A8D4"};
    private static final String[] LIGHT={"#075985","#1D4ED8","#166534","#9A3412","#6B21A8","#9D174D"};
    private FolderTools(){}
    static String clean(String s){if(s==null)return "";s=s.replaceAll("[\\p{Cntrl}/\\\\]"," ").trim().replaceAll("\\s+"," ");int n=Math.min(s.length(),64);if(n>0&&Character.isHighSurrogate(s.charAt(n-1)))n--;return s.substring(0,n).trim();}
    static String folder(JSONObject n){return clean(n.optString("folder",""));}
    static String chapter(JSONObject n){return folder(n).isEmpty()?"":clean(n.optString("chapter",""));}
    static String path(JSONObject n){String f=folder(n),c=chapter(n);return c.isEmpty()?f:f+" / "+c;}
    static int color(JSONObject n){return Math.max(0,Math.min(COLOR_NAMES.length-1,n.optInt("folderColor",0)));}
    static int androidColor(int color,boolean dark){return Color.parseColor((dark?DARK:LIGHT)[Math.max(0,Math.min(COLOR_NAMES.length-1,color))]);}
    static void assign(JSONObject n,String folder,String chapter,int color){
        try{String f=clean(folder);if(f.isEmpty()){n.remove("folder");n.remove("chapter");n.remove("folderColor");}
            else{n.put("folder",f);n.put("chapter",clean(chapter));n.put("folderColor",Math.max(0,Math.min(COLOR_NAMES.length-1,color)));}}
        catch(Exception e){throw new IllegalArgumentException(e);}
    }
    static void copy(JSONObject from,JSONObject to){assign(to,folder(from),chapter(from),color(from));}
}
