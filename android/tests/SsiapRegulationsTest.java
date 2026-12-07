package fr.philou.calepinssiap;
public final class SsiapRegulationsTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(SsiapRegulations.ENTRIES.length==100);
        java.util.Set<String> seen=new java.util.HashSet<>();
        for(SsiapRegulations.Entry e:SsiapRegulations.ENTRIES){
            check(seen.add(e.code));check(e.url.startsWith("https://www.legifrance.gouv.fr/"));
            check(SsiapRegulations.matches(e,e.code,0));check(!e.correct.equals(e.wrong1)&&!e.correct.equals(e.wrong2)&&!e.wrong1.equals(e.wrong2));
        }
        check(SsiapRegulations.matches(SsiapRegulations.ENTRIES[4],"df1",4));
        check(!SsiapRegulations.matches(SsiapRegulations.ENTRIES[4],"DF 1",1));
        check(SsiapRegulations.matches(SsiapRegulations.ENTRIES[8],"MS 15",5));
        check(SsiapRegulations.normalize("DÉSENFUMAGE").equals("desenfumage"));
        check(SsiapRegulations.findArticles("Explique MS 53").get(0).code.equals("MS 53"));
        check(SsiapRegulations.findArticles("DF 10").size()==1&&SsiapRegulations.findArticles("DF 10").get(0).code.equals("DF 10"));
        check(SsiapRegulations.promptSources(SsiapRegulations.findArticles("MS 53")).contains("MS 53"));
        check(SsiapRegulations.THEMES.length==8);
        System.out.println("PASS: réglementation, recherche, thèmes et QCU");
    }
}
