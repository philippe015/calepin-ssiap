package fr.philou.calepinssiap;

import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public final class SstQuestionImageTest {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}

    public static void main(String[] args) throws Exception {
        Path assets=Paths.get("android/app/src/main/assets");
        check(SstQuestionImage.VISUAL_COUNT==12,"VISUAL_COUNT");
        check(SstTraining.QUESTIONS.length==SstQuestionImage.VISUAL_FIRST_INDEX+SstQuestionImage.VISUAL_COUNT,"QUESTIONS length");

        int illustrated=0, visualCount=0;
        Set<String> referenced=new LinkedHashSet<>();
        Set<String> visualAssets=new LinkedHashSet<>();
        for(int i=0;i<SstTraining.QUESTIONS.length;i++){
            SstQuestionImage img=SstQuestionImage.forQuestion(i,SstTraining.QUESTIONS[i]);
            check(img!=null&&!img.asset.isEmpty()&&!img.caption.trim().isEmpty(),"Image manquante pour Q"+i);
            illustrated++;
            referenced.add(img.asset);
            if(img.visualQuestion){
                visualCount++;
                check(visualAssets.add(img.asset),"Image visuelle dupliquée : "+img.asset);
                check(img.asset.startsWith("sst/qcm_"),"Question visuelle doit utiliser un asset dédié : "+img.asset);
            }
        }
        check(illustrated==SstTraining.QUESTIONS.length,"Toutes les questions doivent être illustrées");
        check(visualCount==12,"12 questions visuelles dédiées attendues");

        Set<String> hashes=new HashSet<>();
        long totalBytes=0;
        for(String rel:referenced){
            Path p=assets.resolve(rel);
            check(Files.isRegularFile(p),"Fichier asset introuvable : "+rel);
            byte[] bytes=Files.readAllBytes(p);
            check(bytes.length>=1000,"Image trop petite : "+rel);
            check(new String(bytes,0,4,"US-ASCII").equals("RIFF")&&new String(bytes,8,4,"US-ASCII").equals("WEBP"),"Format WebP invalide : "+rel);
            String hash=Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(bytes));
            check(hashes.add(hash),"Contenu d’image dupliqué : "+rel);
            totalBytes+=bytes.length;
        }
        check(SstQuestionImage.forQuestion(261,SstTraining.QUESTIONS[261]).asset.equals("sst/qcm_pls_left.webp"),"Visuel PLS gauche");
        check(SstQuestionImage.forQuestion(17,SstTraining.QUESTIONS[17]).asset.equals("sst/4.webp"),"Protection électrique hors question visuelle");
        check(SstQuestionImage.forQuestion(270,SstTraining.QUESTIONS[270]).asset.equals("sst/qcm_protect_elec.webp"),"Erreur électrique visuelle conservée");
        check(SstQuestionImage.forQuestion(8,SstTraining.QUESTIONS[8]).asset.equals("sst/8.webp"),"Obstruction partielle sans claques illustrées");
        check(SstQuestionImage.forQuestion(57,SstTraining.QUESTIONS[57]).asset.equals("sst/8.webp"),"Nourrisson sans geste adulte illustré");
        check(SstQuestionImage.forQuestion(239,SstTraining.QUESTIONS[239]).asset.equals("sst/5.webp"),"Épidémie sans bascule de tête illustrée");
        check(referenced.size()>=24,"Au moins 24 assets distincts attendus, trouvé "+referenced.size());
        System.out.println("PASS : "+illustrated+" / "+SstTraining.QUESTIONS.length+" QCM SST illustrés ("+visualCount+" visuels dédiés), "+referenced.size()+" fichiers WebP distincts, "+totalBytes+" octets.");
    }
}
