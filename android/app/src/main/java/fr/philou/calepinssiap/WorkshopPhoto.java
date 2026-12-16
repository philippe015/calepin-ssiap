package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;

/** Les coordonnées sont exprimées en pourcentage de l’image, quelle que soit la densité. */
final class WorkshopPhoto extends View {
    private final Bitmap bitmap;
    private final Workshops.Card scene;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final RectF frame=new RectF();
    private final RectF target=new RectF();
    private final float density;
    private float x=-1,y=-1,downX,downY;
    private boolean moved,corrected;
    private final int slop;

    WorkshopPhoto(Context context,Bitmap bitmap,Workshops.Card scene){
        super(context);
        this.bitmap=bitmap;
        this.scene=scene;
        density=getResources().getDisplayMetrics().density;
        slop=android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        setContentDescription("Scène illustrée · "+scene.title+". Les positions sont proposées sous l’image.");
        setFocusable(true);
        setClickable(true);
    }

    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int w=MeasureSpec.getSize(widthSpec);
        int h=Math.min(Math.round(330*density),Math.round((float)w*bitmap.getHeight()/bitmap.getWidth()));
        setMeasuredDimension(w,resolveSize(h,heightSpec));
    }

    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        float scale=Math.min((float)w/bitmap.getWidth(),(float)h/bitmap.getHeight());
        float dx=(w-scale*bitmap.getWidth())/2,dy=(h-scale*bitmap.getHeight())/2;
        frame.set(dx,dy,w-dx,h-dy);
        int[] b=scene.box;
        target.set(dx+b[0]*frame.width()/100,dy+b[1]*frame.height()/100,
                   dx+b[2]*frame.width()/100,dy+b[3]*frame.height()/100);
    }

    boolean hasPoint(){return x>=0;}
    boolean hit(){return scene.hit(x,y);}
    void reveal(){corrected=true;setClickable(false);setFocusable(false);invalidate();}
    @Override public boolean onTouchEvent(MotionEvent event){
        if(corrected)return false;
        float px=event.getX(),py=event.getY();
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                downX=px;downY=py;moved=false;return frame.contains(px,py);
            case MotionEvent.ACTION_MOVE:
                if(Math.abs(px-downX)>slop||Math.abs(py-downY)>slop)moved=true;
                return true;
            case MotionEvent.ACTION_UP:
                if(!moved&&frame.contains(px,py)){
                    x=(px-frame.left)*100/frame.width();
                    y=(py-frame.top)*100/frame.height();
                    invalidate();
                    performClick();
                }
                return true;
            default:return true;
        }
    }

    @Override public boolean performClick(){return super.performClick();}

    @Override protected void onDraw(Canvas canvas){
        paint.setStyle(Paint.Style.FILL);
        canvas.drawBitmap(bitmap,null,frame,paint);
        paint.setStyle(Paint.Style.STROKE);
        for(int pass=0;pass<2;pass++){
            paint.setStrokeWidth((pass==0?6:3)*density);
            if(corrected){
                paint.setColor(pass==0?Color.BLACK:0xff56ffaf);
                canvas.drawRoundRect(target,6*density,6*density,paint);
            }
            if(hasPoint()){
                paint.setColor(pass==0?Color.BLACK:0xffffcf58);
                canvas.drawCircle(frame.left+frame.width()*x/100,frame.top+frame.height()*y/100,10*density,paint);
            }
        }
    }
}
