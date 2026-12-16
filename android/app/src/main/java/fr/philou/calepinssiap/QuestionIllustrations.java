package fr.philou.calepinssiap;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.*;
import org.json.JSONObject;

/** Affichage hors connexion commun aux révisions et à l’écrit Expert. */
final class QuestionIllustrations {
    private static final String DEFAULT_SCENE="revisions/formation.webp";
    private final NativeCalepinActivity host;
    private Dialog zoom;

    QuestionIllustrations(NativeCalepinActivity host){this.host=host;}

    // Un identifiant importé peut correspondre à un tout autre énoncé.
    // Ne jamais ouvrir de chemin ni d’URL fourni par une banque personnelle.
    static void bind(JSONObject index,List<QcmAcademy.Question> bundled,List<QcmAcademy.Question> personal){
        Map<String,String> byText=new HashMap<>();
        for(QcmAcademy.Question q:bundled){
            q.image=index.optString(q.id,"");
            if(!personal.isEmpty())byText.putIfAbsent(key(q),q.image);
        }
        for(QcmAcademy.Question q:personal)q.image=byText.getOrDefault(key(q),DEFAULT_SCENE);
    }

    private static String key(QcmAcademy.Question q){
        return q.level+"|"+q.text.trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
    }

    private int dp(int value){return Math.round(value*host.getResources().getDisplayMetrics().density);}

    void close(){
        if(zoom!=null){zoom.dismiss();zoom=null;}
    }

    private void enlarge(Bitmap image,QcmAcademy.Question q,String title,boolean timed){
        if(!host.roundAvailable()||image==null)return;
        close();
        zoom=host.showIllustration(image,(timed?"Le chronomètre continue.\n":"")+q.text,title);
    }

    // Le bilan peut contenir 229 erreurs. Décoder une image uniquement à son ouverture.
    void openFromReport(QcmAcademy.Question q){
        if(!q.image.isEmpty())enlarge(host.assetImage(q.image,1),q,q.chapter,false);
    }

    void add(LinearLayout page,QcmAcademy.Question q,int index,boolean timed){
        if(q.image.isEmpty())return;
        Bitmap image=host.assetImage(q.image,1);
        if(image==null)return;
        String title="Question "+(index+1)+" · "+q.chapter;
        Runnable open=()->enlarge(image,q,title,timed);
        LinearLayout row=new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0,dp(4),0,dp(4));
        ImageView preview=new ImageView(host);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setImageBitmap(image);
        preview.setContentDescription("Agrandir la scène · "+title);
        preview.setOnClickListener(v->open.run());
        int height=host.getResources().getConfiguration().screenHeightDp<600?88:132;
        row.addView(preview,new LinearLayout.LayoutParams(0,dp(height),3));
        LinearLayout actions=new LinearLayout(host);
        actions.setOrientation(LinearLayout.VERTICAL);
        TextView tag=new TextView(host);
        tag.setText("Illustration IA");
        tag.setTextSize(13);
        tag.setTypeface(null,Typeface.BOLD);
        tag.setTextColor(host.roundAccent());
        tag.setGravity(Gravity.CENTER);
        tag.setPadding(0,dp(5),0,dp(5));
        actions.addView(tag);
        Button button=new Button(host);
        button.setAllCaps(false);
        button.setText("Agrandir l’image");
        button.setMinHeight(dp(48));
        button.setOnClickListener(v->open.run());
        actions.addView(button,new LinearLayout.LayoutParams(-1,-2));
        row.addView(actions,new LinearLayout.LayoutParams(0,-2,2));
        page.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
}
