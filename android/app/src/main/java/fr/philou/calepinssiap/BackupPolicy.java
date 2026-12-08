package fr.philou.calepinssiap;
final class BackupPolicy {
    static final int EXTRA_LIMIT=12*1024*1024;
    private BackupPolicy(){}
    static String type(String group,String key){
        if(group.equals("profile")){
            if(key.equals("profile")||key.equals("themeMode"))return "string";
            if(key.equals("compactPhotos")||key.equals("backupReminder"))return "boolean";
            if(key.equals("aiBackendMode"))return "string";
        }
        if(group.equals("planning")&&(key.equals("target-minutes")||key.matches("leave-base-(19[0-9]{2}|20[0-9]{2}|2100)")))return "int";
        if(group.equals("library")&&key.equals("favorites"))return "set";
        if(group.equals("library")&&key.matches("memo-fav-(1-(1\\.[12]|2\\.[1-8]|3\\.[1-5]|4\\.[1-7]|5\\.[12])|2-(1\\.[1-9]|2\\.[1-3]|3\\.[12]|4\\.[12]))"))return "boolean";
        if(group.equals("library")&&key.matches("smart-(1-(1\\.[12]|2\\.[1-8]|3\\.[1-5]|4\\.[1-7]|5\\.[12])-[012]|2-(1\\.[1-9]|2\\.[1-3]|3\\.[12]|4\\.[12])-0)"))return "string";
        if(group.equals("library")&&key.matches("done2-(1\\.[1-9]|2\\.[1-3]|3\\.[12]|4\\.[12])"))return "boolean";
        if(group.equals("library")&&key.matches("done-(1\\.[12]|2\\.[1-8]|3\\.[1-5]|4\\.[1-7]|5\\.[12])"))return "boolean";
        if(group.equals("qcm")){
            if(key.equals("personal-bank"))return "boolean";
            if(key.matches("missed-[12]"))return "set";
            if(key.matches("sessions-[12]|learning-v1-(personal|bundled)-[12]-(today|goal)"))return "int";
            if(key.matches("last-[12]|draft-(personal|bundled)-[12]|history-(personal|bundled)-[12](-chapters)?|learning-v1-(personal|bundled)-[12](-day)?"))return "string";
        }
        if(group.equals("regulation")){
            if(key.equals("history"))return "string";
            if(key.matches("answer-[A-Za-z0-9 .()à-]{1,60}"))return "int";
            if(key.matches("favorite-[A-Za-z0-9 .()à-]{1,60}"))return "boolean";
        }
        if(group.equals("oral")){
            if(key.equals("used")||key.equals("course-favorites"))return "set";
            if(key.matches("eval-([0-9]|[1-5][0-9])"))return "int";
        }
        if(group.equals("oralQcm")){
            if(key.equals("missed"))return "set";
            if(key.equals("history")||key.equals("last-result"))return "string";
            if(key.matches("(attempt|correct)-([0-9]|[1-5][0-9])"))return "int";
        }
        if((group.equals("pc")||group.equals("ssi"))&&key.equals("history"))return "string";
        if(group.equals("rounds")&&key.equals("state"))return "string";
        if(group.equals("expert")&&key.matches("history-[12]"))return "string";
        return "";
    }
    static boolean number(String group,String key,int n){
        if(group.equals("regulation"))return n>=-1&&n<=1;
        if(group.equals("oral"))return n>=0&&n<=31;
        if(group.equals("planning"))return key.equals("target-minutes")?n>=0&&n<=44640:n>=-1&&n<=366;
        if(key.endsWith("-goal"))return n==10||n==20||n==40||n==80;
        return n>=0&&n<=100000000;
    }
}
