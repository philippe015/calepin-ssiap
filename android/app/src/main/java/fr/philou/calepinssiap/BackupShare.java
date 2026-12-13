package fr.philou.calepinssiap;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class BackupShare {
    static final String MIME="application/octet-stream";
    private static final String CACHE="backup-share";
    private static final long TTL=24L*60*60*1000, CAP=160L*1024*1024;
    private BackupShare(){}
    static String filename(){
        return "calepin-"+new SimpleDateFormat("yyyy-MM-dd_HHmmss",Locale.ROOT).format(new Date())+".csp";
    }
    static void clean(File cache){
        File[] files=new File(cache,CACHE).listFiles();
        if(files==null)return;
        long cutoff=System.currentTimeMillis()-TTL;
        for(File f:files)if(f.isFile()&&f.getName().endsWith(".csp")&&f.lastModified()<cutoff)f.delete();
    }
    static synchronized File stage(File cache,byte[] sealed)throws IOException{
        if(!SecureCodec.startsWith(sealed,SecureCodec.BACKUP_MAGIC))throw new IOException("CSP requis");
        clean(cache);
        File dir=new File(cache,CACHE);
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cache indisponible");
        long total=sealed.length;int count=0;
        File[] files=dir.listFiles();
        if(files==null)throw new IOException("Cache indisponible");
        for(File f:files)if(f.isFile()){total+=f.length();count++;}
        if(total>CAP||count>=12)throw new IOException("Cache de partage plein");
        File result=File.createTempFile("calepin-",".csp",dir);
        try(FileOutputStream out=new FileOutputStream(result)){out.write(sealed);}
        catch(IOException|RuntimeException e){result.delete();throw e;}
        return result;
    }
    static Intent chooser(Context c,File file){
        String name=filename();
        Uri uri=FileProvider.getUriForFile(c,c.getPackageName()+".backupshare",file,name);
        Intent send=new Intent(Intent.ACTION_SEND).setType(MIME).putExtra(Intent.EXTRA_STREAM,uri);
        send.setClipData(ClipData.newRawUri(name,uri));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(send,"Choisir Drive ou une application");
    }
}
