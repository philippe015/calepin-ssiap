package fr.philou.calepinssiap;

import java.nio.file.*;
import java.util.*;

public final class CourseImageTest {
    public static void main(String[] args) throws Exception {
        Path assets=Paths.get("android/app/src/main/assets");
        Set<String> names=new HashSet<>(), captions=new HashSet<>(), content=new HashSet<>();
        long size=0;
        for(int level=1;level<=2;level++){
            SsiapOneProgram.Lesson[] lessons=level==1?SsiapOneProgram.LESSONS:SsiapTwoProgram.LESSONS;
            for(SsiapOneProgram.Lesson lesson:lessons){
                CourseImage image=CourseImage.forLesson(level,lesson);
                if(image==null||!names.add(image.asset)||!captions.add(image.caption)||image.caption.trim().isEmpty())
                    throw new AssertionError("Illustration ou légende manquante ou répétée : "+level+" / "+lesson.id());
                byte[] bytes=Files.readAllBytes(assets.resolve(image.asset));
                String hash=Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
                if(bytes.length<30||!content.add(hash)||!new String(bytes,0,4,"US-ASCII").equals("RIFF")
                        ||!new String(bytes,8,4,"US-ASCII").equals("WEBP"))
                    throw new AssertionError("Image non valide ou dupliquée : "+image.asset);
                size+=bytes.length;
            }
        }
        if(names.size()!=40)throw new AssertionError(names.size());
        System.out.println("PASS : "+names.size()+" cours illustrés, fichiers et légendes distincts, "+size+" octets.");
    }
}
