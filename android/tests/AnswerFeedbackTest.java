package fr.philou.calepinssiap;

public final class AnswerFeedbackTest {
    public static void main(String[] args) {
        for (int mask = 0; mask < 16; mask++) {
            boolean enabled = (mask & 1) != 0, exam = (mask & 2) != 0;
            boolean skipped = (mask & 4) != 0, correct = (mask & 8) != 0;
            AnswerFeedback.Cue want = mask == 1 ? AnswerFeedback.Cue.INCORRECT
                : mask == 9 ? AnswerFeedback.Cue.CORRECT : AnswerFeedback.Cue.SILENT;
            if (AnswerFeedback.cue(enabled, exam, skipped, correct) != want)
                throw new AssertionError("Unexpected sound policy for state " + mask);
        }
        System.out.println("PASS: all 16 combinations of preference, exam mode, skip and correctness");
    }
}
