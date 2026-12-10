package fr.philou.calepinssiap;
public final class NotebookSearchTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(NotebookSearch.matches("  sécurité documenttest.pdf  ","DocumentTest.pdf \n Sécurité incendie"));
        check(!NotebookSearch.matches("sécurité absent","Sécurité incendie"));
        check(NotebookSearch.matches("",""));
        check(NotebookSearch.folderMatches("SSIAP 1","SSIAP 1 / Incendie"));
        check(!NotebookSearch.folderMatches("SSIAP 1","SSIAP 10 / Incendie"));
        check(NotebookSearch.folderMatches("\u0001",""));
        check(!NotebookSearch.folderMatches("\u0001","SSIAP 1"));
        check(NotebookSearch.mediaMatches(1,true,false,false,false));
        check(!NotebookSearch.mediaMatches(5,false,true,false,false));
        check(NotebookSearch.mediaMatches(5,false,false,false,false));
        check("SSIAP 2".equals(NotebookSearch.suggestedFolder("Révision SSIAP 2")));
        check("".equals(NotebookSearch.suggestedFolder("SSIAP 1 et SSIAP 2")));
        check("".equals(NotebookSearch.suggestedFolder("Capsule")));
        System.out.println("PASS: multiword search, folders, attachments and local classification suggestions");
    }
}
