package fr.philou.calepinssiap;
import java.util.*;
public final class QcmTrackingTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        Map<String,Boolean> answers=new HashMap<>();
        String integrated=QcmTracking.key(false,1)+"/id",personal=QcmTracking.key(true,1)+"/id";
        answers.put(integrated,false);
        check(!QcmTracking.review(answers.get(personal),true,false));
        answers.put(personal,true);
        check(QcmTracking.review(answers.get(integrated),false,false));
        check(!QcmTracking.review(answers.get(personal),true,false));
        check(!QcmTracking.key(false,1).equals(QcmTracking.key(false,2)));
        check(QcmTracking.review(null,true,true));
        check(!QcmTracking.compatible(false,"old","new"));
        check(QcmTracking.compatible(true,"same","same"));
        check(QcmTracking.compatible(false,"jC2Cfs4MXIE+dO6499SDTnWnkaF5NUqesx/aVBjtT5E=","zOFBaCQpXTKrDpzjdjXEkktMQOfxsN3WY2w03MJ//qk="));
        check(!QcmTracking.compatible(true,"jC2Cfs4MXIE+dO6499SDTnWnkaF5NUqesx/aVBjtT5E=","zOFBaCQpXTKrDpzjdjXEkktMQOfxsN3WY2w03MJ//qk="));
        check(QcmTracking.compatible(false,"EQDL0uSABVgDTT1GuM6I3acVqZ8l7YcsbuK21mIDWqg=","kMk6jDkCu3JWImEB8o2BkAuczKt7DUW5aFAnEmIn4hQ="));
        check(!QcmTracking.compatible(true,"EQDL0uSABVgDTT1GuM6I3acVqZ8l7YcsbuK21mIDWqg=","kMk6jDkCu3JWImEB8o2BkAuczKt7DUW5aFAnEmIn4hQ="));
        check(QcmTracking.compatible(false,"yggGObflRBJivH5cfkHPdCj6WFKkvPQDr6sSQvZtmZI=","jPmSuIl5/Vepd/yrNd4TbJvhC3xw2uO6ZCrkz7ExVbY="));
        check(!QcmTracking.compatible(true,"yggGObflRBJivH5cfkHPdCj6WFKkvPQDr6sSQvZtmZI=","jPmSuIl5/Vepd/yrNd4TbJvhC3xw2uO6ZCrkz7ExVbY="));
        for(int size:new int[]{4,5}){
            check(QcmTracking.choice(size,size,true)==size-1);
            check(QcmTracking.choice(size,size,false)==size);
            for(int i=0;i<size;i++)check(QcmTracking.choice(i,size,true)==i);
        }
        System.out.println("PASS : erreurs par banque et niveau, signatures et anciens choix RC30");
    }
}
