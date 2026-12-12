package fr.philou.calepinssiap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Counts distinct questions and prepares targeted practice without changing saved data. */
final class RevisionProgress<T> {
    private static final int ERROR = 0, DUE = 1, UNSEEN = 2, LATER = 3;

    static final class Chapter<T> {
        final String name;
        int total, seen, mastered, errors, due;
        private final List<Candidate<T>> candidates = new ArrayList<>();

        Chapter(String name) { this.name = name; }

        void add(T question, int status, long scheduledAt, long now) {
            total++;
            boolean unseen = status == LearningSchedule.NEW;
            if (!unseen) seen++;
            if (status == LearningSchedule.MASTERED) mastered++;
            int priority = LATER;
            if (status == LearningSchedule.RETRY) {
                errors++;
                priority = ERROR;
            } else if (unseen) {
                priority = UNSEEN;
            } else if (scheduledAt > 0 && scheduledAt <= now) {
                due++;
                priority = DUE;
            }
            if (priority != LATER) candidates.add(new Candidate<>(question, priority, scheduledAt));
        }

        int unseen() { return total - seen; }
        int reviewable() { return candidates.size(); }

        List<T> practice(int max) {
            List<Candidate<T>> ordered = new ArrayList<>(candidates);
            ordered.sort(Comparator.comparingInt((Candidate<T> c) -> c.priority)
                .thenComparingLong(c -> c.priority == UNSEEN ? 0 : c.scheduledAt));
            List<T> questions = new ArrayList<>();
            for (int i = 0; i < Math.min(max, ordered.size()); i++) questions.add(ordered.get(i).question);
            return questions;
        }
    }

    private static final class Candidate<T> {
        final T question;
        final int priority;
        final long scheduledAt;
        Candidate(T question, int priority, long scheduledAt) {
            this.question = question;
            this.priority = priority;
            this.scheduledAt = scheduledAt;
        }
    }

    static <T> Chapter<T> recommended(Iterable<Chapter<T>> chapters) {
        Chapter<T> best = null;
        for (Chapter<T> chapter : chapters) {
            if (chapter.reviewable() == 0) continue;
            if (best == null || compare(chapter, best) < 0) best = chapter;
        }
        return best;
    }

    private static int compare(Chapter<?> a, Chapter<?> b) {
        int compared = Integer.compare(b.errors, a.errors);
        if (compared == 0) compared = Integer.compare(b.due, a.due);
        if (compared == 0) compared = Integer.compare(b.unseen(), a.unseen());
        return compared != 0 ? compared : a.name.compareTo(b.name);
    }
}
