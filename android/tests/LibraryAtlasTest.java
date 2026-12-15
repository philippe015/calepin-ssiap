package fr.philou.calepinssiap;

import java.util.*;
import java.nio.file.*;
import java.security.MessageDigest;

public final class LibraryAtlasTest {
    private static void check(boolean pass,String what){if(!pass)throw new AssertionError(what);}
    public static void main(String[] args) throws Exception {
        Set<String> files=new HashSet<>(),questions=new HashSet<>(),images=new HashSet<>();
        check(LibraryAtlas.count()==SsiapLibrary.SHEETS.length,"Nombre de fiches");
        for(SsiapLibrary.Sheet sheet:SsiapLibrary.SHEETS){
            LibraryAtlas.Scene s=LibraryAtlas.forId(sheet.id);
            check(s!=null && s.question.endsWith("?") && s.explanation.length()>35,sheet.id);
            if(!files.add(s.asset))continue;
            check(questions.add(s.question),s.question);
            byte[] data=Files.readAllBytes(Paths.get("android/app/src/main/assets",s.asset));
            check(data.length>80 && new String(data,0,4,"US-ASCII").equals("RIFF") &&
                new String(data,8,4,"US-ASCII").equals("WEBP"),s.asset);
            check(images.add(Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(data))),s.asset);
        }
        check(files.size()==103,"Scènes "+files.size());
        for(int pass=0;pass<40;pass++){
            List<LibraryAtlas.Scene> quiz=LibraryAtlas.quiz();
            Set<String> codes=new HashSet<>();
            for(LibraryAtlas.Scene s:quiz){
                check(codes.add(s.code)&&!s.place.isEmpty(),s.code);
                String id="erp-type-"+s.code.toLowerCase(Locale.ROOT);
                check(LibraryAtlas.forId(id)==s || LibraryAtlas.forId("ke-"+id)==s,id);
                List<LibraryAtlas.Scene> choices=LibraryAtlas.choices(s);
                check(choices.size()==3 && new HashSet<>(choices).size()==3 && choices.contains(s),s.code);
            }
            check(codes.size()==16,"Quiz ERP");
        }
        System.out.println("PASS : 400 fiches, 103 scènes distinctes, 16 types ERP et choix sans doublon.");
    }
}
