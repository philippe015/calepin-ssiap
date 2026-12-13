package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Read the selected PDF locally, one page at a time. Never save it in the notebook. */
final class CometePdfReader {
    private static final int MAX_PAGES=12, MAX_BYTES=24*1024*1024, MAX_SIDE=2400;
    private CometePdfReader(){}

    static String read(Context context,Uri uri) throws Exception {
        // Some providers (e.g. cloud storage) supply a pipe; PdfRenderer needs a seekable file.
        File copy=File.createTempFile("comete-", ".pdf",context.getCacheDir());
        try{
            try(InputStream input=context.getContentResolver().openInputStream(uri);
                FileOutputStream output=new FileOutputStream(copy)){
                if(input==null)throw new IOException("Document indisponible.");
                byte[] buffer=new byte[16384];
                int total=0;
                for(int count;(count=input.read(buffer))!=-1;){
                    total+=count;
                    if(total>MAX_BYTES)throw new IOException("PDF trop volumineux : limite de 24 Mo.");
                    output.write(buffer,0,count);
                }
            }
            try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(copy,ParcelFileDescriptor.MODE_READ_ONLY);
                PdfRenderer pdf=new PdfRenderer(fd);
                TextRecognizer reader=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)){
                int pages=pdf.getPageCount();
                if(pages<1||pages>MAX_PAGES)throw new IOException("Le PDF doit contenir de 1 à 12 pages.");
                StringBuilder text=new StringBuilder();
                for(int i=0;i<pages;i++){
                    Bitmap bitmap;
                    try(PdfRenderer.Page page=pdf.openPage(i)){
                        float scale=MAX_SIDE/(float)Math.max(page.getWidth(),page.getHeight());
                        int width=Math.max(1,Math.round(page.getWidth()*scale));
                        int height=Math.max(1,Math.round(page.getHeight()*scale));
                        bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
                        try{
                            bitmap.eraseColor(Color.WHITE);
                            Matrix matrix=new Matrix();matrix.setScale(scale,scale);
                            page.render(bitmap,null,matrix,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                        }catch(RuntimeException|Error error){bitmap.recycle();throw error;}
                    }
                    String recognized;
                    try{recognized=Tasks.await(reader.process(InputImage.fromBitmap(bitmap,0))).getText().trim();}
                    finally{bitmap.recycle();}
                    if(recognized.isEmpty())continue;
                    if(text.length()>0)text.append('\n').append(CometePlanning.PAGE_BREAK).append('\n');
                    if(text.length()+recognized.length()>PhotoTools.OCR_LIMIT)
                        throw new IOException("Trop de texte reconnu. Importe le planning par petits PDF.");
                    text.append(recognized);
                }
                if(text.length()==0)throw new IOException("Aucun texte lisible dans ce PDF.");
                return text.toString();
            }
        }finally{copy.delete();}
    }
}
