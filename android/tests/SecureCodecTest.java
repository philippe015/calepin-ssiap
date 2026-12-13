package fr.philou.calepinssiap;
import java.util.Arrays;
import javax.crypto.spec.SecretKeySpec;
public final class SecureCodecTest {
    interface Check {void run()throws Exception;}
    static void rejected(Check c)throws Exception{try{c.run();}catch(Exception expected){return;}throw new AssertionError("Invalid data accepted");}
    public static void main(String[] args)throws Exception{
        byte[] clear="notes de test".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        SecretKeySpec key=new SecretKeySpec(new byte[32],"AES");
        byte[] a=SecureCodec.sealLocal(clear,key),b=SecureCodec.sealLocal(clear,key);
        if(Arrays.equals(a,b)||!Arrays.equals(clear,SecureCodec.openLocal(a,key)))throw new AssertionError("Local");
        a[a.length-1]^=1;rejected(()->SecureCodec.openLocal(a,key));
        char[] pass="phrase de test assez longue".toCharArray();
        byte[] c=SecureCodec.sealBackup(clear,pass);
        if(!Arrays.equals(clear,SecureCodec.openBackup(c,pass)))throw new AssertionError("Backup");
        rejected(()->SecureCodec.openBackup(c,"incorrect".toCharArray()));
        c[c.length-1]^=1;rejected(()->SecureCodec.openBackup(c,pass));
        rejected(()->SecureCodec.openBackup(new byte[4],pass));
        char[] pin="0372".toCharArray();
        byte[] shortBackup=SecureCodec.sealPinBackup(clear,pin);
        if(!Arrays.equals(clear,SecureCodec.openBackup(shortBackup,pin)))throw new AssertionError("PIN backup");
        rejected(()->SecureCodec.openBackup(shortBackup,"0373".toCharArray()));
        rejected(()->SecureCodec.sealPinBackup(clear,"037".toCharArray()));
        rejected(()->SecureCodec.sealBackup(clear,pin));
        System.out.println("PASS: AES-GCM, IV distinct, sauvegarde, mot de passe incorrect et altération rejetés");
    }
}
