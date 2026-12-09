package fr.philou.calepinssiap;
import java.text.Normalizer;
import java.util.*;
/** Lazy, immutable index of bundled learning resources; never indexes private notes. */
final class ProfessionalSearch {
    static final class Hit {
        final String kind,title,detail,primary,body;final int index;
        Hit(String kind,int index,String title,String detail,String body){
            this.kind=kind;this.index=index;this.title=title;this.detail=detail;
            this.primary=normalize(title);this.body=normalize(title+" "+detail+" "+body);
        }
    }
    private static class Index {
        static final List<Hit> ITEMS=build();
        private static List<Hit> build(){
            ArrayList<Hit> a=new ArrayList<>();
            for(int i=0;i<SsiapLibrary.SHEETS.length;i++){SsiapLibrary.Sheet s=SsiapLibrary.SHEETS[i];a.add(new Hit("Fiche",i,s.title,s.level+" · "+s.theme+" · "+s.reference,s.summary+" "+s.tip+" "+s.question+" "+s.answer));}
            for(int i=0;i<SsiapRegulations.ENTRIES.length;i++){SsiapRegulations.Entry e=SsiapRegulations.ENTRIES[i];a.add(new Hit("Article",i,e.code+" — "+e.title,e.theme,e.summary));}
            for(int i=0;i<CollectiveAgreement.ENTRIES.length;i++){CollectiveAgreement.Entry e=CollectiveAgreement.ENTRIES[i];a.add(new Hit("Convention",i,e.title,e.code+" · "+e.theme+" · IDCC 1351",e.summary));}
            for(int i=0;i<SsiapOneProgram.LESSONS.length;i++){SsiapOneProgram.Lesson l=SsiapOneProgram.LESSONS[i];a.add(new Hit("Cours SSIAP 1",i,l.title,"SSIAP 1 · "+l.id()+" · "+SsiapOneProgram.PARTS[l.part-1],l.objective+" "+l.course+" "+l.practice+" "+SsiapOneChapters.forId(l.id()).searchable()));}
            for(int i=0;i<SsiapTwoProgram.LESSONS.length;i++){SsiapOneProgram.Lesson l=SsiapTwoProgram.LESSONS[i];a.add(new Hit("Cours SSIAP 2",i,l.title,"SSIAP 2 · "+l.id()+" · "+SsiapTwoProgram.PARTS[l.part-1],l.objective+" "+l.course+" "+l.practice));}
            return Collections.unmodifiableList(a);
        }
    }
    static String normalize(String s){return Normalizer.normalize(s==null?"":s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+"," ").trim().replaceAll(" +"," ");}
    static int rank(String title,String body,String query){
        if(query.isEmpty())return -1;
        if(title.equals(query))return 1000;
        if(title.startsWith(query+" "))return 800;
        if(title.contains(query))return 600;
        int n=0;
        for(String word:query.split(" ")){if(!body.contains(word))return -1;if(title.contains(word))n+=10;}
        return n+(body.contains(query)?100:0);
    }
    static List<Hit> search(String raw,String kind,int limit){
        String q=normalize(raw);if(q.length()<2||limit<1)return Collections.emptyList();
        ArrayList<Hit> a=new ArrayList<>();Map<Hit,Integer> ranks=new HashMap<>();
        for(Hit h:Index.ITEMS){if(!"Tous".equals(kind)&&!h.kind.equals(kind))continue;int rank=rank(h.primary,h.body,q);if(rank>=0){a.add(h);ranks.put(h,rank);}}
        a.sort(Comparator.<Hit>comparingInt(h->ranks.get(h)).reversed().thenComparing(h->h.title).thenComparingInt(h->h.index));
        return new ArrayList<>(a.subList(0,Math.min(limit,a.size())));
    }
}
