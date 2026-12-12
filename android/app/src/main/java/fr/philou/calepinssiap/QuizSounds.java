package fr.philou.calepinssiap;

import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;

/** Short offline cues. Audio failure must never interfere with a quiz. */
final class QuizSounds {
    private final Context context;
    private ToneGenerator tone;

    QuizSounds(Context context) { this.context = context.getApplicationContext(); }

    boolean play(AnswerFeedback.Cue cue) {
        if (cue == AnswerFeedback.Cue.SILENT) return false;
        try {
            AudioManager audio = context.getSystemService(AudioManager.class);
            NotificationManager notifications = context.getSystemService(NotificationManager.class);
            if (audio == null || audio.getRingerMode() != AudioManager.RINGER_MODE_NORMAL
                || audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
                || (notifications != null && notifications.getCurrentInterruptionFilter()
                    != NotificationManager.INTERRUPTION_FILTER_ALL)) return false;
            if (tone == null) tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 35);
            else tone.stopTone();
            return tone.startTone(cue == AnswerFeedback.Cue.CORRECT
                ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_NACK, 220);
        } catch (RuntimeException ignored) {
            close();
            return false;
        }
    }

    void stop() {
        if (tone != null) {
            try { tone.stopTone(); } catch (RuntimeException ignored) { close(); }
        }
    }

    void close() {
        ToneGenerator current = tone;
        tone = null;
        if (current != null) {
            try { current.release(); } catch (RuntimeException ignored) { /* Quiz remains usable. */ }
        }
    }
}
