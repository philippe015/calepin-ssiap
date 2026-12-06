package fr.philou.calepinssiap;
public final class SsiapRegulationsTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiapRegulations.ENTRIES.length==9);
        java.util.Set<String> seen=new java.util.HashSet<>();
        for(SsiapRegulations.Entry e:SsiapRegulations.ENTRIES){
            check(seen.add(e.code));check(e.url.startsWith("https://www.legifrance.gouv.fr/"));
            check(SsiapRegulations.matches(e,e.code,0));check(!e.correct.equals(e.wrong1)&&!e.correct.equals(e.wrong2)&&!e.wrong1.equals(e.wrong2));
        }
        check(SsiapRegulations.matches(SsiapRegulations.ENTRIES[4],"df1",4));
        check(!SsiapRegulations.matches(SsiapRegulations.ENTRIES[4],"DF 1",1));
        check(SsiapRegulations.matches(SsiapRegulations.ENTRIES[8],"MS 15",5));
        check(SsiapRegulations.normalize("DÉSENFUMAGE").equals("desenfumage"));
        System.out.println("PASS: réglementation, recherche, thèmes et QCU");
    }
}
