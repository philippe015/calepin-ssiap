package fr.philou.calepinssiap;
import java.util.*;
public final class ProfessionalSearchTest {
    static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args){
        check(ProfessionalSearch.normalize(" DÉSENFUMAGE — MS 53 ").equals("desenfumage ms 53"));
        check(ProfessionalSearch.search("","Tous",30).isEmpty());
        check(ProfessionalSearch.search("x","Tous",30).isEmpty());
        List<ProfessionalSearch.Hit> articles=ProfessionalSearch.search("MS 53","Article",30);
        check(!articles.isEmpty()&&articles.get(0).title.startsWith("MS 53 —"));
        List<ProfessionalSearch.Hit> accent=ProfessionalSearch.search("désenfumage","Tous",30),ascii=ProfessionalSearch.search("desenfumage","Tous",30);
        check(!accent.isEmpty()&&accent.size()==ascii.size());
        for(int i=0;i<accent.size();i++)check(accent.get(i).title.equals(ascii.get(i).title));
        List<ProfessionalSearch.Hit> sheets=ProfessionalSearch.search("SSI","Fiche",5);
        check(!sheets.isEmpty()&&sheets.size()<=5);
        for(ProfessionalSearch.Hit hit:sheets)check(hit.kind.equals("Fiche"));
        check(ProfessionalSearch.search("zzzznonexistent","Tous",30).isEmpty());
        check(CollectiveAgreement.ENTRIES.length==50);
        List<ProfessionalSearch.Hit> ccn=ProfessionalSearch.search("coefficients minimaux SSIAP","Convention",30);
        check(!ccn.isEmpty()&&ccn.get(0).title.startsWith("Coefficients minimaux SSIAP"));
        check(!ProfessionalSearch.search("anciennete","Convention",30).isEmpty());
        for(CollectiveAgreement.Entry e:CollectiveAgreement.ENTRIES)check(e.url.startsWith("https://www.legifrance.gouv.fr/")||e.url.startsWith("https://code.travail.gouv.fr/")||e.url.startsWith("https://www.service-public.gouv.fr/"));
        for(KnowledgeExpert.Entry e:KnowledgeExpert.ENTRIES){
            List<ProfessionalSearch.Hit> hits=ProfessionalSearch.search(e.sheet.title,"Fiche",30);
            check(hits.stream().anyMatch(h->h.title.equals(e.sheet.title)));
            SsiapOneProgram.Lesson[] lessons=e.sheet.level.equals("SSIAP 2")?SsiapTwoProgram.LESSONS:SsiapOneProgram.LESSONS;
            check(Arrays.stream(lessons).anyMatch(l->l.id().equals(e.sequence)));
        }
        check(ProfessionalSearch.search("Historique horodaté du SSI","Fiche",10).get(0).title.equals("Historique horodaté du SSI"));
        System.out.println("PASS: index global, accents, articles, filtres, limites");
    }
}
