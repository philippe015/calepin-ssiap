package fr.philou.calepinssiap;
import java.util.*;
public final class SsiapLibraryTest{
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Set<String> ids=new HashSet<>();check(SsiapLibrary.SHEETS.length==21);
        SsiapLibrary.Sheet ssi=SsiapLibrary.SHEETS[0];
        for(SsiapLibrary.Sheet s:SsiapLibrary.SHEETS){
            check(ids.add(s.id));check(Arrays.asList(SsiapLibrary.THEMES).contains(s.theme));check(!s.title.isEmpty()&&!s.summary.isEmpty()&&!s.tip.isEmpty());
            check(s.url.startsWith("https://www.legifrance.gouv.fr/")||s.url.startsWith("https://www.inrs.fr/"));check(s.asText().contains(s.url));check(s.asText().contains(SsiapLibrary.CHECKED));
        }
        check(SsiapLibrary.matches(ssi,"systeme securite","Tous les thèmes",false,Collections.emptySet()));
        check(!SsiapLibrary.matches(ssi,"systeme securite","ERP et IGH",false,Collections.emptySet()));
        check(!SsiapLibrary.matches(ssi,"","Tous les thèmes",true,Collections.emptySet()));
        check(SsiapLibrary.matches(ssi,"","Tous les thèmes",true,Collections.singleton(ssi.id)));
        check(!SsiapLibrary.matches(ssi,"motintrouvable","Tous les thèmes",false,Collections.emptySet()));
        System.out.println("PASS: 21 fiches uniques, sources, recherche accent-insensible, thème et favoris");
    }
}
