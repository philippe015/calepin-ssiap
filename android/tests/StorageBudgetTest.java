package fr.philou.calepinssiap;
public final class StorageBudgetTest {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        long m=StorageBudget.MIB,disk=1024*m;
        check(StorageBudget.quota(128*m)==32*m,"legacy quota");
        check(StorageBudget.quota(512*m)==48*m,"medium quota");
        check(StorageBudget.quota(768*m)==64*m,"large quota");
        int full=StorageBudget.audioBytes(0,disk,768*m);
        check(full==8*m,"full budget");
        check(StorageBudget.durationMillis(full)==1800000,"30 minutes");
        check(StorageBudget.audioBytes(0,disk,256*m)==4*m,"low heap audio");
        check(StorageBudget.audioBytes(64*m,disk,768*m)==0,"full notebook");
        check(StorageBudget.audioBytes(0,2*m,768*m)==0,"low disk");
        check(StorageBudget.audioBytes(25*m,disk,128*m)==0,"small heap");
        int limited=StorageBudget.audioBytes(63*m,disk,768*m);
        check(limited>0&&limited<full,"partial budget");
        check(StorageBudget.durationMillis(limited)<1800000,"adaptive duration");
        check(StorageBudget.audioBytes(28*m,29*m,768*m)==0,"atomic disk reserve");
        check(StorageBudget.canWrite(30*m,28*m,100*m,128*m),"valid write");
        check(!StorageBudget.canWrite(33*m,28*m,100*m,128*m),"quota");
        check(!StorageBudget.canWrite(30*m,28*m,35*m,128*m),"disk reserve");
        check(StorageBudget.canWrite(39*m,40*m,100*m,128*m),"reduce legacy");
        check(!StorageBudget.canWrite(41*m,40*m,100*m,128*m),"no growth above quota");
        System.out.println("PASS: adaptive 32/48/64 MiB quotas, audio 30 min, disk reserve and growth limits");
    }
}
