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
        System.out.println("PASS: index global, accents, articles, filtres, limites");
    }
}
