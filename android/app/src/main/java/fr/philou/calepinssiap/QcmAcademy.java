package fr.philou.calepinssiap;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.util.AtomicFile;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class QcmAcademy {
    private static final String BANK="ssiap-qcm-bank.json", BUNDLED="banque-qcm-ssiap.json";
    private static final int MAX=4*1024*1024;
    private final Activity host;
    private final boolean dark;
    private final Runnable chooseImport;
    private final int bg,fg,accent,muted;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private Dialog dialog;
    private LinearLayout panel;
    private ArrayList<Question> bank=new ArrayList<>(),session=new ArrayList<>(),bundled=new ArrayList<>(),personal=new ArrayList<>();
    private boolean usingPersonal=false;
    private ArrayList<Attempt> attempts=new ArrayList<>();
    private final ArrayList<CheckBox> boxes=new ArrayList<>();
    private int level=1,index=0,score=0;
    private boolean timed=true,exam=false,answered=false;
    private long deadline;
    private TextView clock;
    private final Runnable tick=new Runnable(){public void run(){
        if(dialog==null||!dialog.isShowing()||answered||!timed||clock==null)return;
        long left=Math.max(0,deadline-SystemClock.elapsedRealtime());
        clock.setText("Temps : "+((left+999)/1000)+" s");
        if(left==0){submit(true);return;}
        handler.postDelayed(this,200);
    }};
    private static final class Question {
        String id,chapter,text,source;
        int level;
        ArrayList<String> options=new ArrayList<>();
        Set<Integer> correct=new LinkedHashSet<>();
    }
    private static final class Attempt {
        final Question question;final Set<Integer> selected;final boolean ok,expired;
        Attempt(Question q,Set<Integer> selected,boolean expired){
            this.question=q;this.selected=new LinkedHashSet<>(selected);this.expired=expired;
            ok=!expired&&q.correct.equals(selected);
        }
    }
    QcmAcademy(Activity host,boolean dark,Runnable importer){
        this.host=host;this.dark=dark;chooseImport=importer;
        bg=Color.parseColor(dark?"#0B101C":"#F1F5F9");fg=Color.parseColor(dark?"#E5EDF8":"#172554");
        accent=Color.parseColor(dark?"#67E8F9":"#075985");muted=Color.parseColor(dark?"#AABCD2":"#475569");
        prefs=host.getSharedPreferences("qcm-academy",Context.MODE_PRIVATE);
    }
    private static byte[] read(InputStream stream)throws IOException{
        if(stream==null)throw new IOException("Flux absent");
        try(InputStream in=stream;ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n,total=0;
            while((n=in.read(buf))!=-1){total+=n;if(total>MAX)throw new IOException("Banque trop grande");out.write(buf,0,n);}
            return out.toByteArray();
        }
    }
    private static String required(JSONObject o,String field,int max)throws JSONException{
        Object raw=o.opt(field);if(!(raw instanceof String))throw new JSONException(field);
        String s=((String)raw).trim();if(s.isEmpty()||s.length()>max)throw new JSONException(field);return s;
    }
    private static ArrayList<Question> parse(byte[] data)throws Exception{
        JSONObject root=new JSONObject(new String(data,StandardCharsets.UTF_8));
        if(root.optInt("schema")!=1)throw new JSONException("Schema");
        JSONArray list=root.getJSONArray("questions");if(list.length()==0||list.length()>5000)throw new JSONException("Taille");
        ArrayList<Question> result=new ArrayList<>();Set<String> ids=new HashSet<>(),keys=new HashSet<>();
        for(int j=0;j<list.length();j++){
            JSONObject raw=list.getJSONObject(j);Question q=new Question();
            q.id=required(raw,"id",100);if(!ids.add(q.id))throw new JSONException("ID dupliqué");
            q.level=raw.getInt("level");if(q.level!=1&&q.level!=2)throw new JSONException("Niveau");
            q.chapter=required(raw,"chapter",100);q.text=required(raw,"question",2000);
            q.source=required(raw,"source",200)+" · "+required(raw,"sheet",100)+" · ligne "+raw.getInt("row");
            JSONArray options=raw.getJSONArray("options"),correct=raw.getJSONArray("correct");
            if(options.length()<2||options.length()>7||correct.length()<1||correct.length()>options.length())throw new JSONException("Réponses");
            for(int i=0;i<options.length();i++){
                Object option=options.get(i);if(!(option instanceof String)||((String)option).trim().isEmpty()||((String)option).length()>1500)throw new JSONException("Choix");
                q.options.add(((String)option).trim());
            }
            for(int i=0;i<correct.length();i++){Object value=correct.get(i);if(!(value instanceof Number))throw new JSONException("Correction");int c=((Number)value).intValue();if(((Number)value).doubleValue()!=c||c<0||c>=q.options.size()||!q.correct.add(c))throw new JSONException("Correction");}
            String key=q.level+"|"+q.text.toLowerCase(Locale.ROOT).replaceAll("\\s+"," ")+"|"+q.options.toString().toLowerCase(Locale.ROOT);
            if(!keys.add(key))throw new JSONException("Question dupliquée");
            result.add(q);
        }
        return result;
    }
    static void importBank(Context c,InputStream in)throws Exception{
        byte[] data=read(in);parse(data);
        AtomicFile file=new AtomicFile(new File(c.getFilesDir(),BANK));FileOutputStream out=null;
        try{out=file.startWrite();out.write(data);file.finishWrite(out);c.getSharedPreferences("qcm-academy",Context.MODE_PRIVATE).edit().putBoolean("personal-bank",true).apply();}
        catch(Exception e){if(out!=null)file.failWrite(out);throw e;}
    }
    private void load(){
        bundled.clear();personal.clear();
        try{bundled=parse(read(host.getAssets().open(BUNDLED)));}
        catch(Exception e){android.util.Log.e("CalepinNative","Banque intégrée illisible",e);toast("Banque intégrée indisponible");}
        AtomicFile file=new AtomicFile(new File(host.getFilesDir(),BANK));
        try{personal=parse(read(file.openRead()));}
        catch(FileNotFoundException ignored){}
        catch(Exception e){toast("Banque personnelle illisible : réimportez le fichier original.");}
        usingPersonal=!personal.isEmpty()&&(bundled.isEmpty()||prefs.getBoolean("personal-bank",false));
        bank=usingPersonal?personal:bundled;
    }
    private void chooseBank(boolean usePersonal){
        if(usePersonal&&personal.isEmpty()){toast("Aucune banque personnelle importée");return;}
        if(!usePersonal&&bundled.isEmpty()){toast("Banque intégrée indisponible");return;}
        usingPersonal=usePersonal;bank=usingPersonal?personal:bundled;
        prefs.edit().putBoolean("personal-bank",usingPersonal).apply();setup();
    }
    private void toast(String s){Toast.makeText(host,s,Toast.LENGTH_SHORT).show();}
    private int dp(int n){return Math.round(n*host.getResources().getDisplayMetrics().density);}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(host);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(host);l.setOrientation(LinearLayout.HORIZONTAL);return l;}
    private TextView text(String t,int size,int color){TextView v=new TextView(host);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(5),0,dp(5));return v;}
    private Button button(String t,Runnable r){Button b=new Button(host);b.setAllCaps(false);b.setText(t);b.setTextColor(fg);b.setOnClickListener(v->r.run());return b;}
    private void equal(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
    private CheckBox check(String t,boolean selected){CheckBox b=new CheckBox(host);b.setText(t);b.setTextColor(fg);b.setChecked(selected);return b;}
    private void shell(String title){
        handler.removeCallbacks(tick);clock=null;
        if(dialog==null){
            dialog=new Dialog(host,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
            dialog.setOnDismissListener(x->{handler.removeCallbacks(tick);dialog=null;});
            dialog.setOnKeyListener((d,key,event)->{if(key==KeyEvent.KEYCODE_BACK&&event.getAction()==KeyEvent.ACTION_UP){if(!session.isEmpty()&&attempts.size()<session.size())confirmExit();else close();return true;}return false;});
        }
        LinearLayout root=vertical();root.setBackgroundColor(bg);root.setPadding(dp(12),dp(10),dp(12),dp(8));
        root.addView(text(title,24,accent));
        ScrollView scroll=new ScrollView(host);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        panel=vertical();scroll.addView(panel);
        TextView footer=text("Cyberpunk Training Academy · by Philou Cyberpunk",12,muted);footer.setGravity(Gravity.CENTER);root.addView(footer);
        dialog.setContentView(root);if(!dialog.isShowing())dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    void close(){handler.removeCallbacks(tick);if(dialog!=null){Dialog d=dialog;dialog=null;d.dismiss();}session.clear();attempts.clear();}
    private void confirmExit(){new AlertDialog.Builder(host).setTitle("Abandonner la série ?").setMessage("Cette série incomplète ne sera pas comptabilisée.").setNegativeButton("Continuer",null).setPositiveButton("Abandonner",(d,i)->setup()).show();}
    void open(){load();setup();}
    private Set<String> missed(){return new HashSet<>(prefs.getStringSet("missed-"+level,Collections.emptySet()));}
    private ArrayList<Question> pool(String chapter,boolean mistakes){
        ArrayList<Question> p=new ArrayList<>();Set<String> missed=mistakes?missed():Collections.emptySet();
        for(Question q:bank)if(q.level==level&&(chapter==null||chapter.equals(q.chapter))&&(!mistakes||missed.contains(q.id)))p.add(q);
        return p;
    }
    private void setup(){
        session.clear();attempts.clear();shell("Révisions SSIAP");
        long n1=0,n2=0;for(Question q:bank)if(q.level==1)n1++;else n2++;
        panel.addView(text("SSIAP 1 : "+n1+" questions · SSIAP 2 : "+n2+" questions",16,accent));
        panel.addView(text("Les corrections proviennent de vos fichiers de formation ; elles ne constituent pas une vérification réglementaire actuelle.",13,muted));
        panel.addView(text(usingPersonal?"Banque personnelle":"Banque intégrée · disponible hors connexion",14,muted));
        if(!bundled.isEmpty()&&usingPersonal)panel.addView(button("Utiliser la banque intégrée",()->chooseBank(false)));
        if(!personal.isEmpty()&&!usingPersonal)panel.addView(button("Utiliser ma banque personnelle",()->chooseBank(true)));
        panel.addView(button(bank.isEmpty()?"Importer la banque QCM":"Importer / remplacer ma banque personnelle",()->{close();chooseImport.run();}));
        if(bank.isEmpty()){panel.addView(text("Téléchargez banque-qcm-ssiap.json, puis sélectionnez-le ici. Le carnet utilise ensuite la banque hors connexion.",15,fg));panel.addView(button("Fermer révisions",this::close));return;}
        LinearLayout row=horizontal();equal(row,button("SSIAP 1"+(level==1?" ✓":""),()->{level=1;setup();}));equal(row,button("SSIAP 2"+(level==2?" ✓":""),()->{level=2;setup();}));panel.addView(row);
        TreeSet<String> chapters=new TreeSet<>();for(Question q:bank)if(q.level==level)chapters.add(q.chapter);
        ArrayList<String> choices=new ArrayList<>();choices.add("Tous les chapitres");choices.addAll(chapters);
        Spinner chapter=new Spinner(host);chapter.setContentDescription("Chapitre QCM");chapter.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_spinner_dropdown_item,choices));panel.addView(chapter);
        Spinner size=new Spinner(host);size.setContentDescription("Nombre de questions");size.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_spinner_dropdown_item,new String[]{"10 questions","20 questions","40 questions","Toutes les questions"}));size.setSelection(2);panel.addView(size);
        CheckBox chrono=check("Chronomètre : 30 secondes par question",timed);panel.addView(chrono);
        CheckBox examen=check("Examen blanc (correction en fin de série)",exam);panel.addView(examen);
        panel.addView(text("Séries terminées : "+prefs.getInt("sessions-"+level,0)+" · Dernière note : "+prefs.getString("last-"+level,"—"),14,fg));
        panel.addView(text("Questions à revoir : "+pool(null,true).size(),14,muted));
        panel.addView(button("Commencer la série",()->{
            timed=chrono.isChecked();exam=examen.isChecked();
            ArrayList<Question> list=pool(chapter.getSelectedItemPosition()==0?null:choices.get(chapter.getSelectedItemPosition()),false);
            int[] lengths={10,20,40,Integer.MAX_VALUE};start(list,lengths[size.getSelectedItemPosition()]);
        }));
        panel.addView(button("Revoir mes erreurs",()->{timed=chrono.isChecked();exam=false;start(pool(null,true),Integer.MAX_VALUE);}));
        panel.addView(button("Fermer révisions",this::close));
    }
    private void start(ArrayList<Question> list,int max){
        if(list.isEmpty()){toast("Aucune question disponible");return;}
        Collections.shuffle(list);
        session=new ArrayList<>(list.subList(0,Math.min(max,list.size())));
        attempts.clear();index=0;score=0;question();
    }
    private void question(){
        answered=false;boxes.clear();Question q=session.get(index);shell("SSIAP "+level+" · Question "+(index+1)+"/"+session.size());
        panel.addView(text(q.chapter,14,muted));
        if(timed){clock=text("Temps : 30 s",18,accent);panel.addView(clock);}
        panel.addView(text(exam?"Examen blanc":"Score : "+score+" / "+attempts.size(),14,accent));
        panel.addView(text(q.text,21,fg));
        panel.addView(text("Sélectionnez toutes les réponses exactes.",14,muted));
        for(int i=0;i<q.options.size();i++){
            CheckBox b=check((i+1)+". "+q.options.get(i),false);b.setContentDescription("Réponse "+(i+1));boxes.add(b);panel.addView(b);
        }
        panel.addView(button("Valider la réponse",()->submit(false)));
        panel.addView(button("Passer la question",()->submit(true)));
        panel.addView(button("Quitter la série",this::confirmExit));
        if(timed){deadline=SystemClock.elapsedRealtime()+30000;handler.post(tick);}
    }
    private void submit(boolean expired){
        if(answered||session.isEmpty()||index>=session.size())return;
        Set<Integer> chosen=new LinkedHashSet<>();for(int i=0;i<boxes.size();i++)if(boxes.get(i).isChecked())chosen.add(i);
        if(!expired&&chosen.isEmpty()){toast("Sélectionnez au moins une réponse");return;}
        answered=true;handler.removeCallbacks(tick);
        Attempt attempt=new Attempt(session.get(index),chosen,expired);attempts.add(attempt);if(attempt.ok)score++;
        if(exam){next();return;}
        shell(attempt.ok?"Réponse correcte":"Correction");
        explain(attempt);
        panel.addView(button("Question suivante",this::next));
        panel.addView(button("Quitter la série",this::confirmExit));
    }
    private void explain(Attempt attempt){
        Question q=attempt.question;
        panel.addView(text(q.text,18,fg));
        if(attempt.expired)panel.addView(text("Question passée ou temps écoulé.",14,muted));
        for(int i=0;i<q.options.size();i++){
            boolean correct=q.correct.contains(i),selected=attempt.selected.contains(i);
            panel.addView(text((correct?"✓ Bonne réponse · ":selected?"✗ Votre réponse · ":"")+q.options.get(i),16,correct?accent:fg));
        }
        panel.addView(text("Correction issue de : "+q.source,12,muted));
    }
    private void next(){if(++index<session.size())question();else results();}
    private void results(){
        handler.removeCallbacks(tick);
        int total=session.size();
        String grade=String.format(Locale.FRANCE,"%.1f/20",20.0*score/total);
        Set<String> missed=missed();for(Attempt a:attempts){if(a.ok)missed.remove(a.question.id);else missed.add(a.question.id);}
        prefs.edit().putStringSet("missed-"+level,missed).putInt("sessions-"+level,prefs.getInt("sessions-"+level,0)+1).putString("last-"+level,grade).apply();
        shell("Résultat SSIAP "+level);
        panel.addView(text(score+" / "+total+" bonnes réponses",24,accent));
        panel.addView(text("Note : "+grade,24,accent));
        panel.addView(text("Barème d’entraînement : 1 point uniquement si toutes les réponses exactes sont sélectionnées et aucune réponse fausse. Ce résultat n’est pas une certification officielle.",14,muted));
        for(Attempt a:attempts)if(!a.ok){panel.addView(text("À revoir · "+a.question.chapter,15,accent));explain(a);}
        panel.addView(button("Nouvelle série",this::setup));panel.addView(button("Fermer révisions",this::close));
    }
}
