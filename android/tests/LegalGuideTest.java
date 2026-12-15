package fr.philou.calepinssiap;

import java.util.*;
import java.net.URI;

public class LegalGuideTest {
    static void check(boolean ok, String label) {
        if(!ok) throw new AssertionError(label);
    }
    static void first(String query,String key){
        List<LegalGuide.Card> cards=LegalGuide.search(query,0,Collections.emptySet(),false,false);
        check(!cards.isEmpty() && cards.get(0).key.equals(key),query);
    }
    public static void main(String[] args){
        Set<String> ids=new HashSet<>(), fav=Collections.singleton("alcool");
        for(LegalGuide.Card c:LegalGuide.CARDS){
            first(c.title,c.key);
            first(c.title.toUpperCase(Locale.FRANCE),c.key);
            check(ids.add(c.key) && !c.example.isEmpty() && c.sections.length>=2 && c.urls.length>0,c.title);
            check(Arrays.asList(LegalGuide.THEMES).contains(c.topic),c.topic);
            for(String url:c.urls){
                URI uri=URI.create(url);
                check("https".equals(uri.getScheme()) && c.asText().contains(url) &&
                    Arrays.asList("www.legifrance.gouv.fr","www.service-public.gouv.fr","www.cnil.fr",
                        "cnaps.interieur.gouv.fr","eur-lex.europa.eu").contains(uri.getHost()),url);
            }
            if(!c.model.isEmpty()) check(c.model.contains("[Nom et coordonnées]"),c.title);
        }
        check(ids.size()==30 && LegalGuide.search("",0,fav,false,true).size()==8,"catalogue");
        check(LegalGuide.search("",3,fav,true,true).size()==1,"favoris");
        check(LegalGuide.search("",1,fav,true,false).isEmpty(),"thèmes");
        check(LegalGuide.search("zzz",0,fav,false,false).isEmpty(),"sans résultat");
        first("droit de retrait L4131-1","retrait");
        first("Que faire si mon salaire n’est pas payé ?","salaire");
        first("carte R612-17","carte");
        first("CPP 73","apprehension"); first("art. 73","apprehension");
        first("122-5","defense"); first("L. 1152-1","moral"); first("R.612-17","carte");
        first("L 613 - 2","bagage"); first("fouille sac","bagage"); first("CNAPS","carte");
        first("alcootest","alcool"); first("controle alcoolémie","alcool");
        first("salaire impayé","salaire");first("prud'hommes","prudhommes");first("223-6","secours");
        System.out.println("PASS juridique · 30 fiches, recherche, sources, favoris et 8 modèles");
    }
}
