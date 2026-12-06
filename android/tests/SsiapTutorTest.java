package fr.philou.calepinssiap;
public final class SsiapTutorTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiapTutor.find("Qu'est-ce que le SDI ?").stream().anyMatch(x->x.id.equals("sdi")));
        check(SsiapTutor.find("zzzzsansresultat").isEmpty());
        check(SsiapTutor.find("SSIAP").isEmpty());
        String prompt=SsiapTutor.prompt("Explique le corrigé","Réponse exacte : A",SsiapTutor.find("SSI"),"");
        check(prompt.contains("Réponse exacte : A")&&prompt.contains("Ne modifie jamais un corrigé QCM"));
        check(SsiapTutor.clip("x".repeat(9000),350).length()<400);
        System.out.println("PASS: recherche locale, extraits bornés, consignes pédagogiques");
    }
}
