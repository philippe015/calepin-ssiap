package fr.philou.calepinssiap;

public final class BackupPasswordTest {
    private static void check(boolean condition){if(!condition)throw new AssertionError();}
    public static void main(String[] args){
        check(!BackupPassword.longEnough("1234"));
        check(BackupPassword.longEnough("abcdefghijkl"));
        check(BackupPassword.isPin("0372"));
        check(!BackupPassword.isPin("372"));
        check(!BackupPassword.isPin("00372"));
        check(!BackupPassword.isPin("03 2"));
        check(!BackupPassword.isPin("03A2"));
        System.out.println("PASS: validation du PIN à quatre chiffres et du mot de passe long");
    }
}
