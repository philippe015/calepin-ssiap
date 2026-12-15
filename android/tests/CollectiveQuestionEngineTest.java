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
        String[][] examples={
            {"dimanche de nuit","Cumul nuit et dimanche"},
            {"combien de paniers pour 12h","Panier et vacation de 12 heures"},
            {"planning 7.07","Modification du planning et délai de prévenance"},
            {"J’ai encore des CP N-1","Solde N-1 et congés non pris"},
            {"enfant malade","Enfant malade ou hospitalisé"},
            {"prime etalement","Prime d’étalement des vacances"},
            {"Travailler le 1er mai","Travail le 1er mai"},
            {"un jour férié","Jour férié travaillé"},
            {"est-ce que mon chef peut modifier mes CP ?","Dates de congés et modification"},
            {"mon planing","Modification du planning et délai de prévenance"},
            {"coef140","Salaire minimum et coefficient"},
            {"am150","Salaire minimum et coefficient"},
            {"art. 9.05","Jour férié travaillé"},
            {"arrêt maladie","Prévenir le poste en cas d’arrêt maladie"},
            {"opérateur de télé surveillance","Coefficients en télésurveillance"}
        };
        for(String[] pair:examples){
            if(!CollectiveQuestionEngine.search(pair[0],0).get(0).title.equals(pair[1]))throw new AssertionError(pair[0]);
            check(has(pair[0],pair[1]));
        }
        check(!has("arrêt maladie","Arrêt maladie pendant l’essai"));
        check(CollectiveQuestionEngine.search("",0).size()==70);
        check(CollectiveQuestionEngine.search("art 7.07",0).size()==3);
        check(CollectiveQuestionEngine.search("panier",2).isEmpty());
        check(CollectiveQuestionEngine.search("zzzz",0).isEmpty());
        check(CollectiveQuestionEngine.search("dimanche nuit",0).size()>=3);
        check(CollectiveQuestionEngine.search("fractionnement",5).get(0).title.equals("Congés payés et fractionnement"));
        System.out.println("PASS: moteur convention, questions françaises, multi-thèmes, sources et abstention");
    }
}
