package fr.philou.calepinssiap;
final class BackupPolicy {
    static final int EXTRA_LIMIT=12*1024*1024;
    private BackupPolicy(){}
    static String type(String group,String key){
        if(group.equals("profile")){
            if(key.equals("profile")||key.equals("themeMode"))return "string";
            if(key.equals("compactPhotos"))return "boolean";
        }
        if(group.equals("planning")&&(key.equals("target-minutes")||key.matches("leave-base-(19[0-9]{2}|20[0-9]{2}|2100)")))return "int";
        if(group.equals("library")&&key.equals("favorites"))return "set";
        if(group.equals("qcm")){
            if(key.equals("personal-bank"))return "boolean";
            if(key.matches("missed-[12]"))return "set";
            if(key.matches("sessions-[12]|learning-v1-(personal|bundled)-[12]-(today|goal)"))return "int";
            if(key.matches("last-[12]|draft-(personal|bundled)-[12]|history-(personal|bundled)-[12](-chapters)?|learning-v1-(personal|bundled)-[12](-day)?"))return "string";
        }
        return "";
    }
    static boolean number(String group,String key,int n){
        if(group.equals("planning"))return key.equals("target-minutes")?n>=0&&n<=44640:n>=-1&&n<=366;
        if(key.endsWith("-goal"))return n==10||n==20||n==40||n==80;
        return n>=0&&n<=100000000;
    }
}
