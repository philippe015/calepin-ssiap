package fr.philou.calepinssiap;
import java.util.*;
public final class SsiapLibraryTest{
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Set<String> ids=new HashSet<>();check(SsiapLibrary.SHEETS.length==400);
        SsiapLibrary.Sheet ssi=SsiapLibrary.SHEETS[0];
        for(SsiapLibrary.Sheet s:SsiapLibrary.SHEETS){
            check(ids.add(s.id));check(Arrays.asList(SsiapLibrary.THEMES).contains(s.theme));check(!s.title.isEmpty()&&!s.summary.isEmpty()&&!s.tip.isEmpty()&&!s.question.isEmpty()&&!s.answer.isEmpty());
            check(s.url.startsWith("https://www.legifrance.gouv.fr/")||s.url.startsWith("https://www.inrs.fr/"));check(s.asText().contains(s.url));check(s.asText().contains(SsiapLibrary.CHECKED));
        }
        check(SsiapLibrary.matches(ssi,"systeme securite","Tous les thèmes",false,Collections.emptySet()));
        check(!SsiapLibrary.matches(ssi,"systeme securite","ERP et IGH",false,Collections.emptySet()));
        check(!SsiapLibrary.matches(ssi,"","Tous les thèmes",true,Collections.emptySet()));
        check(SsiapLibrary.matches(ssi,"","Tous les thèmes",true,Collections.singleton(ssi.id)));
        check(!SsiapLibrary.matches(ssi,"motintrouvable","Tous les thèmes",false,Collections.emptySet()));
        check(ids.contains("ssi-a-b")&&ids.contains("retex"));check(ids.contains("df-naturel")&&ids.contains("igh-ssi-a")&&ids.contains("management-priorites"));check(SsiapLibrary.SHEETS[99].id.equals("retex")&&SsiapLibrary.SHEETS[100].id.equals("df-principe"));
        check(SsiapLibrary.matchesLevel(ssi,1)&&SsiapLibrary.matchesLevel(ssi,2));
        SsiapLibrary.Sheet compare=Arrays.stream(SsiapLibrary.SHEETS).filter(x->x.id.equals("ssi-a-b")).findFirst().orElseThrow();
        check(SsiapLibrary.matchesLevel(compare,2)&&!SsiapLibrary.matchesLevel(compare,1));
        check(KnowledgeExpert.ENTRIES.length==250);
        Set<String> titles=new HashSet<>();
        for(SsiapLibrary.Sheet sheet:SsiapLibrary.SHEETS)check(titles.add(SsiapLibrary.normalize(sheet.title)));
        check(SsiapLibrary.SHEETS[149].id.equals("management-priorites"));
        check(SsiapLibrary.SHEETS[150].id.startsWith("ke-"));
        check(SsiapLibrary.SHEETS[240].id.equals("ke-df-exutoire"));
        check(KnowledgeExpert.find("ke-df-exutoire").sequence.equals("2.6"));
        check(SsiapLibrary.SHEETS[300].id.equals("ke-ultra-journal-ssi"));
        check(Arrays.stream(SsiapLibrary.SHEETS).filter(x->x.id.startsWith("ke-ultra-")).count()==100);
        for(KnowledgeExpert.Entry e:KnowledgeExpert.ENTRIES){
            check(e.sheet.id.startsWith("ke-")&&KnowledgeExpert.find(e.sheet.id)==e);
            check(e.sequence.matches("[1-5]\\.[1-9]"));
            check(SsiapLibrary.matches(e.sheet,e.sheet.title,"Tous les thèmes",false,Collections.emptySet()));
        }
        System.out.println("PASS: 400 fiches uniques, sources, recherche accent-insensible, thème et favoris");
    }
}
