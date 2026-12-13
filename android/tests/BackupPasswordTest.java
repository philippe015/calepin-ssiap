package fr.philou.calepinssiap;

import java.util.HashSet;

public final class BackupPasswordTest {
    private static void check(boolean condition){if(!condition)throw new AssertionError();}
    public static void main(String[] args){
        check(!BackupPassword.longEnough("1234"));
        check(!BackupPassword.longEnough("abcdefghijk"));
        check(BackupPassword.longEnough("abcdefghijkl"));
        check(BackupPassword.length("été+\uD83D\uDD25")==5);
        HashSet<String> samples=new HashSet<>();
        for(int i=0;i<128;i++){
            String code=BackupPassword.generate();
            check(code.matches("[2-9A-HJ-NP-Z]{4}(-[2-9A-HJ-NP-Z]{4}){3}"));
            check(BackupPassword.longEnough(code)&&samples.add(code));
        }
        System.out.println("PASS: generated recovery code format and manual password length");
    }
}
