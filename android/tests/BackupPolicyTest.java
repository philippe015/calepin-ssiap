package fr.philou.calepinssiap;
public final class BackupPolicyTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(BackupPolicy.type("qcm","learning-v1-bundled-2-today").equals("int"));
        check(BackupPolicy.type("qcm","history-personal-1-chapters").equals("string"));
        check(BackupPolicy.type("qcm","missed-2").equals("set"));
        check(BackupPolicy.type("qcm","draft-bundled-1").equals("string"));
        check(BackupPolicy.type("profile","encrypted").isEmpty());
        check(BackupPolicy.type("profile","appLock").isEmpty());
        check(BackupPolicy.type("profile","lastBackup").isEmpty());
        check(BackupPolicy.type("planning","leave-base-2027").equals("int"));
        check(BackupPolicy.type("planning","leave-base-9999").isEmpty());
        check(!BackupPolicy.number("planning","target-minutes",44641));
        check(!BackupPolicy.number("qcm","learning-v1-bundled-1-goal",11));
        check(BackupPolicy.number("qcm","learning-v1-bundled-1-goal",40));
        System.out.println("PASS: portable backup allowlist and validated ranges, no device security settings");
    }
}
