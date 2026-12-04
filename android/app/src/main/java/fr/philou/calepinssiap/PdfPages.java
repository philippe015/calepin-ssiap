package fr.philou.calepinssiap;

import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import java.io.*;
import java.util.HashSet;
import org.json.*;

final class PdfPages {
    private PdfPages(){}
    static String filename(String value){
        String s=value==null?"":value.trim().replaceAll("[\\p{Cntrl}/\\\\:*?\"<>|]","_");
        if(s.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))s=s.substring(0,s.length()-4).trim();
        if(s.isEmpty()||s.equals(".")||s.equals(".."))s="calepin-documents";
        return s.length()>100?s.substring(0,100):s;
    }
    static void write(OutputStream out,JSONObject note,int[] order,String title,boolean captions)throws Exception{
        JSONArray images=note.getJSONArray("images");
        if(order==null||order.length==0||order.length>12)throw new IOException("Pages");
        HashSet<Integer> seen=new HashSet<>();
        for(int i:order)if(i<0||i>=images.length()||!seen.add(i))throw new IOException("Ordre");
        JSONArray meta=PhotoTools.metadata(note,images.length());
        PdfDocument doc=new PdfDocument();
        try{
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);p.setColor(Color.BLACK);p.setTextSize(11);
            int pageNo=1;
            for(int i:order){
                Bitmap bitmap=PhotoTools.decode(images.getString(i),2400);
                if(bitmap==null)throw new IOException("Photo "+(i+1)+" illisible");
                try{
                    PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pageNo).create());
                    Canvas c=page.getCanvas();c.drawColor(Color.WHITE);
                    float top=24,bottom=818;
                    if(captions){
                        String cap=meta.optJSONObject(i).optString("caption");
                        String header=title+" · "+pageNo+"/"+order.length;
                        int n=Math.max(1,p.breakText(header,true,547,null));c.drawText(header.substring(0,n),24,22,p);
                        top=40;
                        while(!cap.isEmpty()&&top<150){
                            int k=Math.max(1,p.breakText(cap,true,547,null));c.drawText(cap.substring(0,k),24,top,p);cap=cap.substring(k);top+=14;
                        }
                        top+=8;bottom=804;
                        c.drawText("Calepin SSIAP · by Philou Cyberpunk",24,824,p);
                    }
                    float scale=Math.min(547f/bitmap.getWidth(),(bottom-top)/bitmap.getHeight());
                    float width=bitmap.getWidth()*scale,height=bitmap.getHeight()*scale,left=(595-width)/2,y=top+(bottom-top-height)/2;
                    c.drawBitmap(bitmap,null,new RectF(left,y,left+width,y+height),p);doc.finishPage(page);
                }finally{bitmap.recycle();}
                pageNo++;
            }
            doc.writeTo(out);
        }finally{doc.close();}
    }
}
