package fr.philou.calepinssiap;
public final class BackupPolicyTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(BackupPolicy.type("qcm","learning-v1-bundled-2-today").equals("int"));
        check(BackupPolicy.type("qcm","history-personal-1-chapters").equals("string"));
        check(BackupPolicy.type("qcm","missed-2").equals("set"));
        check(BackupPolicy.type("qcm","answer-sounds").equals("boolean"));
        check(BackupPolicy.type("profile","answer-sounds").isEmpty());
        check(BackupPolicy.portableSchema(11)==0 && BackupPolicy.portableSchema(12)==1
            && BackupPolicy.portableSchema(13)==2 && BackupPolicy.portableSchema(14)==3
            && BackupPolicy.portableSchema(15)==4 && BackupPolicy.portableSchema(16)==5 && BackupPolicy.portableSchema(17)==0);
        check(BackupPolicy.type("qcm","show-pictures").equals("boolean"));
        check(BackupPolicy.type("expert","illustrations").equals("boolean"));
        check(BackupPolicy.type("qcm","draft-bundled-1").equals("string"));
        check(BackupPolicy.type("profile","encrypted").isEmpty());
        check(BackupPolicy.type("profile","appLock").isEmpty());
        check(BackupPolicy.type("profile","lastBackup").isEmpty());
        check(BackupPolicy.type("planning","leave-base-2027").equals("int"));
        check(BackupPolicy.type("planning","leave-base-9999").isEmpty());
        check(!BackupPolicy.number("planning","target-minutes",44641));
        check(!BackupPolicy.number("qcm","learning-v1-bundled-1-goal",11));
        check(BackupPolicy.number("qcm","learning-v1-bundled-1-goal",40));
        check(BackupPolicy.type("regulation","answer-MS 14 à MS 17").equals("int"));
        check(BackupPolicy.type("regulation","favorite-Art. 2 (SSIAP)").equals("boolean"));
        check(BackupPolicy.number("regulation","answer-MS 53",-1));
        check(!BackupPolicy.number("regulation","answer-MS 53",2));
        check(BackupPolicy.type("oral","eval-59").equals("int"));
        check(BackupPolicy.type("oral","eval-60").isEmpty());
        check(BackupPolicy.number("oral","eval-0",31));
        check(!BackupPolicy.number("oral","eval-0",32));
        check(BackupPolicy.type("oralQcm","attempt-59").equals("int"));
        check(BackupPolicy.type("pc","history").equals("string"));
        check(BackupPolicy.type("ssi","history").equals("string"));
        check(BackupPolicy.type("ssi","qcm-progress-01").equals("int")&&BackupPolicy.type("ssi","qcm-progress-45").equals("int"));
        check(BackupPolicy.type("ssi","qcm-progress-00").isEmpty()&&BackupPolicy.type("ssi","qcm-progress-61").isEmpty());
        check(BackupPolicy.type("ssi","qcm-progress-46").equals("int")&&BackupPolicy.type("ssi","qcm-progress-60").equals("int"));
        check(BackupPolicy.number("ssi","qcm-progress-60",1)&&BackupPolicy.number("ssi","qcm-progress-60",2)&&!BackupPolicy.number("ssi","qcm-progress-60",3));
        check(BackupPolicy.number("ssi","qcm-progress-01",1)&&BackupPolicy.number("ssi","qcm-progress-45",2)&&!BackupPolicy.number("ssi","qcm-progress-01",3));
        check(BackupPolicy.type("rounds","state").equals("string"));
        check(BackupPolicy.type("expert","history-2").equals("string"));
        check(BackupPolicy.type("profile","aiBackendMode").equals("string"));
        check(BackupPolicy.type("profile","backupReminder").equals("boolean"));
        check(BackupPolicy.type("profile","aiModelName").isEmpty());
        check(BackupPolicy.type("profile","idleMinutes").isEmpty());
        check(BackupPolicy.type("profile","securityLog").isEmpty());
        check(BackupPolicy.type("unknown","history").isEmpty());
        check(BackupPolicy.type("library","done-1.1").equals("boolean"));
        check(BackupPolicy.type("library","done-2.8").equals("boolean"));
        check(BackupPolicy.type("library","done-5.2").equals("boolean"));
        check(BackupPolicy.type("library","done-5.3").isEmpty());
        check(BackupPolicy.type("library","done-2x8").isEmpty());
        check(BackupPolicy.type("library","done2-1.9").equals("boolean"));
        check(BackupPolicy.type("library","done2-4.2").equals("boolean"));
        check(BackupPolicy.type("library","done2-4.3").isEmpty());
        check(BackupPolicy.type("library","done2-5.1").isEmpty());
        check(BackupPolicy.type("library","smart-1-1.1-2").equals("string"));
        check(BackupPolicy.type("library","smart-2-4.2-0").equals("string"));
        check(BackupPolicy.type("library","smart-2-4.2-1").isEmpty());
        check(BackupPolicy.type("library","smart-1-tech-ke-detecteur-optique").equals("string"));
        check(BackupPolicy.type("library","smart-2-tech-ke-briefing").equals("string"));
        check(BackupPolicy.type("library","smart-2-tech-ke-detecteur-optique").isEmpty());
        check(BackupPolicy.type("library","smart-1-tech-inconnu").isEmpty());
        check(BackupPolicy.type("library","memo-fav-2-4.2").equals("boolean"));
        check(BackupPolicy.type("library","memo-fav-2-4.3").isEmpty());
        System.out.println("PASS: portable backup allowlist and validated ranges, no device security settings");
    }
}
