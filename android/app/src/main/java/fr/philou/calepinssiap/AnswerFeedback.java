package fr.philou.calepinssiap;

/** Keeps quiz cues from disclosing results in an exam or treating a skip as a wrong answer. */
final class AnswerFeedback {
    enum Cue { SILENT, CORRECT, INCORRECT }
    private AnswerFeedback() {}

    static Cue cue(boolean enabled, boolean exam, boolean skipped, boolean correct) {
        if (!enabled || exam || skipped) return Cue.SILENT;
        return correct ? Cue.CORRECT : Cue.INCORRECT;
    }
}
