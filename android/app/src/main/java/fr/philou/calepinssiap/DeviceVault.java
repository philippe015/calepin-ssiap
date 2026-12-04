package fr.philou.calepinssiap;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

final class DeviceVault {
    private static final String ALIAS="calepin-storage-aes-v1";
    private DeviceVault(){}
    private static SecretKey key(boolean create)throws Exception{
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(ks.containsAlias(ALIAS)){
            java.security.Key k=ks.getKey(ALIAS,null);if(!(k instanceof SecretKey))throw new IllegalStateException("Invalid key");return (SecretKey)k;
        }
        if(!create)throw new IllegalStateException("Missing key");
        KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        gen.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build());
        return gen.generateKey();
    }
    static byte[] encrypt(byte[] plain)throws Exception{return SecureCodec.sealLocal(plain,key(true));}
    static byte[] decrypt(byte[] data)throws Exception{return SecureCodec.openLocal(data,key(false));}
}
