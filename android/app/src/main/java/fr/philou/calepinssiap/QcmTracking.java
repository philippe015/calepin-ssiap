package fr.philou.calepinssiap;

final class QcmTracking {
    private QcmTracking(){}
    static String key(boolean personal,int level){
        return "learning-v1-"+(personal?"personal":"bundled")+"-"+level;
    }

    // Hashes include the id, level, chapter, text, options and sorted answer indices.
    // Accept only the three known changes to the bundled bank, never a changed import.
    private static final String[][] RC30={
        {"jC2Cfs4MXIE+dO6499SDTnWnkaF5NUqesx/aVBjtT5E=","zOFBaCQpXTKrDpzjdjXEkktMQOfxsN3WY2w03MJ//qk="},
        {"EQDL0uSABVgDTT1GuM6I3acVqZ8l7YcsbuK21mIDWqg=","kMk6jDkCu3JWImEB8o2BkAuczKt7DUW5aFAnEmIn4hQ="},
        {"yggGObflRBJivH5cfkHPdCj6WFKkvPQDr6sSQvZtmZI=","jPmSuIl5/Vepd/yrNd4TbJvhC3xw2uO6ZCrkz7ExVbY="},
    };
    static boolean compatible(boolean personal,String saved,String current){
        if(current.equals(saved))return true;
        if(!personal)for(String[] pair:RC30)if(pair[0].equals(saved)&&pair[1].equals(current))return true;
        return false;
    }
    static int choice(int index,int size,boolean oldDuplicate){
        return oldDuplicate&&index==size?size-1:index;
    }
    static boolean review(Boolean lastCorrect,boolean legacy,boolean unambiguous){
        return lastCorrect!=null?!lastCorrect:legacy&&unambiguous;
    }
}
