package fr.philou.calepinssiap;

import java.util.Arrays;
import java.util.Collections;

public final class RevisionProgressTest {
    private static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        long now = 1000;
        RevisionProgress.Chapter<String> chapter = new RevisionProgress.Chapter<>("Prévention");
        chapter.add("neuve", LearningSchedule.NEW, 0, now);
        chapter.add("prévue demain", LearningSchedule.MASTERED, 1100, now);
        chapter.add("due", LearningSchedule.CONSOLIDATE, now, now);
        chapter.add("à retravailler", LearningSchedule.RETRY, 1100, now);
        chapter.add("due depuis hier", LearningSchedule.MASTERED, 900, now);
        chapter.add("sans date", LearningSchedule.CONSOLIDATE, 0, now);
        check(chapter.total == 6 && chapter.seen == 5 && chapter.unseen() == 1, "Couverture");
        check(chapter.mastered == 2 && chapter.errors == 1 && chapter.due == 2, "États distincts");
        check(chapter.practice(10).equals(Arrays.asList("à retravailler", "due depuis hier", "due", "neuve")), "Ordre de révision");
        check(chapter.practice(1).equals(Collections.singletonList("à retravailler")), "Limite de série");
        check(chapter.practice(0).isEmpty(), "Limite nulle");
        RevisionProgress.Chapter<String> later = new RevisionProgress.Chapter<>("Later");
        later.add("future", LearningSchedule.MASTERED, 1100, now);
        check(RevisionProgress.recommended(Collections.singletonList(later)) == null, "Aucune révision due");
        RevisionProgress.Chapter<String> newOnly = new RevisionProgress.Chapter<>("A");
        newOnly.add("neuve", LearningSchedule.NEW, 0, now);
        check(RevisionProgress.recommended(Arrays.asList(newOnly, chapter, later)) == chapter, "Erreurs prioritaires");
        RevisionProgress.Chapter<String> tiebreak = new RevisionProgress.Chapter<>("B");
        tiebreak.add("neuve", LearningSchedule.NEW, 0, now);
        check(RevisionProgress.recommended(Arrays.asList(tiebreak, newOnly)) == newOnly, "Départage stable");
        System.out.println("PASS: distinct coverage, chapter recommendation and targeted practice");
    }
}
