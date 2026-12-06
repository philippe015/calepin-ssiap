package fr.philou.calepinssiap;
import java.util.Locale;
final class AiBackendPolicy {
    private AiBackendPolicy(){}
    static String[] order(String mode,String name,long bytes){
        if("gpu".equals(mode))return new String[]{"GPU","CPU"};
        if("cpu".equals(mode))return new String[]{"CPU"};
        String filename=name==null?"":name.toLowerCase(Locale.ROOT);
        // Existing installations did not store the original filename.
        // Size is a preference heuristic, not model identification.
        boolean preferGpu=filename.contains("-gpu")||(filename.isEmpty()&&bytes>=1024L*1024*1024);
        return preferGpu?new String[]{"GPU","CPU"}:new String[]{"CPU","GPU"};
    }
}
