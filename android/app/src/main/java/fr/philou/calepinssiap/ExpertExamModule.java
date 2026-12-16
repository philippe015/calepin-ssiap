package fr.philou.calepinssiap;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.Bitmap;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.text.SimpleDateFormat;

/** Training-only written exams with a single elapsed-realtime deadline. */
final class ExpertExamModule {
    private final NativeCalepinActivity host;
    private final SharedPreferences prefs;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Dialog screen;
    private AlertDialog overlay;
    private Dialog zoom,reviewScreen;
    private JSONObject images;
    private static final String PICTURES="illustrations";
    private Runnable ticker;
    private int level=2;
    private boolean running;
    ExpertExamModule(NativeCalepinActivity host){this.host=host;prefs=host.getSharedPreferences("ssiap-expert-exam",Context.MODE_PRIVATE);}
    private int dp(int n){return Math.round(n*host.getResources().getDisplayMetrics().density);}
    private LinearLayout col(){LinearLayout a=new LinearLayout(host);a.setOrientation(LinearLayout.VERTICAL);return a;}
    private TextView text(String value,int size){TextView t=new TextView(host);t.setText(value);t.setTextSize(size);t.setTextColor(host.roundFg());t.setPadding(0,dp(5),0,dp(5));return t;}
    private void label(LinearLayout a,String value,int size){a.addView(text(value,size));}
    private Button btn(LinearLayout a,String title,Runnable run){Button b=new Button(host);b.setAllCaps(false);b.setText(title);b.setOnClickListener(v->{if(host.roundAvailable())run.run();});a.addView(b);return b;}
    private void toast(String msg){Toast.makeText(host,msg,Toast.LENGTH_SHORT).show();}
    private LinearLayout page(String title,Runnable back){
        close();Dialog d=new Dialog(host,host.roundDark()?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);screen=d;
        LinearLayout root=col();root.setPadding(dp(12),dp(10),dp(12),dp(10));root.setBackgroundColor(host.roundBg());
        TextView heading=text(title,23);heading.setTextColor(host.roundAccent());root.addView(heading);
        if(back!=null)btn(root,"Retour Examen Expert",back);else btn(root,"Fermer Examen Expert",this::close);
        ScrollView scroll=new ScrollView(host);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=col();scroll.addView(area);
        d.setContentView(root);d.show();if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);if(host.roundPrivacy())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
        return area;
    }
    private void closeImage(){
        if(zoom!=null){zoom.dismiss();zoom=null;}
    }
    void close(){running=false;closeImage();
        if(reviewScreen!=null){reviewScreen.dismiss();reviewScreen=null;}
        if(overlay!=null){overlay.dismiss();overlay=null;}if(ticker!=null){handler.removeCallbacks(ticker);ticker=null;}if(screen!=null){screen.dismiss();screen=null;}}
    private void launch(Runnable action){close();action.run();}
    void open(){
        if(!host.roundAvailable())return;
        LinearLayout a=page("Examen SSIAP Expert",null);
        label(a,"Parcours de préparation · SSIAP 1 et 2 · hors connexion",16);
        label(a,"Entraînement non officiel. Les simulations ne remplacent ni les épreuves réelles, ni le jury.",13);
        CheckBox illustrated=new CheckBox(host);
        illustrated.setText("Afficher les illustrations pendant l’écrit");
        illustrated.setTextColor(host.roundFg());
        illustrated.setChecked(prefs.getBoolean(PICTURES,true));
        illustrated.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean(PICTURES,checked).apply());
        a.addView(illustrated);
        label(a,"Images IA facultatives. Répondez à partir de l’énoncé. Le corrigé illustré reste disponible à la fin de la série.",14);
        RadioGroup levels=new RadioGroup(host);levels.setOrientation(RadioGroup.HORIZONTAL);
        for(int i=1;i<=2;i++){RadioButton b=new RadioButton(host);b.setText("SSIAP "+i);b.setTextColor(host.roundFg());b.setId(View.generateViewId());levels.addView(b);if(i==level)levels.check(b.getId());}
        a.addView(levels);levels.setOnCheckedChangeListener((g,id)->{level=levels.getChildAt(0).getId()==id?1:2;open();});
        label(a,level==1?"Écrit : 30 questions / 30 min · ronde pratique : 15 min à l’examen réel.":"Écrit : 40 questions / 40 min · pédagogie : 15 + 15 min · PC : 20 min à l’examen réel.",15);
        btn(a,"Démarrer l’écrit — "+ExpertExamRules.questions(level)+" questions",()->start(level));
        btn(a,"Progression et plan de révision",()->progress(level));
        if(level==1){btn(a,"Entraînement — cas pratiques Terrain Academy",()->launch(host::expertTerrain));}
        else {btn(a,"Pédagogie — tirage Oral Academy",()->launch(host::expertOral));btn(a,"Pratique — simulateur PC",()->launch(host::expertPc));btn(a,"Entraînement — SSI Pro QCM",()->launch(host::expertSsi));btn(a,"Jury IA locale (facultatif)",()->launch(()->host.openTutor("Pose-moi une question de jury pédagogique SSIAP 2, attends ma réponse, puis donne un retour indicatif sans inventer de règle.","")));}
        btn(a,"Réviser les QCM et mes erreurs",()->launch(host::expertQcm));
        btn(a,"Réglementation Expert",()->launch(host::expertRegulations));
        btn(a,"Référentiel officiel — annexe IX",()->{try{host.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(ExpertExamRules.SOURCE)));}catch(Exception e){toast("Navigateur indisponible");}});
    }
    private JSONArray history(int n){try{return new JSONArray(prefs.getString("history-"+n,"[]"));}catch(Exception e){return new JSONArray();}}
    private void progress(int n){
        LinearLayout a=page("Progression SSIAP "+n,this::open);JSONArray rows=history(n);
        label(a,"Examens écrits Expert terminés : "+rows.length()+" (50 derniers)",17);
        if(rows.length()==0)label(a,"Aucun examen écrit Expert terminé. Commencez par un examen diagnostic.",15);
        else{
            JSONObject last=rows.optJSONObject(rows.length()-1);
            if(last!=null){label(a,"Dernier résultat : "+last.optString("grade"),20);label(a,"Plan de révision selon le dernier écrit",18);
                JSONObject chapters=last.optJSONObject("chapters");if(chapters!=null){ArrayList<String> keys=new ArrayList<>();chapters.keys().forEachRemaining(keys::add);
                    keys.sort(Comparator.comparingDouble(k->{JSONObject c=chapters.optJSONObject(k);return c==null?1:1.0*c.optInt("correct")/Math.max(1,c.optInt("total"));}));
                    for(String k:keys){JSONObject c=chapters.optJSONObject(k);if(c!=null)label(a,k+" : "+c.optInt("correct")+"/"+c.optInt("total")+" · "+ExpertExamRules.recommendation(c.optInt("correct"),c.optInt("total")),15);}
                }
            }
            label(a,"Historique des écrits",18);for(int i=rows.length()-1;i>=0;i--){JSONObject x=rows.optJSONObject(i);if(x!=null)label(a,x.optString("date")+" · "+x.optString("grade"),14);}
        }
        label(a,"Autres compétences — activités existantes, non équivalentes à une aptitude officielle",17);
        if(n==2){label(a,"Exercices PC enregistrés : "+count("ssiap-pc")+" · Exercices SSI enregistrés : "+count("ssiap-ssi-simulator")+" · Séries Oral Academy : "+count("ssiap-oral-qcm"),15);}
        else label(a,"Pratique : travailler les cas fictifs dans Terrain Academy et réaliser les exercices pratiques avec un centre de formation. Les cas écrits ne remplacent pas une ronde réelle ni une évaluation pratique.",15);
        btn(a,"Réviser les erreurs dans QCM Academy",()->launch(host::expertQcm));
        btn(a,"Réviser les références réglementaires",()->launch(host::expertRegulations));
    }
    private int count(String store){try{return new JSONArray(host.getSharedPreferences(store,Context.MODE_PRIVATE).getString("history","[]")).length();}catch(Exception e){return 0;}}
    private void start(int n){
        final ArrayList<QcmAcademy.Question> bank;final ArrayList<QcmAcademy.Question> questions=new ArrayList<>();
        try{bank=QcmAcademy.expertBank(host,n);for(int i:ExpertExamRules.draw(bank.size(),ExpertExamRules.questions(n),new Random()))questions.add(bank.get(i));}
        catch(Exception e){toast("Banque intégrée insuffisante ou indisponible");return;}
        new AlertDialog.Builder(host).setTitle("Examen écrit SSIAP "+n).setMessage(questions.size()+" questions · "+questions.size()+" minutes au total. Correction finale. Le temps continue en arrière-plan. Une fermeture ou un redémarrage abandonne cette série ; les résultats terminés sont conservés.").setNegativeButton("Annuler",null).setPositiveButton("Commencer l’examen",(d,w)->run(n,questions)).show();
    }
    private void run(int n,ArrayList<QcmAcademy.Question> questions){
        close();running=true;Dialog d=new Dialog(host,host.roundDark()?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);screen=d;d.setCancelable(false);
        LinearLayout root=col();root.setBackgroundColor(host.roundBg());root.setPadding(dp(12),dp(10),dp(12),dp(10));label(root,"Écrit Expert SSIAP "+n,23);
        TextView clock=text("",20),status=text("",16);root.addView(clock);root.addView(status);
        ScrollView scroll=new ScrollView(host);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=col();scroll.addView(area);
        final boolean illustrated=prefs.getBoolean(PICTURES,true);
        final ArrayList<Set<Integer>> selections=new ArrayList<>();for(int i=0;i<questions.size();i++)selections.add(new LinkedHashSet<>());
        final int[] cursor={0};final long deadline=SystemClock.elapsedRealtime()+ExpertExamRules.durationMs(n);
        final Runnable[] render={null};
        final java.util.function.Consumer<Boolean> finish=expired->{if(!running)return;running=false;close();result(n,questions,selections,expired);};
        Runnable askFinish=()->overlay=new AlertDialog.Builder(host).setTitle("Terminer l’écrit ?").setMessage("Les réponses non renseignées seront comptées comme incorrectes.").setNegativeButton("Continuer",null).setPositiveButton("Confirmer le rendu",(x,y)->finish.accept(false)).show();
        btn(root,"Rendre la copie",askFinish);
        btn(root,"Abandonner l’examen",()->overlay=new AlertDialog.Builder(host).setTitle("Abandonner sans enregistrer ?").setNegativeButton("Continuer",null).setPositiveButton("Abandonner",(x,y)->{close();open();}).show());
        render[0]=()->{
            if(!running)return;closeImage();area.removeAllViews();scroll.scrollTo(0,0);
            final int index=cursor[0];QcmAcademy.Question q=questions.get(index);
            Runnable update=()->{int answered=0;for(Set<Integer> s:selections)if(!s.isEmpty())answered++;status.setText("Question "+(index+1)+"/"+questions.size()+" · "+answered+" renseignée(s)");};update.run();
            label(area,q.chapter,14);label(area,q.text,21);
            if(illustrated)illustration(area,q,index,true);
            label(area,"Cochez toutes les réponses exactes. Correction à la fin.",14);
            for(int i=0;i<q.options.size();i++){final int k=i;CheckBox b=new CheckBox(host);b.setText(q.options.get(i));b.setTextColor(host.roundFg());b.setChecked(selections.get(index).contains(i));area.addView(b);
                b.setOnCheckedChangeListener((v,checked)->{if(!running)return;if(checked)selections.get(index).add(k);else selections.get(index).remove(k);update.run();});}
            if(index>0)btn(area,"Question précédente",()->{cursor[0]--;render[0].run();});
            if(index+1<questions.size())btn(area,"Question suivante",()->{cursor[0]++;render[0].run();});
            btn(area,"Aller à une question",()->{String[] items=new String[questions.size()];for(int i=0;i<items.length;i++)items[i]="Question "+(i+1)+(selections.get(i).isEmpty()?" · non renseignée":" · renseignée");overlay=new AlertDialog.Builder(host).setTitle("Navigation").setItems(items,(x,y)->{if(running){cursor[0]=y;render[0].run();}}).setNegativeButton("Fermer",null).show();});
        };
        ticker=new Runnable(){public void run(){if(!running||screen!=d)return;long left=Math.max(0,deadline-SystemClock.elapsedRealtime());long sec=(left+999)/1000;clock.setText(String.format(Locale.FRANCE,"Temps restant : %02d:%02d",sec/60,sec%60));if(left==0)finish.accept(true);else handler.postDelayed(this,250);}};
        d.setContentView(root);d.show();if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);if(host.roundPrivacy())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}render[0].run();ticker.run();
    }
    private void result(int n,List<QcmAcademy.Question> qs,List<Set<Integer>> choices,boolean expired){
        LinearLayout a=page("Résultat écrit Expert",this::open);int correct=0,blank=0;Map<String,int[]> stats=new TreeMap<>();StringBuilder review=new StringBuilder();
        for(int i=0;i<qs.size();i++){
            QcmAcademy.Question q=qs.get(i);Set<Integer> chosen=choices.get(i);boolean ok=ExpertExamRules.correct(q.correct,chosen);
            if(ok)correct++;if(chosen.isEmpty())blank++;int[] c=stats.computeIfAbsent(q.chapter,k->new int[2]);c[1]++;if(ok)c[0]++;
            if(!ok){review.append("\n").append(i+1).append(". ").append(q.text).append("\nVotre réponse : ").append(options(q,chosen)).append("\nCorrigé de la banque : ").append(options(q,q.correct)).append("\nSource : ").append(q.source).append("\n");}
        }
        String grade=String.format(Locale.FRANCE,"%d/%d · %.1f/20",correct,qs.size(),ExpertExamRules.grade(correct,qs.size()));
        String threshold=ExpertExamRules.writtenThreshold(correct,qs.size())?"Seuil écrit de 12/20 atteint (indicatif)":"Seuil écrit de 12/20 non atteint";
        String date=new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE).format(new Date());
        StringBuilder report=new StringBuilder("BILAN D’ENTRAÎNEMENT SSIAP "+n+" — NON OFFICIEL\n"+date+"\n"+grade+"\n"+threshold+"\nNon renseignées : "+blank+"\n"+(expired?"Temps écoulé\n":"")+"\nCompétences par chapitre :\n");
        label(a,grade,25);label(a,threshold,17);label(a,"Non renseignées : "+blank+" · "+(expired?"Temps écoulé":"Copie rendue"),15);
        btn(a,"Corrigé illustré",()->openReview(qs,choices));
        JSONObject chapterJson=new JSONObject();
        for(Map.Entry<String,int[]> e:stats.entrySet()){int[] c=e.getValue();String line=e.getKey()+" : "+c[0]+"/"+c[1]+" · "+ExpertExamRules.recommendation(c[0],c[1]);report.append(line).append("\n");label(a,line,15);try{JSONObject item=new JSONObject();item.put("correct",c[0]);item.put("total",c[1]);chapterJson.put(e.getKey(),item);}catch(JSONException ignored){}}
        try{JSONArray history=history(n);JSONObject item=new JSONObject();item.put("date",date);item.put("grade",grade);item.put("chapters",chapterJson);history.put(item);while(history.length()>50)history.remove(0);if(!prefs.edit().putString("history-"+n,history.toString()).commit())toast("Historique non sauvegardé");}catch(JSONException e){toast("Historique non sauvegardé");}
        report.append("\nCorrections des erreurs :\n").append(review).append("\nSupport pédagogique : réponses de la banque de formation, pas un audit juridique. Les autres épreuves sont évaluées en centre.");
        String body=report.toString();
        btn(a,"Enregistrer le bilan / exporter PDF",()->{close();host.roundNote("Bilan Examen Expert SSIAP "+n,"Formation",body);});
        btn(a,"Voir le plan de révision",()->progress(n));
        label(a,"Corrections des erreurs",19);label(a,review.length()==0?"Aucune erreur.":review.toString(),15);
    }
    // La clé de la banque reste identique après un tirage ou une navigation arrière.
    private String assetFor(String id){
        if(images==null){
            try(BufferedReader reader=new BufferedReader(new InputStreamReader(
                    host.getAssets().open("expert/index.json"),StandardCharsets.UTF_8))){
                StringBuilder data=new StringBuilder();
                String line;
                while((line=reader.readLine())!=null)data.append(line);
                images=new JSONObject(data.toString());
            }catch(IOException|JSONException e){
                android.util.Log.w("ExpertExam","Index des illustrations indisponible",e);
                images=new JSONObject();
            }
        }
        return images.optString(id,"");
    }

    private void illustration(LinearLayout page,QcmAcademy.Question q,int index,boolean timed){
        String asset=assetFor(q.id);
        if(asset.isEmpty())return;
        Bitmap image=host.assetImage(asset,1);
        if(image==null)return;
        String title="Question "+(index+1)+" · "+q.chapter;
        Runnable enlarge=()->{
            if(!host.roundAvailable()||(timed&&!running))return;
            closeImage();
            String note=timed?"Le chronomètre continue.\n":"";
            zoom=host.showIllustration(image,note+q.text,title);
        };
        LinearLayout row=new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(0,dp(4),0,dp(4));
        ImageView preview=new ImageView(host);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setImageBitmap(image);
        preview.setContentDescription("Agrandir la scène · "+title);
        preview.setOnClickListener(v->enlarge.run());
        int height=host.getResources().getConfiguration().screenHeightDp<600?88:132;
        row.addView(preview,new LinearLayout.LayoutParams(0,dp(height),3));
        LinearLayout actions=col();
        TextView tag=text("Illustration IA",13);
        tag.setTextColor(host.roundAccent());
        tag.setGravity(android.view.Gravity.CENTER);
        actions.addView(tag);
        btn(actions,"Agrandir l’image",enlarge);
        row.addView(actions,new LinearLayout.LayoutParams(0,-2,2));
        page.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }

    // Une seule scène décodée à la fois, sans recalcul du résultat ni nouvel historique.
    private void openReview(List<QcmAcademy.Question> qs,List<Set<Integer>> choices){
        if(running||reviewScreen!=null)return;
        List<Integer> all=new ArrayList<>(),errors=new ArrayList<>();
        for(int i=0;i<qs.size();i++){
            all.add(i);
            if(!ExpertExamRules.correct(qs.get(i).correct,choices.get(i)))errors.add(i);
        }
        Dialog d=new Dialog(host,host.roundDark()?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        reviewScreen=d;
        LinearLayout root=col();
        root.setPadding(dp(12),dp(8),dp(12),dp(8));root.setBackgroundColor(host.roundBg());
        btn(root,"Retour au bilan",d::dismiss);
        CheckBox filter=new CheckBox(host);
        filter.setText("Mes erreurs et questions sans réponse ("+errors.size()+")");
        filter.setTextColor(host.roundFg());filter.setChecked(!errors.isEmpty());
        if(!errors.isEmpty())root.addView(filter);
        TextView position=text("",16);position.setTextColor(host.roundAccent());root.addView(position);
        ScrollView scroll=new ScrollView(host);
        LinearLayout card=col();scroll.addView(card);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(host);nav.setOrientation(LinearLayout.HORIZONTAL);root.addView(nav);
        int[] cursor={0};
        Button previous=btn(nav,"Précédente",()->{}),next=btn(nav,"Suivante",()->{});
        previous.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        next.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        Runnable render=()->{
            closeImage();card.removeAllViews();scroll.scrollTo(0,0);
            List<Integer> order=filter.isChecked()?errors:all;
            int index=order.get(cursor[0]);
            QcmAcademy.Question q=qs.get(index);
            Set<Integer> selected=choices.get(index);
            boolean right=ExpertExamRules.correct(q.correct,selected);
            position.setText("Correction "+(cursor[0]+1)+" / "+order.size()+"  ·  Question "+(index+1));
            label(card,q.chapter,14);label(card,q.text,19);
            illustration(card,q,index,false);
            label(card,selected.isEmpty()?"Sans réponse":right?"Réponse exacte":"Réponse incorrecte",17);
            if(!selected.isEmpty())label(card,"Votre choix\n"+options(q,selected),16);
            TextView answer=text("Réponse attendue\n"+options(q,q.correct),17);
            answer.setTextColor(host.roundAccent());card.addView(answer);
            label(card,q.source,13);
            previous.setEnabled(cursor[0]>0);next.setEnabled(cursor[0]+1<order.size());
        };
        filter.setOnCheckedChangeListener((v,checked)->{cursor[0]=0;render.run();});
        previous.setOnClickListener(v->{cursor[0]--;render.run();});
        next.setOnClickListener(v->{cursor[0]++;render.run();});
        d.setOnDismissListener(x->{if(reviewScreen==d){closeImage();reviewScreen=null;}});
        render.run();
        d.setContentView(root);d.show();
        if(d.getWindow()!=null){
            d.getWindow().setLayout(-1,-1);
            if(host.roundPrivacy())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private String options(QcmAcademy.Question q,Set<Integer> ids){ArrayList<String> values=new ArrayList<>();for(int i:ids)if(i>=0&&i<q.options.size())values.add(q.options.get(i));return values.isEmpty()?"Non renseignée":String.join(" ; ",values);}
}
