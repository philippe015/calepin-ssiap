package fr.philou.calepinssiap;

import java.security.SecureRandom;

final class BackupPassword {
    private static final String ALPHABET="23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final SecureRandom RANDOM=new SecureRandom();
    private BackupPassword(){}
    static int length(String value){return value.codePointCount(0,value.length());}
    static boolean longEnough(String value){return length(value)>=12;}
    static String generate(){
        StringBuilder code=new StringBuilder(19);
        for(int i=0;i<16;i++){
            if(i>0&&i%4==0)code.append('-');
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
