package fr.philou.calepinssiap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Cartes dérivées du texte, sans deuxième copie persistante du carnet. */
final class NoteCards {
    private static final Pattern QUESTION = Pattern.compile(
        "(?iu)^\\h*(?:-\\h*\\[[ x]\\]\\h*)?question\\h*:(.*)$");
    private static final Pattern ANSWER = Pattern.compile("(?iu)^\\h*r[ée]ponse\\h*:(.*)$");
    private static final Pattern SPACES = Pattern.compile("[\\h\\v]+");

    static String line(String value) {
        return SPACES.matcher(value).replaceAll(" ").trim();
    }

    static String format(String question, String answer) {
        String q = line(question), a = line(answer);
        if (q.isEmpty() || a.isEmpty()) throw new IllegalArgumentException("Carte incomplète");
        return "Question : " + q + "\nRéponse : " + a + "\n";
    }

    static final class Card {
        final String source, question, answer;
        Card(String source, String question, String answer) {
            this.source = source;
            this.question = question;
            this.answer = answer;
        }
    }

    // Conserver deux réponses distinctes à une même question et la source la plus
    // récente en cas de doublon exact. Les notes arrivent par date décroissante.
    private final Map<String, Card> cards = new LinkedHashMap<>();

    void addNote(String source, String text) {
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String pending = "";
            for (String row; (row = reader.readLine()) != null;) {
                if (!pending.isEmpty()) {
                    Matcher response = ANSWER.matcher(row);
                    if (response.matches()) {
                        String answer = line(response.group(1));
                        if (!answer.isEmpty()) {
                            cards.putIfAbsent(pending + "\n" + answer, new Card(source, pending, answer));
                        }
                    }
                    pending = "";
                }
                Matcher question = QUESTION.matcher(row);
                if (question.matches()) pending = line(question.group(1));
            }
        } catch (IOException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    int size() { return cards.size(); }

    Session start() { return new Session(new ArrayList<>(cards.values())); }

    static final class Session {
        private List<Card> deck;
        private final List<Card> missed = new ArrayList<>();
        private int index;
        private boolean revealed;

        private Session(List<Card> deck) { this.deck = deck; }

        int total() { return deck.size(); }
        int completed() { return index; }
        int toReview() { return missed.size(); }
        Card current() { return index < total() ? deck.get(index) : null; }
        boolean revealed() { return revealed; }

        void reveal() { if (current() != null) revealed = true; }

        void rate(boolean known) {
            if (!revealed || current() == null) return;
            if (!known) missed.add(current());
            index++;
            revealed = false;
        }

        void retry() {
            if (current() != null || missed.isEmpty()) return;
            deck = new ArrayList<>(missed);
            missed.clear();
            index = 0;
            revealed = false;
        }
    }
}
