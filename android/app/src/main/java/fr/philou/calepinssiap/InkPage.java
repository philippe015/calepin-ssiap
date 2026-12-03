package fr.philou.calepinssiap;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import org.json.JSONArray;

/** One portrait page, resolution-independent strokes in integer coordinates 0..1000. */
public final class InkPage extends View {
    private static final int MAX_STROKES=300, MAX_POINTS=4000, MAX_TOTAL=60000;
    private JSONArray strokes;
    private JSONArray active;
    private int pointer=-1, total;
    private boolean stylusOnly, dark;
    private Runnable changed;
    private final RectF paper=new RectF();

    public InkPage(Context context,JSONArray source,boolean dark){
        super(context);this.dark=dark;strokes=clean(source);recount();
        setContentDescription("Surface manuscrite");
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        setFocusable(true);setClickable(true);
    }
    public static JSONArray clean(JSONArray source){
        JSONArray out=new JSONArray();if(source==null)return out;
        int total=0;
        for(int i=0;i<source.length()&&out.length()<MAX_STROKES;i++){
            JSONArray row=source.optJSONArray(i);if(row==null||row.length()<2||row.length()%2!=0)continue;
            int len=row.length();if(len>MAX_POINTS*2||total+len/2>MAX_TOTAL)continue;
            JSONArray valid=new JSONArray();boolean ok=true;
            for(int j=0;j<len;j++){Object v=row.opt(j);if(!(v instanceof Number)){ok=false;break;}double x=((Number)v).doubleValue();if(!Double.isFinite(x)||x<0||x>1000||x!=Math.floor(x)){ok=false;break;}valid.put((int)x);}
            if(ok){out.put(valid);total+=len/2;}
        }
        return out;
    }
    public JSONArray snapshot(){return clean(strokes);}
    public int count(){return strokes.length();}
    public boolean isStylusOnly(){return stylusOnly;}
    public void setStylusOnly(boolean value){stylusOnly=value;active=null;pointer=-1;invalidate();}
    public void setChangedListener(Runnable listener){changed=listener;}
    private void recount(){total=0;for(int i=0;i<strokes.length();i++)total+=strokes.optJSONArray(i).length()/2;}
    private void notifyChange(){invalidate();if(changed!=null)changed.run();}
    public void undo(){if(strokes.length()==0)return;strokes.remove(strokes.length()-1);recount();notifyChange();}
    public void clear(){strokes=new JSONArray();active=null;pointer=-1;total=0;notifyChange();}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
        float margin=8*getResources().getDisplayMetrics().density;
        float width=Math.max(1,w-2*margin),height=Math.max(1,h-2*margin);
        if(width/height>0.7071f)width=height*0.7071f;else height=width/0.7071f;
        paper.set((w-width)/2,(h-height)/2,(w+width)/2,(h+height)/2);
    }
    private static void stroke(Canvas c,RectF r,JSONArray a,Paint p){
        if(a==null||a.length()<2)return;
        float x=r.left+r.width()*a.optInt(0)/1000f,y=r.top+r.height()*a.optInt(1)/1000f;
        if(a.length()==2){c.drawPoint(x,y,p);return;}
        Path path=new Path();path.moveTo(x,y);
        for(int i=2;i<a.length();i+=2)path.lineTo(r.left+r.width()*a.optInt(i)/1000f,r.top+r.height()*a.optInt(i+1)/1000f);
        c.drawPath(path,p);
    }
    public static void drawPage(Canvas c,RectF r,JSONArray data,boolean dark){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.parseColor(dark?"#152235":"#FFFFFF"));p.setStyle(Paint.Style.FILL);c.drawRect(r,p);
        p.setColor(Color.parseColor(dark?"#34465C":"#D9E2ED"));p.setStrokeWidth(Math.max(.6f,r.width()/600f));
        for(int i=1;i<28;i++){float y=r.top+r.height()*i/28f;c.drawLine(r.left,y,r.right,y,p);}
        p.setColor(Color.parseColor(dark?"#E5EDF8":"#172554"));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,r.width()/185f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        c.save();c.clipRect(r);
        for(int i=0;i<data.length();i++)stroke(c,r,data.optJSONArray(i),p);
        c.restore();
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);drawPage(canvas,paper,strokes,dark);
        if(active!=null){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(Color.parseColor(dark?"#E5EDF8":"#172554"));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,paper.width()/185f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);canvas.save();canvas.clipRect(paper);stroke(canvas,paper,active,p);canvas.restore();}
    }
    private void point(float x,float y){
        if(active==null||active.length()/2>=MAX_POINTS||total+active.length()/2>=MAX_TOTAL)return;
        int xx=Math.round(Math.max(0,Math.min(1,(x-paper.left)/paper.width()))*1000);
        int yy=Math.round(Math.max(0,Math.min(1,(y-paper.top)/paper.height()))*1000);
        int n=active.length();if(n>=2&&active.optInt(n-2)==xx&&active.optInt(n-1)==yy)return;
        active.put(xx);active.put(yy);
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        int action=e.getActionMasked(),i=e.getActionIndex();
        if(action==MotionEvent.ACTION_DOWN){
            int tool=e.getToolType(i);if(stylusOnly&&tool!=MotionEvent.TOOL_TYPE_STYLUS&&tool!=MotionEvent.TOOL_TYPE_ERASER)return false;
            if(!paper.contains(e.getX(i),e.getY(i)))return false;
            if(strokes.length()>=MAX_STROKES||total>=MAX_TOTAL){android.widget.Toast.makeText(getContext(),"Page pleine : créez une autre note",android.widget.Toast.LENGTH_SHORT).show();return false;}
            pointer=e.getPointerId(i);active=new JSONArray();point(e.getX(i),e.getY(i));getParent().requestDisallowInterceptTouchEvent(true);invalidate();return true;
        }
        if(pointer<0)return false;
        int j=e.findPointerIndex(pointer);
        if(action==MotionEvent.ACTION_MOVE&&j>=0){for(int h=0;h<e.getHistorySize();h++)point(e.getHistoricalX(j,h),e.getHistoricalY(j,h));point(e.getX(j),e.getY(j));invalidate();}
        else if(action==MotionEvent.ACTION_CANCEL){active=null;pointer=-1;getParent().requestDisallowInterceptTouchEvent(false);invalidate();}
        else if((action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)&&e.getPointerId(i)==pointer){
            point(e.getX(i),e.getY(i));if(active!=null&&active.length()>0){strokes.put(active);total+=active.length()/2;}active=null;pointer=-1;getParent().requestDisallowInterceptTouchEvent(false);performClick();notifyChange();
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
