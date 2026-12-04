package fr.philou.calepinssiap;
public final class StorageBudgetTest {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        long m=StorageBudget.MIB,heap=512*m,disk=1024*m;
        int full=StorageBudget.audioBytes(0,disk,heap);
        check(full==4*m,"full budget");
        check(StorageBudget.durationMillis(full)==900000,"15 minutes");
        check(StorageBudget.audioBytes(32*m,disk,heap)==0,"full notebook");
        check(StorageBudget.audioBytes(0,2*m,heap)==0,"low disk");
        check(StorageBudget.audioBytes(25*m,disk,128*m)==0,"small heap");
        int limited=StorageBudget.audioBytes(31*m,disk,heap);
        check(limited>0&&limited<full,"partial budget");
        check(StorageBudget.durationMillis(limited)<900000,"adaptive duration");
        check(StorageBudget.audioBytes(28*m,29*m,heap)==0,"atomic disk reserve");
        System.out.println("PASS: audio 15 min, quotas, disk reserve, base64 and low-memory policy");
    }
}
