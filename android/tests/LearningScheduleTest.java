package fr.philou.calepinssiap;
public final class LearningScheduleTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        long now=1800000000000L,day=86400000L;
        check(LearningSchedule.status(0,0,false)==LearningSchedule.NEW);
        check(LearningSchedule.status(1,0,false)==LearningSchedule.RETRY);
        check(LearningSchedule.nextStreak(4,false)==0);
        check(LearningSchedule.nextDue(now,0,false)==now+600000L);
        int[] intervals={1,3,7,14,30,30};int streak=0;
        for(int i=0;i<intervals.length;i++){streak=LearningSchedule.nextStreak(streak,true);check(LearningSchedule.nextDue(now,streak,true)==now+intervals[i]*day);}
        check(LearningSchedule.status(2,2,true)==LearningSchedule.CONSOLIDATE);
        check(LearningSchedule.status(3,3,true)==LearningSchedule.MASTERED);
        check(LearningSchedule.nextStreak(5,true)==5);
        System.out.println("PASS: new/retry/consolidate/mastered, spaced intervals, lapse resets, capped streak");
    }
}
