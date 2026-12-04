package fr.philou.calepinssiap;

/** Simple deterministic spaced review policy; not a validated mastery assessment. */
final class LearningSchedule {
    static final int NEW=0,RETRY=1,CONSOLIDATE=2,MASTERED=3;
    private static final long DAY=86400000L,MINUTE=60000L;
    private static final int[] DAYS={1,3,7,14,30};
    private LearningSchedule(){}
    static int nextStreak(int previous,boolean correct){return correct?Math.min(5,Math.max(0,previous)+1):0;}
    static long nextDue(long now,int streak,boolean correct){
        return now+(correct?DAYS[Math.max(0,Math.min(DAYS.length-1,streak-1))]*DAY:10*MINUTE);
    }
    static int status(int attempts,int streak,boolean lastCorrect){
        if(attempts<=0)return NEW;
        if(!lastCorrect)return RETRY;
        return streak>=3?MASTERED:CONSOLIDATE;
    }
}
