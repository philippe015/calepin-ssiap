package fr.philou.calepinssiap;
public final class CollectiveQuestionEngineTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static boolean has(String q,String title){
        for(CollectiveAgreement.Entry e:CollectiveQuestionEngine.answer(q).entries)if(e.title.equals(title))return true;return false;
    }
    public static void main(String[] args){
        check(has("Quel est le coefficient d’un SSIAP 2 ?","Coefficients minimaux SSIAP 1, 2 et 3"));
        check(has("Comment calculer ma prime d'ancienneté après 7 ans ?","Prime d’ancienneté"));
        check(has("Quels sont mes droits si je travaille le dimanche et la nuit ?","Travail du dimanche"));
        check(has("Quels sont mes droits si je travaille le dimanche et la nuit ?","Travail de nuit"));
        check(has("Quel est le contingent d'heures sup ?","Heures supplémentaires et repos"));
        check(has("Ai-je droit à une prime de panier ?","Primes et indemnités"));
        check(has("Combien de congés supplémentaires pour ancienneté ?","Congés supplémentaires"));
        check(has("Article 14","Prévoyance"));
        check(has("Article 9.03","Prime d’ancienneté"));
        check(CollectiveQuestionEngine.answer("Quel est le numéro IDCC ?").identity);
        check(CollectiveQuestionEngine.answer("Quelle est la météo ?").entries.isEmpty());
        check(CollectiveQuestionEngine.answer("Bonjour").entries.isEmpty());
        check(CollectiveQuestionEngine.answer("").entries.isEmpty());
        check(CollectiveQuestionEngine.answer("Combien d'euros de salaire ?").needsDetails);
        String answer=CollectiveQuestionEngine.document(CollectiveQuestionEngine.answer("prime ancienneté"));
        check(answer.contains("Article 9.03")&&answer.contains("https://code.travail.gouv.fr/"));
        check(CollectiveQuestionEngine.document(CollectiveQuestionEngine.answer("météo")).contains("Aucune réponse suffisamment documentée"));
        check(has("Mon employeur peut-il modifier mon planning ?","Modification du planning et délai de prévenance"));
        check(has("Mon employeur peut-il modifier mon planning ?","Ajustement ponctuel du service"));
        check(has("Que se passe-t-il si le prestataire change ?","Changement de prestataire et reprise du personnel"));
        check(has("Pause pour une vacation de 12 h ?","Pause de vingt minutes"));
        check(has("Pause pour une vacation de 12 h ?","Vacation de douze heures"));
        check(has("Combien de congés pendant un arrêt maladie ?","Congés acquis pendant maladie non professionnelle"));
        check(has("Quel salaire SSIAP2 ?","Coefficients minimaux SSIAP 1, 2 et 3"));
        check(has("Quel salaire SSIAP2 ?","Salaire minimum et coefficient"));
        check(CollectiveQuestionEngine.document(CollectiveQuestionEngine.answer("pause")).contains("[Code du travail]"));
        System.out.println("PASS: moteur convention, questions françaises, multi-thèmes, sources et abstention");
    }
}
