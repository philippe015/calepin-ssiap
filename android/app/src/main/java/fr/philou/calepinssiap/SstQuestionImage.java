package fr.philou.calepinssiap;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/** Illustrations hors ligne du questionnaire SST. Les descriptions restent neutres pour ne pas souffler la réponse. */
final class SstQuestionImage {
    static final int VISUAL_FIRST_INDEX=260, VISUAL_COUNT=12;

    final String asset, caption;
    final boolean visualQuestion;

    private SstQuestionImage(String asset,String caption,boolean visualQuestion){
        this.asset=asset;this.caption=caption;this.visualQuestion=visualQuestion;
    }

    private static final SstQuestionImage[] VISUAL_QUESTIONS={
        new SstQuestionImage("sst/qcm_pls_error.webp","Scène d’entrepôt : victime inconsciente la tête posée sur des vêtements, collègue derrière elle absorbée par son téléphone.",true),
        new SstQuestionImage("sst/qcm_pls_left.webp","Scène de bureau : femme enceinte inconsciente installée sur le côté, surveillée par une secouriste.",true),
        new SstQuestionImage("sst/qcm_pls_prep.webp","Scène de bureau vue de dessus : victime allongée sur le dos, une main contre la joue, secouriste accompagnant la tête.",true),
        new SstQuestionImage("sst/qcm_rcp_hands.webp","Scène de couloir : secouriste agenouillée effectuant des compressions sur la poitrine d’une victime allongée sur le dos.",true),
        new SstQuestionImage("sst/qcm_dae_pads.webp","Scène d’accueil : victime allongée avec électrodes de défibrillateur posées, secouriste mains levées à distance.",true),
        new SstQuestionImage("sst/qcm_choking_back.webp","Scène de réfectoire : salarié debout penché en avant mains à la gorge, secouriste intervenant dans le dos.",true),
        new SstQuestionImage("sst/qcm_choking_heimlich.webp","Scène de réfectoire : secouriste placée derrière un salarié debout qui s’étouffe, bras autour de l’abdomen.",true),
        new SstQuestionImage("sst/qcm_bleed_tourniquet.webp","Scène d’atelier : garrot posé sur le bras d’une victime blessée à l’avant-bras, secouriste écrivant sur un carnet.",true),
        new SstQuestionImage("sst/qcm_burn_cool.webp","Scène de cuisine : avant-bras brûlé maintenu sous un filet d’eau au robinet avec l’aide d’une secouriste.",true),
        new SstQuestionImage("sst/qcm_avc_signs.webp","Scène de bureau : salarié assis paraissant désorienté avec un bras affaibli, collègue au téléphone et secouriste attentive.",true),
        new SstQuestionImage("sst/qcm_protect_elec.webp","Scène de local technique : victime au sol près d’une armoire électrique ouverte, secouriste agenouillée touchant la porte métallique.",true),
        new SstQuestionImage("sst/qcm_examine_breath.webp","Scène de couloir : victime sur le dos, secouriste une main sur le front et l’autre sous le menton.",true)
    };

    private static final String[] LESSON_CAPTIONS={
        "Scène de poste de travail : repères du rôle et des limites du SST.",
        "Scène d’observation du travail réel et des situations dangereuses.",
        "Scène de signalement et de transmission d’une situation dangereuse.",
        "Scène de prévention et de choix d’une mesure d’amélioration.",
        "Scène de protection d’une zone d’accident sans se surexposer.",
        "Scène d’examen d’une victime sur le lieu de travail.",
        "Scène d’alerte et de guidage des secours.",
        "Scène d’atelier : compression face à un saignement abondant.",
        "Scène de prise en charge d’un étouffement.",
        "Scène de bureau : victime inconsciente sur le côté sous surveillance SST.",
        "Scène de réanimation et de défibrillateur en entreprise.",
        "Scène de prise en charge d’un malaise au travail.",
        "Scène de refroidissement face à une brûlure ou projection.",
        "Scène de prise en charge d’un traumatisme ou d’une douleur au mouvement.",
        "Scène de prise en charge d’une plaie sans saignement abondant.",
        "Scène de révision du parcours, de la certification et du MAC SST."
    };

    static SstQuestionImage forQuestion(int index,SstTraining.Question q){
        if(index>=VISUAL_FIRST_INDEX&&index<VISUAL_FIRST_INDEX+VISUAL_QUESTIONS.length){
            return VISUAL_QUESTIONS[index-VISUAL_FIRST_INDEX];
        }
        String p=q.prompt.toLowerCase(Locale.ROOT);
        if(q.lesson==9){
            if(p.contains("enceinte")||p.contains("obèse"))
                return new SstQuestionImage("sst/qcm_pls_left.webp","Situation particulière PLS : femme enceinte sur le côté sous surveillance.",false);
            if(p.contains("préparation")||p.contains("bras proche")||p.contains("jambe opposée")||p.contains("coude")||p.contains("bassin")||p.contains("bouche")||p.contains("se reculer"))
                return new SstQuestionImage("sst/qcm_pls_prep.webp","Geste technique PLS : victime sur le dos, main contre la joue, préparation de la mise sur le côté.",false);
            if(p.contains("épidémie"))
                return new SstQuestionImage("sst/5.webp",LESSON_CAPTIONS[5],false);
            if(p.contains("respiration")||p.contains("gasps")||p.contains("convuls")||p.contains("ventre"))
                return new SstQuestionImage("sst/qcm_examine_breath.webp","Examen et surveillance de la respiration d’une victime inconsciente.",false);
            return new SstQuestionImage("sst/9.webp",LESSON_CAPTIONS[9],false);
        }
        if(q.lesson==10){
            if(p.contains("dae")||p.contains("défibrillateur")||p.contains("électrode")||p.contains("choc"))
                return new SstQuestionImage("sst/qcm_dae_pads.webp","Utilisation d’un défibrillateur automatisé externe en entreprise.",false);
            return new SstQuestionImage("sst/qcm_rcp_hands.webp","Réanimation cardio-pulmonaire : compressions thoraciques sur plan dur.",false);
        }
        if(q.lesson==8){
            if(p.contains("abdomin")||p.contains("heimlich")||p.contains("poing"))
                return new SstQuestionImage("sst/qcm_choking_heimlich.webp","Prise en charge d’un étouffement grave : compressions abdominales.",false);
            if(p.contains("nourrisson")||p.contains("enfant")||p.contains("enceinte")||p.contains("tousse fort"))
                return new SstQuestionImage("sst/8.webp",LESSON_CAPTIONS[8],false);
            return new SstQuestionImage("sst/qcm_choking_back.webp","Prise en charge d’un étouffement grave : claques dans le dos.",false);
        }
        if(q.lesson==7){
            if(p.contains("garrot"))
                return new SstQuestionImage("sst/qcm_bleed_tourniquet.webp","Saignement abondant d’un membre : pose et suivi d’un garrot.",false);
            return new SstQuestionImage("sst/7.webp",LESSON_CAPTIONS[7],false);
        }
        if(q.lesson==12){
            if(p.contains("brûl")||p.contains("eau")||p.contains("thermique")||p.contains("refroid"))
                return new SstQuestionImage("sst/qcm_burn_cool.webp","Refroidissement d’une brûlure thermique à l’eau tempérée.",false);
            return new SstQuestionImage("sst/12.webp",LESSON_CAPTIONS[12],false);
        }
        if(q.lesson==11){
            if(p.contains("avc")||p.contains("visage")||p.contains("bras")||p.contains("parole")||p.contains("malaise"))
                return new SstQuestionImage("sst/qcm_avc_signs.webp","Observation des signes d’un malaise ou d’une suspicion d’AVC au travail.",false);
            return new SstQuestionImage("sst/11.webp",LESSON_CAPTIONS[11],false);
        }
        if(q.lesson==5){
            return new SstQuestionImage("sst/qcm_examine_breath.webp","Examen d’une victime : libération des voies aériennes et appréciation de la respiration.",false);
        }
        if(q.lesson==4&&(p.contains("électri")||p.contains("courant")||p.contains("armoire"))){
            return new SstQuestionImage("sst/4.webp","Scène de protection : accès à un local électrique interdit tant que le courant n’est pas coupé.",false);
        }
        int l=Math.max(0,Math.min(q.lesson,LESSON_CAPTIONS.length-1));
        return new SstQuestionImage("sst/"+l+".webp",LESSON_CAPTIONS[l],false);
    }

    static String[] allAssets(){
        Set<String> set=new LinkedHashSet<>();
        for(int i=0;i<SstTraining.QUESTIONS.length;i++){
            SstQuestionImage img=forQuestion(i,SstTraining.QUESTIONS[i]);
            if(img!=null)set.add(img.asset);
        }
        return set.toArray(new String[0]);
    }
}
