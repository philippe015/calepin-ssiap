package fr.philou.calepinssiap;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/** Bundled Latin-script model; user explicitly requests each recognition. */
final class OcrEngine {
    interface Result {void done(String text,Exception error);}
    private OcrEngine(){}
    static void read(String image,Result callback){
        Handler main=new Handler(Looper.getMainLooper());
        new Thread(()->{
            Bitmap bitmap=null;TextRecognizer reader=null;
            try{
                bitmap=PhotoTools.decode(image,2400);
                if(bitmap==null)throw new IllegalArgumentException("Image invalide");
                reader=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
                final Bitmap ownedBitmap=bitmap;final TextRecognizer ownedReader=reader;
                reader.process(InputImage.fromBitmap(bitmap,0)).addOnCompleteListener(task->{
                    String text="";Exception error=null;
                    try{if(task.isSuccessful()&&task.getResult()!=null)text=PhotoTools.cleanOcr(task.getResult().getText());else error=task.getException()!=null?task.getException():new IllegalStateException("OCR annulé");}
                    catch(Exception e){error=e;}
                    finally{try{ownedReader.close();}finally{ownedBitmap.recycle();}}
                    callback.done(text,error);
                });
            }catch(Exception e){
                if(reader!=null)try{reader.close();}catch(Exception ignored){}
                if(bitmap!=null&&!bitmap.isRecycled())bitmap.recycle();
                main.post(()->callback.done("",e));
            }
        },"calepin-ocr").start();
    }
}
