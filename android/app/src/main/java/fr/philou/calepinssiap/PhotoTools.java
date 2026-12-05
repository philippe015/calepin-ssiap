package fr.philou.calepinssiap;
import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.util.Base64;
import android.view.*;
import androidx.exifinterface.media.ExifInterface;
import java.io.*;
import org.json.*;

final class PhotoTools {
    private static final int INPUT_LIMIT=40*1024*1024, JPEG_LIMIT=1500000;
    static final int OCR_LIMIT=16000;
    static String cleanOcr(String value){if(value==null)return "";int end=Math.min(value.length(),OCR_LIMIT);if(end>0&&Character.isHighSurrogate(value.charAt(end-1)))end--;return value.substring(0,end);}
    static JSONArray metadata(JSONObject n,int count){
        JSONArray old=n.optJSONArray("photoMeta"),out=new JSONArray();
        for(int i=0;i<count;i++){
            JSONObject src=old==null?null:old.optJSONObject(i),o=new JSONObject();
            String text=src==null?"":src.optString("caption","");
            try{o.put("caption",text.substring(0,Math.min(300,text.length())));o.put("addedAt",src==null?0:Math.max(0,src.optLong("addedAt")));o.put("ocrText",src==null?"":cleanOcr(src.optString("ocrText","")));}catch(JSONException e){throw new IllegalArgumentException(e);}
            out.put(o);
        }
        return out;
    }
    static String searchText(JSONObject n){JSONArray a=n.optJSONArray("photoMeta");StringBuilder b=new StringBuilder();if(a!=null)for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null)b.append(o.optString("caption")).append(' ').append(cleanOcr(o.optString("ocrText"))).append(' ');}return b.toString();}
    static Bitmap decode(String data,int max){
        int comma=data.indexOf(',');if(comma<0)return null;
        byte[] bytes=Base64.decode(data.substring(comma+1),Base64.DEFAULT);
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);
        if(o.outWidth<1||o.outHeight<1)return null;
        o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/(long)o.inSampleSize>max*1.5)o.inSampleSize*=2;
        o.inJustDecodeBounds=false;return BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);
    }
    static String encode(Context context,Uri uri)throws IOException{return encode(context,uri,false);}
    static String encode(Context context,Uri uri,boolean compact)throws IOException{
        byte[] bytes;
        try(InputStream in=context.getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            if(in==null)throw new IOException("Source");
            byte[] buf=new byte[32768];int n,total=0;
            while((n=in.read(buf))!=-1){total+=n;if(total>INPUT_LIMIT)throw new IOException("40 Mo maximum");out.write(buf,0,n);}bytes=out.toByteArray();
        }
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);
        if(o.outWidth<1||o.outHeight<1)throw new IOException("Image");
        o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/(long)o.inSampleSize>4800)o.inSampleSize*=2;
        o.inJustDecodeBounds=false;Bitmap b=BitmapFactory.decodeByteArray(bytes,0,bytes.length,o);if(b==null)throw new IOException("Image");
        try{
            int orientation=1;try{orientation=new ExifInterface(new ByteArrayInputStream(bytes)).getAttributeInt(ExifInterface.TAG_ORIENTATION,1);}catch(IOException ignored){}
            Matrix transform=new Matrix();
            switch(orientation){case 2:transform.setScale(-1,1);break;case 3:transform.setRotate(180);break;case 4:transform.setScale(1,-1);break;case 5:transform.setRotate(90);transform.postScale(-1,1);break;case 6:transform.setRotate(90);break;case 7:transform.setRotate(-90);transform.postScale(-1,1);break;case 8:transform.setRotate(-90);break;}
            float scale=Math.min(1f,(compact?1600f:3200f)/Math.max(b.getWidth(),b.getHeight()));transform.postScale(scale,scale);
            if(!transform.isIdentity()){Bitmap resized=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),transform,true);if(resized!=b){b.recycle();b=resized;}}
            for(int attempt=0;attempt<6;attempt++){
                ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.JPEG,Math.max(compact?55:70,(compact?78:90)-attempt*5),out);
                if(out.size()<=(compact?500000:JPEG_LIMIT))return "data:image/jpeg;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);
                if(attempt>=2){Bitmap resized=Bitmap.createScaledBitmap(b,Math.max(1,b.getWidth()*85/100),Math.max(1,b.getHeight()*85/100),true);if(resized!=b){b.recycle();b=resized;}}
            }
            throw new IOException("Photo trop volumineuse");
        }finally{b.recycle();}
    }
    static final class ZoomView extends View {
        private Bitmap image;private float zoom=1,dx,dy,lastX,lastY;private final ScaleGestureDetector detector;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        ZoomView(Context c,Bitmap b){super(c);image=b;setContentDescription("Photo zoomable");setBackgroundColor(Color.BLACK);
            detector=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(ScaleGestureDetector d){changeZoom(d.getScaleFactor());return true;}});}
        void release(){image=null;invalidate();}
        void reset(){zoom=1;dx=dy=0;invalidate();}
        void changeZoom(float f){zoom=Math.max(1,Math.min(6,zoom*f));clamp();invalidate();}
        private float fit(){return image==null?1:Math.min(getWidth()/(float)image.getWidth(),getHeight()/(float)image.getHeight());}
        private void clamp(){if(image==null)return;float s=fit()*zoom;float x=Math.max(0,(image.getWidth()*s-getWidth())/2),y=Math.max(0,(image.getHeight()*s-getHeight())/2);dx=Math.max(-x,Math.min(x,dx));dy=Math.max(-y,Math.min(y,dy));}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(image==null||image.isRecycled())return;clamp();float s=fit()*zoom,w=image.getWidth()*s,h=image.getHeight()*s,x=(getWidth()-w)/2+dx,y=(getHeight()-h)/2+dy;c.drawBitmap(image,null,new RectF(x,y,x+w,y+h),paint);}
        @Override public boolean onTouchEvent(MotionEvent e){detector.onTouchEvent(e);int a=e.getActionMasked();if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_UP){int i=a==MotionEvent.ACTION_POINTER_UP&&e.getActionIndex()==0?1:0;lastX=e.getX(i);lastY=e.getY(i);}else if(a==MotionEvent.ACTION_MOVE&&e.getPointerCount()==1&&!detector.isInProgress()){dx+=e.getX()-lastX;dy+=e.getY()-lastY;lastX=e.getX();lastY=e.getY();clamp();invalidate();}else if(a==MotionEvent.ACTION_UP)performClick();return true;}
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
