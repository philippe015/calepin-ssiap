package fr.philou.calepinssiap;

final class BackupPassword {
    private BackupPassword(){}
    static int length(String value){return value.codePointCount(0,value.length());}
    static boolean longEnough(String value){return length(value)>=12;}
    static boolean isPin(CharSequence value){
        if(value.length()!=4)return false;
        for(int i=0;i<4;i++)if(value.charAt(i)<'0'||value.charAt(i)>'9')return false;
        return true;
    }
}
