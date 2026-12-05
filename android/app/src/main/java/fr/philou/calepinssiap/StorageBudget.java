package fr.philou.calepinssiap;

/** Bounded policy: compatible atomic JSON/AES-GCM; conservative heap tiers. */
final class StorageBudget {
    static final int MIB=1024*1024;
    static final int NOTE_LIMIT=64*MIB;
    static final int MAX_AUDIO_BYTES=8*MIB;
    static final int AUDIO_BITRATE=32000;
    static final long MAX_AUDIO_DURATION=30*60*1000L;
    static final int MAX_PDF_BYTES=8*MIB;
    private static final long RESERVE=128*1024L;
    private static final long DISK_RESERVE=16L*MIB;
    private StorageBudget(){}
    static int quota(long heapLimit){
        if(heapLimit>=768L*MIB)return NOTE_LIMIT;
        if(heapLimit>=512L*MIB)return 48*MIB;
        return 32*MIB;
    }
    static boolean canWrite(long proposed,long existing,long free,long heapLimit){
        // Permit reducing existing legacy data if it is above the adaptive quota.
        return proposed>=0&&proposed<=NOTE_LIMIT&&proposed<=Math.max(quota(heapLimit),existing)
            &&free>=proposed+DISK_RESERVE+65536;
    }
    static int attachmentBytes(long used,long diskFree,long heapLimit,int max){
        used=Math.max(0,used);
        long limit=heapLimit<256L*MIB?24L*MIB:quota(heapLimit);
        long jsonRoom=Math.max(0,limit-used-RESERVE);
        long rawRoom=jsonRoom*3/4;
        long diskRoom=Math.max(0,diskFree-DISK_RESERVE-used-RESERVE);
        long safe=Math.min(max,Math.min(rawRoom,diskRoom*3/7));
        return safe<96*1024?0:(int)safe;
    }
    static int audioBytes(long used,long diskFree,long heapLimit){
        return attachmentBytes(used,diskFree,heapLimit,heapLimit>=512L*MIB?MAX_AUDIO_BYTES:4*MIB);
    }
    static long durationMillis(int budget){
        if(budget<96*1024)return 0;
        return Math.min(MAX_AUDIO_DURATION,(budget-16384L)*1000/4500);
    }
    static long estimatedDecodedBytes(int encodedLength){return Math.max(0,encodedLength)*3L/4;}
}
