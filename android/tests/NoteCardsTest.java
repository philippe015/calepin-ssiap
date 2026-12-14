package fr.philou.calepinssiap;

public final class NoteCardsTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        NoteCards cards = new NoteCards();
        cards.addNote("A", "Question : oubliée\n");
        cards.addNote("B", "Réponse : autre note\nQuestion : test\nTexte libre\nRéponse : non\n"
                + "Question :  \nRéponse : non\nQuestion : vide\nRéponse : \n- [ ] Question : non résolue");
        check(cards.size() == 0);
        NoteCards.Session empty = cards.start();
        empty.reveal();
        empty.rate(false);
        empty.retry();
        check(empty.current() == null && empty.total() == 0 && !empty.revealed());
        try {
            NoteCards.format("   ", "a");
            throw new AssertionError();
        } catch (IllegalArgumentException expected) {}
        String card = NoteCards.format("  Salle\n du cours ? ", "RDC\r\n \tAccueil ");
        check(card.equals("Question : Salle du cours ?\nRéponse : RDC Accueil\n"));
        cards.addNote("Récent", card + "- [ ] Question : Groupe ?\r\nRÉPONSE : A\r\n"
                + "- [X] QUESTION : Heure ?\nreponse : 08:15");
        cards.addNote("Ancien", "Question : ignorée\nquestion : Groupe ?\nRéponse : B\n"
                + "QUESTION\u00a0: Groupe ?\nRéponse : A\n" + card);
        check(cards.size() == 4);
        NoteCards.Session s = cards.start();
        s.rate(true);
        check(s.completed() == 0 && !s.revealed());
        check(s.current().answer.equals("RDC Accueil"));
        s.reveal();
        s.rate(true);
        check(!s.revealed() && s.current().source.equals("Récent") && s.current().answer.equals("A"));
        s.reveal();
        s.rate(false);
        s.retry();
        check(s.completed() == 2 && s.current().answer.equals("08:15"));
        s.reveal();
        s.rate(true);
        check(s.current().source.equals("Ancien") && s.current().answer.equals("B"));
        s.reveal();
        s.rate(false);
        check(s.current() == null && s.toReview() == 2 && s.completed() == 4);
        s.retry();
        check(s.total() == 2 && s.toReview() == 0 && !s.revealed() && s.current().answer.equals("A"));
        s.reveal();
        s.rate(true);
        check(s.current().answer.equals("B"));
        s.reveal();
        s.rate(true);
        s.retry();
        check(s.current() == null && s.toReview() == 0 && cards.start().total() == 4);
        System.out.println("PASS cartes personnelles, formats, doublons, bilan et reprise ciblée");
    }
}
