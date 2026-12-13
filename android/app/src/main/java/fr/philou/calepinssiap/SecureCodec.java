package fr.philou.calepinssiap;

import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

final class SecureCodec {
    static final byte[] LOCAL_MAGIC={'C','S','L',1},BACKUP_MAGIC={'C','S','P',1};
    private static final int IV=12,SALT=16,TAG=128,ITERATIONS=600000;
    private static final int MAX=StorageBudget.NOTE_LIMIT+65536;
    private static final int BACKUP_MAX=MAX+BackupPolicy.EXTRA_LIMIT;
    private static final SecureRandom RANDOM=new SecureRandom();
    private SecureCodec(){}
    static boolean startsWith(byte[] data,byte[] prefix){
        if(data==null||data.length<prefix.length)return false;
        for(int i=0;i<prefix.length;i++)if(data[i]!=prefix[i])return false;
        return true;
    }
    private static byte[] random(int n){byte[] b=new byte[n];RANDOM.nextBytes(b);return b;}
    private static byte[] join(byte[]... items){
        int n=0;for(byte[] b:items)n+=b.length;byte[] out=new byte[n];int p=0;
        for(byte[] b:items){System.arraycopy(b,0,out,p,b.length);p+=b.length;}return out;
    }
    static byte[] sealLocal(byte[] plain,SecretKey key)throws Exception{
        if(plain.length>MAX-32)throw new IllegalArgumentException();
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key);
        byte[] iv=c.getIV();if(iv.length!=IV)throw new IllegalStateException("IV");
        c.updateAAD(LOCAL_MAGIC);return join(LOCAL_MAGIC,iv,c.doFinal(plain));
    }
    static byte[] openLocal(byte[] data,SecretKey key)throws Exception{
        if(!startsWith(data,LOCAL_MAGIC)||data.length<4+IV+16||data.length>MAX)throw new IllegalArgumentException("Format");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(TAG,Arrays.copyOfRange(data,4,4+IV)));
        c.updateAAD(LOCAL_MAGIC);return c.doFinal(data,4+IV,data.length-4-IV);
    }
    private static SecretKey derive(char[] pass,byte[] salt)throws Exception{
        PBEKeySpec spec=new PBEKeySpec(pass,salt,ITERATIONS,256);
        byte[] key=null;
        try{key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();return new SecretKeySpec(key,"AES");}
        finally{spec.clearPassword();if(key!=null)Arrays.fill(key,(byte)0);}
    }
    static byte[] sealBackup(byte[] plain,char[] pass)throws Exception{
        if(pass.length<12)throw new IllegalArgumentException("Mot de passe trop court");
        return seal(plain,pass);
    }
    static byte[] sealPinBackup(byte[] plain,char[] pin)throws Exception{
        if(!BackupPassword.isPin(java.nio.CharBuffer.wrap(pin)))throw new IllegalArgumentException("PIN de quatre chiffres requis");
        return seal(plain,pin);
    }
    private static byte[] seal(byte[] plain,char[] pass)throws Exception{
        if(plain.length>BACKUP_MAX-64)throw new IllegalArgumentException("Size");
        byte[] salt=random(SALT),iv=random(IV),header=join(BACKUP_MAGIC,salt,iv);
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,derive(pass,salt),new GCMParameterSpec(TAG,iv));
        c.updateAAD(header);return join(header,c.doFinal(plain));
    }
    static byte[] openBackup(byte[] data,char[] pass)throws Exception{
        int head=4+SALT+IV;
        if(!startsWith(data,BACKUP_MAGIC)||data.length<head+16||data.length>BACKUP_MAX)throw new IllegalArgumentException("Format");
        byte[] salt=Arrays.copyOfRange(data,4,4+SALT),iv=Arrays.copyOfRange(data,4+SALT,head);
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,derive(pass,salt),new GCMParameterSpec(TAG,iv));
        c.updateAAD(Arrays.copyOf(data,head));return c.doFinal(data,head,data.length-head);
    }
}
