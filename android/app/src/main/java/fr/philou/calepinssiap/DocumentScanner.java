package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.util.Base64;
import java.io.*;

final class DocumentScanner {
    private DocumentScanner(){}
    static String encode(Bitmap image)throws IOException{
        for(int quality=90;quality>=65;quality-=5){
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            if(!image.compress(Bitmap.CompressFormat.JPEG,quality,out))throw new IOException("JPEG");
            if(out.size()<=1500000)return "data:image/jpeg;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);
        }
        throw new IOException("Scan trop volumineux");
    }
    static final class CropView extends View{
        private Bitmap image;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        private final RectF frame=new RectF();
        // Coordinates normalized to the displayed image, clockwise from the upper left.
        private final float[] corners=new float[8];
        private int selected=-1;
        CropView(Context ctx,Bitmap image){super(ctx);this.image=image;setBackgroundColor(Color.BLACK);setContentDescription("Quatre coins du document");setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);setClickable(true);reset();}
        void reset(){float[] a={.03f,.03f,.97f,.03f,.97f,.97f,.03f,.97f};System.arraycopy(a,0,corners,0,8);invalidate();}
        void rotate(){if(image==null)return;Matrix m=new Matrix();m.postRotate(90);Bitmap rotated=Bitmap.createBitmap(image,0,0,image.getWidth(),image.getHeight(),m,true);if(rotated!=image){image.recycle();image=rotated;}reset();}
        void release(){Bitmap b=image;image=null;if(b!=null&&!b.isRecycled())b.recycle();}
        private void updateFrame(){
            if(image==null)return;
            float margin=16*getResources().getDisplayMetrics().density;
            float w=Math.max(1,getWidth()-2*margin),h=Math.max(1,getHeight()-2*margin);
            float scale=Math.min(w/image.getWidth(),h/image.getHeight());w=image.getWidth()*scale;h=image.getHeight()*scale;
            frame.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);
        }
        private float x(int i){return frame.left+corners[2*i]*frame.width();}
        private float y(int i){return frame.top+corners[2*i+1]*frame.height();}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(image==null)return;updateFrame();
            paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);c.drawBitmap(image,null,frame,paint);
            Path polygon=new Path();polygon.moveTo(x(0),y(0));for(int i=1;i<4;i++)polygon.lineTo(x(i),y(i));polygon.close();
            paint.setColor(0x3067E8F9);c.drawPath(polygon,paint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);paint.setColor(0xff67e8f9);c.drawPath(polygon,paint);
            paint.setStyle(Paint.Style.FILL);float radius=10*getResources().getDisplayMetrics().density;
            for(int i=0;i<4;i++){paint.setColor(i==selected?Color.YELLOW:0xff67e8f9);c.drawCircle(x(i),y(i),radius,paint);paint.setColor(Color.BLACK);paint.setTextSize(radius*1.2f);paint.setTextAlign(Paint.Align.CENTER);c.drawText(Integer.toString(i+1),x(i),y(i)+radius*.42f,paint);}
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(image==null)return false;
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    selected=-1;float distance=48*getResources().getDisplayMetrics().density;
                    for(int i=0;i<4;i++){float d=(float)Math.hypot(x(i)-e.getX(),y(i)-e.getY());if(d<distance){selected=i;distance=d;}}
                    if(selected<0)return false;
                    getParent().requestDisallowInterceptTouchEvent(true);invalidate();return true;
                case MotionEvent.ACTION_MOVE:
                    if(selected>=0){corners[2*selected]=Math.max(0,Math.min(1,(e.getX()-frame.left)/frame.width()));corners[2*selected+1]=Math.max(0,Math.min(1,(e.getY()-frame.top)/frame.height()));invalidate();}return true;
                case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:
                    selected=-1;getParent().requestDisallowInterceptTouchEvent(false);invalidate();return true;
                default:return true;
            }
        }
        Bitmap render(int mode){
            if(image==null)throw new IllegalArgumentException();
            return rectify(image,corners.clone(),mode);
        }
    }
    static Bitmap rectify(Bitmap src,float[] normalized,int mode){
        if(normalized.length!=8||mode<0||mode>3)throw new IllegalArgumentException();
        float[] p=normalized.clone();for(int i=0;i<8;i++){if(!Float.isFinite(p[i])||p[i]<0||p[i]>1)throw new IllegalArgumentException();p[i]*=(i%2==0?src.getWidth():src.getHeight());}
        // Convex ordered quadrilateral; reject crossed or near-degenerate corners.
        double area=0;
        for(int i=0;i<4;i++){int j=(i+1)%4,k=(i+2)%4;double cross=(p[2*j]-p[2*i])*(p[2*k+1]-p[2*j+1])-(p[2*j+1]-p[2*i+1])*(p[2*k]-p[2*j]);if(cross<=1)throw new IllegalArgumentException();area+=(double)p[2*i]*p[2*j+1]-(double)p[2*j]*p[2*i+1];}
        if(area/2<src.getWidth()*(double)src.getHeight()*.005)throw new IllegalArgumentException();
        double w=Math.max(distance(p,0,1),distance(p,3,2)),h=Math.max(distance(p,0,3),distance(p,1,2));if(w<24||h<24)throw new IllegalArgumentException();
        double scale=Math.min(1,2400/Math.max(w,h));
        int width=Math.max(1,(int)Math.round(w*scale)),height=Math.max(1,(int)Math.round(h*scale));
        Matrix map=new Matrix();
        if(!map.setPolyToPoly(p,0,new float[]{0,0,width,0,width,height,0,height},0,4))throw new IllegalArgumentException();
        Bitmap out=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(out);c.drawColor(Color.WHITE);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        if(mode==1){float a=1.22f,b=-20;paint.setColorFilter(new ColorMatrixColorFilter(new float[]{a,0,0,0,b,0,a,0,0,b,0,0,a,0,b,0,0,0,1,0}));}
        if(mode==2){ColorMatrix gray=new ColorMatrix();gray.setSaturation(0);paint.setColorFilter(new ColorMatrixColorFilter(gray));}
        c.drawBitmap(src,map,paint);
        if(mode==3){
            // Global Otsu threshold; suitable for evenly lit pages.
            int[] hist=new int[256],row=new int[width];long sum=0,total=(long)width*height;
            for(int y=0;y<height;y++){out.getPixels(row,0,width,0,y,width,1);for(int color:row){int gray=gray(color);hist[gray]++;sum+=gray;}}
            int threshold=127;long count=0,weighted=0;double best=-1;
            for(int i=0;i<256;i++){count+=hist[i];weighted+=(long)i*hist[i];long remaining=total-count;if(count==0||remaining==0)continue;double delta=weighted/(double)count-(sum-weighted)/(double)remaining;double score=count*(double)remaining*delta*delta;if(score>best){best=score;threshold=i;}}
            for(int y=0;y<height;y++){out.getPixels(row,0,width,0,y,width,1);for(int x=0;x<width;x++)row[x]=gray(row[x])<=threshold?Color.BLACK:Color.WHITE;out.setPixels(row,0,width,0,y,width,1);}
        }
        return out;
    }
    private static int gray(int c){return (77*Color.red(c)+150*Color.green(c)+29*Color.blue(c))>>8;}
    private static double distance(float[] p,int a,int b){return Math.hypot(p[2*a]-p[2*b],p[2*a+1]-p[2*b+1]);}
}
