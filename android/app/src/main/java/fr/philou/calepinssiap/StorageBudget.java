package fr.philou.calepinssiap;

/** Bounded policy; keep the existing atomic JSON and encryption formats. */
final class StorageBudget {
    static final int MIB=1024*1024;
    static final int NOTE_LIMIT=32*MIB;
    static final int MAX_AUDIO_BYTES=4*MIB;
    static final int AUDIO_BITRATE=32000;
    static final long MAX_AUDIO_DURATION=15*60*1000L;
    private static final long RESERVE=128*1024L;
    private static final long DISK_RESERVE=8L*MIB;
    private StorageBudget(){}
    static int audioBytes(long used,long diskFree,long heapLimit){
        used=Math.max(0,used);
        // Avoid growth above the former 24 MiB on lower-heap devices via recording.
        long quota=heapLimit<256L*MIB?24L*MIB:NOTE_LIMIT;
        long jsonRoom=Math.max(0,quota-used-RESERVE);
        long rawRoom=jsonRoom*3/4; // Base64 expansion (4:3).
        // Atomic rewrite needs the entire new file plus the recording temp.
        long diskRoom=Math.max(0,diskFree-DISK_RESERVE-used-RESERVE);
        long safe=Math.min(MAX_AUDIO_BYTES,Math.min(rawRoom,diskRoom*3/7));
        return safe<96*1024?0:(int)safe;
    }
    static long durationMillis(int budget){
        if(budget<96*1024)return 0;
        // 4,000 B/s AAC plus container/encoder headroom; hard byte cap still applies.
        return Math.min(MAX_AUDIO_DURATION,(budget-16384L)*1000/4500);
    }
    static long estimatedDecodedBytes(int encodedLength){return Math.max(0,encodedLength)*3L/4;}
}
