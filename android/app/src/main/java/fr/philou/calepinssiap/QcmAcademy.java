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
    private final NativeCalepinActivity host;
    private final QuestionIllustrations illustrations;
    private final boolean dark;
    private final Runnable chooseImport;
    private final int bg,fg,accent,muted;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private final QuizSounds sounds;
    private Dialog dialog;
    private LinearLayout panel;
    private ArrayList<Question> bank=new ArrayList<>(),session=new ArrayList<>(),bundled=new ArrayList<>(),personal=new ArrayList<>();
    private boolean usingPersonal=false;
    private ArrayList<Attempt> attempts=new ArrayList<>();
    private final ArrayList<CheckBox> boxes=new ArrayList<>();
    private int level=1,index=0,score=0;
    private boolean timed=true,exam=false,answered=false;
    private long deadline,remaining=30000;
    private boolean intensive=false,background=false;
    private String sessionId="";
    private android.speech.tts.TextToSpeech tts;
    private boolean ttsReady=false;
    private CountdownView clock;
    /** Draw the timer without changing TextView text, layout, or accessibility
     * properties at each tick. Accessibility services can query remaining time. */
    private final class CountdownView extends View {
        private final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private int seconds=30;
        CountdownView(long ms){
            super(host);
            seconds=(int)Math.max(0,Math.min(30,(ms+999)/1000));
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            setContentDescription("Chronomètre visuel");
        }
        void update(int value){
            int next=Math.max(0,Math.min(30,value));
            if(next!=seconds){seconds=next;invalidate();}
        }
        @Override public void onInitializeAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeInfo info){
            super.onInitializeAccessibilityNodeInfo(info);
            info.setText("Temps : "+seconds+" s");
            info.setClassName("android.widget.TextView");
        }
        @Override protected void onDraw(android.graphics.Canvas canvas){
            super.onDraw(canvas);
            int tone=seconds<=5?errorColor():seconds<=10?(dark?0xFFFCD34D:0xFF92400E):accent;
            float textSize=18*getResources().getDisplayMetrics().scaledDensity;
            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);paint.setTextSize(textSize);paint.setColor(tone);
            float baseline=dp(4)-paint.ascent();canvas.drawText("Temps : "+seconds+" s",dp(2),baseline,paint);
            float left=dp(2),right=Math.max(left,getWidth()-dp(2)),bottom=getHeight()-dp(5),top=bottom-dp(6);
            paint.setColor(lineColor());canvas.drawRoundRect(left,top,right,bottom,dp(3),dp(3),paint);
            if(seconds>0){paint.setColor(tone);canvas.drawRoundRect(left,top,left+(right-left)*seconds/30f,bottom,dp(3),dp(3),paint);}
        }
    }
    private final Runnable tick=new Runnable(){public void run(){
        if(dialog==null||!dialog.isShowing()||answered||!timed||clock==null||background)return;
        long left=Math.max(0,deadline-SystemClock.elapsedRealtime());
        clock.update((int)((left+999)/1000));
        if(left==0){submit(true);return;}
        handler.postDelayed(this,Math.max(1,left%1000==0?1000:left%1000));
    }};
    static final class Question {
        String id,chapter,text,source,fingerprint;
        String image="";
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
    QcmAcademy(NativeCalepinActivity host,boolean dark,Runnable importer){
        illustrations=new QuestionIllustrations(host);
        this.host=host;this.dark=dark;chooseImport=importer;
        bg=Color.parseColor(dark?"#0B101C":"#F1F5F9");fg=Color.parseColor(dark?"#E5EDF8":"#172554");
        accent=Color.parseColor(dark?"#67E8F9":"#075985");muted=Color.parseColor(dark?"#AABCD2":"#475569");
        prefs=host.getSharedPreferences("qcm-academy",Context.MODE_PRIVATE);
        sounds=new QuizSounds(host);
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
    static void validatePortableBank(byte[] data)throws Exception{if(data==null||data.length>MAX)throw new IOException("Banque trop volumineuse");parse(data);}
    static void importBank(Context c,InputStream in)throws Exception{
        byte[] data=read(in);parse(data);
        AtomicFile file=new AtomicFile(new File(c.getFilesDir(),BANK));FileOutputStream out=null;
        try{out=file.startWrite();out.write(data);file.finishWrite(out);c.getSharedPreferences("qcm-academy",Context.MODE_PRIVATE).edit().putBoolean("personal-bank",true).apply();}
        catch(Exception e){if(out!=null)file.failWrite(out);throw e;}
    }
    private static void bindImages(Activity host,List<Question> bundled,List<Question> personal){
        try{
            byte[] data=read(host.getAssets().open("expert/index.json"));
            QuestionIllustrations.bind(new JSONObject(new String(data,StandardCharsets.UTF_8)),bundled,personal);
        }catch(IOException|JSONException e){
            android.util.Log.w("QcmAcademy","Illustrations indisponibles",e);
        }
    }

    // Expert uses the bundled, validated bank only, without modifying personal settings or drafts.
    static ArrayList<Question> expertBank(Activity host,int level)throws Exception{
        ArrayList<Question> list=parse(read(host.getAssets().open(BUNDLED)));
        list.removeIf(q->q.level!=level);
        bindImages(host,list,Collections.emptyList());
        return list;
    }
    private void load(){
        bundled.clear();personal.clear();
        try{bundled=parse(read(host.getAssets().open(BUNDLED)));}
        catch(Exception e){android.util.Log.e("CalepinNative","Banque intégrée illisible",e);toast("Banque intégrée indisponible");}
        AtomicFile file=new AtomicFile(new File(host.getFilesDir(),BANK));
        try{personal=parse(read(file.openRead()));}
        catch(FileNotFoundException ignored){}
        catch(Exception e){toast("Banque personnelle illisible : réimportez le fichier original.");}
        bindImages(host,bundled,personal);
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
    private int cardColor(){return dark?0xFF162235:0xFFFFFFFF;}
    private int lineColor(){return dark?0xFF40536B:0xFFCBD5E1;}
    private int goodColor(){return dark?0xFF86EFAC:0xFF166534;}
    private int errorColor(){return dark?0xFFFCA5A5:0xFF991B1B;}
    private android.graphics.drawable.GradientDrawable shape(int fill,int border,int radius){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));d.setStroke(dp(1),border);return d;
    }
    private void styleCard(View v,int fill,int border,int radius){v.setBackground(shape(fill,border,radius));}
    private void addSpaced(LinearLayout parent,View v){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(3),0,dp(3));parent.addView(v,p);
    }
    private LinearLayout card(){
        LinearLayout v=vertical();styleCard(v,cardColor(),lineColor(),14);v.setPadding(dp(12),dp(8),dp(12),dp(8));return v;
    }
    private void section(String title){TextView v=text(title,14,accent);v.setTypeface(null,android.graphics.Typeface.BOLD);v.setPadding(dp(2),dp(12),dp(2),dp(4));panel.addView(v);}
    private Button button(String t,Runnable r){
        Button b=new Button(host);b.setAllCaps(false);b.setText(t);b.setTextSize(15);b.setTextColor(fg);b.setMinHeight(dp(48));
        b.setPadding(dp(12),dp(9),dp(12),dp(9));
        boolean primary=t.equals("Commencer la série")||t.equals("Valider la réponse")||t.equals("Question suivante")||t.equals("Reprendre la série sauvegardée")||t.equals("Révision du jour")||t.equals("Nouvelle série");
        int fill=primary?(dark?0xFF155E75:0xFF075985):cardColor();
        if(primary){b.setTextColor(Color.WHITE);b.setTypeface(null,android.graphics.Typeface.BOLD);}
        if(t.equals("SSIAP 1 ✓")||t.equals("SSIAP 2 ✓")){fill=dark?0xFF164E63:0xFFDBEAFE;b.setTextColor(dark?0xFFECFEFF:0xFF075985);b.setTypeface(null,android.graphics.Typeface.BOLD);}
        int border=primary||t.endsWith(" ✓")?accent:lineColor();
        b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(dark?0x337CE8F9:0x22075985),shape(fill,border,12),null));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(3),0,dp(3));b.setLayoutParams(p);
        b.setOnClickListener(v->r.run());return b;
    }
    private void equal(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),dp(3),dp(3),dp(3));l.addView(v,p);}
    private CheckBox check(String t,boolean selected){CheckBox b=new CheckBox(host);b.setText(t);b.setTextColor(fg);b.setTextSize(16);b.setMinHeight(dp(44));b.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));b.setChecked(selected);return b;}
    private void styleAnswer(CheckBox b,boolean selected){styleCard(b,selected?(dark?0xFF164353:0xFFE0F2FE):cardColor(),selected?accent:lineColor(),12);b.setPadding(dp(8),dp(8),dp(12),dp(8));}
    private void styleSpinner(Spinner v){
        v.setMinimumHeight(dp(48));styleCard(v,cardColor(),lineColor(),10);v.setPadding(dp(8),dp(6),dp(8),dp(6));v.setPopupBackgroundDrawable(shape(cardColor(),lineColor(),8));
    }
    private void tintBar(ProgressBar bar,int color){
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(lineColor()));
    }
    private void shell(String title){
        illustrations.close();
        handler.removeCallbacks(tick);clock=null;stopSpeech();sounds.stop();
        if(dialog==null){
            dialog=new Dialog(host,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
            dialog.setOnDismissListener(x->{illustrations.close();handler.removeCallbacks(tick);sounds.close();dialog=null;});
            dialog.setOnKeyListener((d,key,event)->{if(key==KeyEvent.KEYCODE_BACK&&event.getAction()==KeyEvent.ACTION_UP){if(active())confirmExit();else close();return true;}return false;});
        }
        LinearLayout root=vertical();root.setBackgroundColor(bg);root.setPadding(dp(12),dp(10),dp(12),dp(8));
        TextView heading=text(title,23,accent);heading.setTypeface(null,android.graphics.Typeface.BOLD);heading.setPadding(dp(12),dp(9),dp(12),dp(9));styleCard(heading,cardColor(),lineColor(),12);root.addView(heading);
        ScrollView scroll=new ScrollView(host);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        panel=vertical();scroll.addView(panel);
        TextView footer=text("Cyberpunk Smart Learning · by Philou Cyberpunk",12,muted);footer.setGravity(Gravity.CENTER);root.addView(footer);
        dialog.setContentView(root);if(!dialog.isShowing())dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
        private boolean active(){return !session.isEmpty()&&index<session.size();}
    private String draftKey(){return "draft-"+(usingPersonal?"personal":"bundled")+"-"+level;}
    private String historyKey(){return "history-"+(usingPersonal?"personal":"bundled")+"-"+level;}
    private String learningKey(){return QcmTracking.key(usingPersonal,level);}
    private Set<Integer> selections(){Set<Integer> result=new LinkedHashSet<>();for(int i=0;i<boxes.size();i++)if(boxes.get(i).isChecked())result.add(i);return result;}
    private String signature(Question q){
        if(q.fingerprint!=null)return q.fingerprint;
        try{
            java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");
            String raw=q.id+"|"+q.level+"|"+q.chapter+"|"+q.text+"|"+new JSONArray(q.options)+"|"+new JSONArray(new TreeSet<>(q.correct));
            return q.fingerprint=android.util.Base64.encodeToString(md.digest(raw.getBytes(StandardCharsets.UTF_8)),android.util.Base64.NO_WRAP);
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    private void saveDraft(){
        if(!active())return;
        try{
            JSONObject state=new JSONObject();state.put("id",sessionId);state.put("timed",timed);state.put("exam",exam);state.put("intensive",intensive);state.put("index",index);
            state.put("remaining",timed&&!answered&&!background&&deadline>0?Math.max(0,deadline-SystemClock.elapsedRealtime()):remaining);
            JSONArray ids=new JSONArray(),signatures=new JSONArray(),results=new JSONArray();
            for(Question q:session){ids.put(q.id);signatures.put(signature(q));}
            for(Attempt a:attempts){JSONObject x=new JSONObject();x.put("selected",new JSONArray(a.selected));x.put("expired",a.expired);results.put(x);}
            state.put("questions",ids);state.put("signatures",signatures);state.put("attempts",results);
            state.put("selected",new JSONArray(answered?Collections.emptySet():selections()));
            if(!prefs.edit().putString(draftKey(),state.toString()).commit())toast("Sauvegarde de série impossible");
        }catch(Exception e){android.util.Log.w("CalepinNative","Sauvegarde QCM impossible",e);}
    }
    private Set<Integer> decodeSelection(JSONArray a,Question q,boolean duplicate)throws JSONException{
        Set<Integer> out=new LinkedHashSet<>();for(int i=0;i<a.length();i++){int raw=a.getInt(i);
            int v=QcmTracking.choice(raw,q.options.size(),duplicate);
            if(v<0||v>=q.options.size()||(!out.add(v)&&!(duplicate&&v==q.options.size()-1)))throw new JSONException("Choix");}return out;
    }
    private void resumeDraft(){
        try{
            JSONObject state=new JSONObject(prefs.getString(draftKey(),""));
            JSONArray ids=state.getJSONArray("questions"),signatures=state.getJSONArray("signatures"),answers=state.getJSONArray("attempts");
            if(ids.length()<1||ids.length()>bank.size()||ids.length()!=signatures.length())throw new JSONException("Taille");
            Map<String,Question> byId=new HashMap<>();for(Question q:bank)if(q.level==level)byId.put(q.id,q);
            ArrayList<Question> restored=new ArrayList<>();Set<String> seen=new HashSet<>();
            boolean[] duplicate=new boolean[ids.length()];
            for(int i=0;i<ids.length();i++){
                String id=ids.getString(i),saved=signatures.getString(i);
                Question q=byId.get(id);
                if(q==null||!seen.add(id)||!QcmTracking.compatible(usingPersonal,saved,signature(q)))throw new JSONException("Banque modifiée");
                duplicate[i]=!signature(q).equals(saved);
                restored.add(q);
            }
            int pos=state.getInt("index");
            if(pos<0||pos>=restored.size()||answers.length()<pos||answers.length()>pos+1)throw new JSONException("Position");
            ArrayList<Attempt> done=new ArrayList<>();int points=0;
            for(int i=0;i<answers.length();i++){JSONObject a=answers.getJSONObject(i);Attempt attempt=new Attempt(restored.get(i),decodeSelection(a.getJSONArray("selected"),restored.get(i),duplicate[i]),a.getBoolean("expired"));done.add(attempt);if(attempt.ok)points++;}
            Set<Integer> picked=decodeSelection(state.getJSONArray("selected"),restored.get(pos),duplicate[pos]);
            session=restored;attempts=done;score=points;index=pos;sessionId=state.getString("id");
            timed=state.getBoolean("timed");exam=state.getBoolean("exam");intensive=state.optBoolean("intensive");remaining=Math.max(0,Math.min(30000,state.optLong("remaining",30000)));
            answered=attempts.size()==index+1;background=false;deadline=0;
            if(answered){if(exam)next();else correction(attempts.get(index));}
            else question(picked,remaining);
        }catch(Exception e){session.clear();attempts.clear();toast("Série incompatible avec la banque actuelle ; démarrez une nouvelle série.");setup();}
    }
    void pauseForBackground(){
        sounds.stop();
        if(!active()||background)return;
        if(timed&&!answered&&deadline>0)remaining=Math.max(0,deadline-SystemClock.elapsedRealtime());
        background=true;handler.removeCallbacks(tick);stopSpeech();saveDraft();
    }
    void resumeFromBackground(){
        if(!background)return;background=false;
        if(active()&&timed&&!answered&&clock!=null){deadline=SystemClock.elapsedRealtime()+remaining;handler.post(tick);}
    }
    void close(){
        illustrations.close();
        if(active())saveDraft();
        handler.removeCallbacks(tick);stopSpeech();sounds.close();
        if(tts!=null){tts.shutdown();tts=null;ttsReady=false;}
        if(dialog!=null){Dialog d=dialog;dialog=null;d.dismiss();}
        session.clear();attempts.clear();boxes.clear();background=false;deadline=0;
    }
    private void confirmExit(){
        pauseForBackground();
        AlertDialog confirm=new AlertDialog.Builder(host).setTitle("Quitter la série ?")
            .setMessage("Sauvegardez la progression ou abandonnez la série. Une série incomplète n’est pas comptabilisée.")
            .setNegativeButton("Continuer",null).setNeutralButton("Sauvegarder et quitter",(d,i)->close())
            .setPositiveButton("Abandonner",(d,i)->{prefs.edit().remove(draftKey()).commit();session.clear();attempts.clear();background=false;setup();}).create();
        confirm.setOnDismissListener(d->{if(active()&&dialog!=null)resumeFromBackground();});confirm.show();
    }
    void open(){load();setup();}
    private Set<String> missed(){
        // RC30 saved the latest verdict per fingerprint even when its shared error list was wrong.
        JSONObject data=learningData();
        Set<String> result=new HashSet<>();
        Set<String> legacy=prefs.getStringSet("missed-"+level,Collections.emptySet());
        Set<String> elsewhere=new HashSet<>();
        for(Question q:usingPersonal?bundled:personal)if(q.level==level)elsewhere.add(q.id);
        for(Question q:bank)if(q.level==level){
            JSONObject entry=learningEntry(data,q);
            Boolean correct=entry!=null&&entry.opt("lastCorrect") instanceof Boolean?entry.optBoolean("lastCorrect"):null;
            // Do not infer mistakes on a replacement import from an unversioned list.
            boolean safe=!usingPersonal&&!elsewhere.contains(q.id)&&!data.has(q.id);
            if(QcmTracking.review(correct,legacy.contains(q.id),safe))result.add(q.id);
        }
        return result;
    }
    private ArrayList<Question> pool(String chapter,boolean mistakes){
        ArrayList<Question> p=new ArrayList<>();Set<String> missed=mistakes?missed():Collections.emptySet();
        for(Question q:bank)if(q.level==level&&(chapter==null||chapter.equals(q.chapter))&&(!mistakes||missed.contains(q.id)))p.add(q);
        return p;
    }
    private JSONObject learningData(){
        try{return new JSONObject(prefs.getString(learningKey(),"{}"));}catch(Exception e){return new JSONObject();}
    }
    private JSONObject learningEntry(JSONObject data,Question question){
        JSONObject entry=data.optJSONObject(question.id);
        return entry!=null&&QcmTracking.compatible(usingPersonal,entry.optString("fingerprint"),signature(question))?entry:null;
    }
    private Set<String> favoriteIds(){
        JSONObject data=learningData();Set<String> result=new HashSet<>();
        for(Question q:bank)if(q.level==level){JSONObject a=learningEntry(data,q);if(a!=null&&a.optBoolean("favorite"))result.add(q.id);}
        return result;
    }
    private boolean setFavorite(Question q,boolean enabled){
        JSONObject data=learningData();
        try{
            JSONObject entry=learningEntry(data,q);if(entry==null){entry=new JSONObject();entry.put("fingerprint",signature(q));}
            entry.put("favorite",enabled);data.put(q.id,entry);
            if(!prefs.edit().putString(learningKey(),data.toString()).commit()){toast("Favori non enregistré");return false;}return true;
        }catch(Exception e){toast("Favori non enregistré");return false;}
    }
    private int statusOf(JSONObject entry){
        if(entry==null)return LearningSchedule.NEW;
        return LearningSchedule.status(entry.optInt("attempts"),entry.optInt("streak"),entry.optBoolean("lastCorrect"));
    }
    private ArrayList<Question> dailyPool(){
        JSONObject data=learningData();long now=System.currentTimeMillis();
        ArrayList<Question> due=new ArrayList<>(),fresh=new ArrayList<>();
        for(Question q:bank)if(q.level==level){
            JSONObject a=learningEntry(data,q);if(statusOf(a)==LearningSchedule.NEW)fresh.add(q);
            else if(a.optLong("due")<=now)due.add(q);
        }
        // Overdue failures first, then earliest scheduled reviews, then unseen items.
        Collections.shuffle(due);Collections.shuffle(fresh);
        due.sort(Comparator.comparingInt((Question q)->statusOf(learningEntry(data,q))==LearningSchedule.RETRY?0:1)
            .thenComparingLong(q->learningEntry(data,q).optLong("due")));
        due.addAll(fresh);return due;
    }
    private int todayCount(){
        String day=new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
        return day.equals(prefs.getString(learningKey()+"-day",""))?prefs.getInt(learningKey()+"-today",0):0;
    }
    private int dailyGoal(){return Math.max(10,Math.min(80,prefs.getInt(learningKey()+"-goal",40)));}
    private void smartLearning(){
        shell("Smart Learning · SSIAP "+level);
        JSONObject data=learningData();int[] counts=new int[4];int due=0,favorites=0;long now=System.currentTimeMillis();
        long total=0,correct=0;
        for(Question q:bank)if(q.level==level){
            JSONObject a=learningEntry(data,q);int state=statusOf(a);counts[state]++;
            if(a!=null){if(a.optBoolean("favorite"))favorites++;if(state!=LearningSchedule.NEW&&a.optLong("due")<=now)due++;
                total+=Math.max(0,a.optInt("attempts"));correct+=Math.max(0,a.optInt("correct"));}
        }
        int n=counts[0]+counts[1]+counts[2]+counts[3];
        panel.addView(text(n+" questions · "+due+" révisions dues",20,accent));
        panel.addView(text("Maîtrisées : "+counts[LearningSchedule.MASTERED],16,0xFF16A34A));
        panel.addView(text("À consolider : "+counts[LearningSchedule.CONSOLIDATE],16,accent));
        panel.addView(text("À retravailler : "+counts[LearningSchedule.RETRY],16,dark?0xFFFCA5A5:0xFFB91C1C));
        panel.addView(text("Jamais évaluées : "+counts[LearningSchedule.NEW],16,muted));
        panel.addView(text("Réussite des réponses évaluées : "+(total==0?"—":String.format(Locale.FRANCE,"%.0f %%",100.0*correct/total)),15,fg));
        panel.addView(text("Objectif quotidien : "+todayCount()+" / "+dailyGoal()+" réponses évaluées",16,accent));
        ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(dailyGoal());bar.setProgress(Math.min(todayCount(),dailyGoal()));tintBar(bar,accent);panel.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
        panel.addView(button("Modifier l’objectif quotidien",()->new AlertDialog.Builder(host).setTitle("Questions par jour").setItems(new String[]{"10","20","40","80"},(d,i)->{prefs.edit().putInt(learningKey()+"-goal",new int[]{10,20,40,80}[i]).apply();smartLearning();}).setNegativeButton("Annuler",null).show()));
        panel.addView(button("Révision du jour",()->{
            int limit=Math.max(0,dailyGoal()-todayCount());
            if(limit==0){toast("Objectif du jour atteint. Les autres modes restent disponibles.");return;}
            ArrayList<Question> list=dailyPool();if(list.isEmpty()){toast("Aucune révision due ni nouvelle question.");return;}
            exam=false;startOrdered(list,limit,false);
        }));
        panel.addView(button("Réviser mes favoris · "+favorites,()->{
            Set<String> ids=favoriteIds();ArrayList<Question> list=pool(null,false);list.removeIf(q->!ids.contains(q.id));exam=false;start(list,40,false);
        }));
        panel.addView(button("Réviser les questions à retravailler",()->{
            JSONObject latest=learningData();ArrayList<Question> list=pool(null,false);list.removeIf(q->statusOf(learningEntry(latest,q))!=LearningSchedule.RETRY);exam=false;start(list,40,false);
        }));
        panel.addView(text("Une erreur : nouvelle révision dans 10 minutes. Réussites successives : 1, 3, 7, 14 puis 30 jours. Maîtrisée après 3 réussites consécutives. Les résultats sont comptabilisés après validation d’une série entière.",13,muted));
        panel.addView(button("Retour aux révisions",this::setup));
    }
    private boolean soundEnabled(){return prefs.getBoolean("answer-sounds",true);}
    private void previewSounds(){
        if(!soundEnabled()){toast("Activez les sons des réponses pour les écouter.");return;}
        new AlertDialog.Builder(host).setTitle("Écouter les sons")
            .setItems(new String[]{"Bonne réponse","Mauvaise réponse"},(d,i)->{
                if(!sounds.play(i==0?AnswerFeedback.Cue.CORRECT:AnswerFeedback.Cue.INCORRECT))
                    toast("Son indisponible : vérifiez le mode silencieux, Ne pas déranger et le volume média.");
            }).setNegativeButton("Annuler",null).show();
    }

    private void setup(){
        session.clear();attempts.clear();boxes.clear();background=false;deadline=0;shell("Révisions SSIAP");
        long n1=0,n2=0;for(Question q:bank)if(q.level==1)n1++;else n2++;
        LinearLayout hero=card();TextView summary=text("SSIAP 1 : "+n1+" questions · SSIAP 2 : "+n2+" questions",16,accent);summary.setTypeface(null,android.graphics.Typeface.BOLD);hero.addView(summary);
        TextView total=text((n1+n2)+" questions corrigées",23,fg);total.setTypeface(null,android.graphics.Typeface.BOLD);hero.addView(total);hero.addView(text("Entraînement · Examen blanc · Révision ciblée",13,muted));addSpaced(panel,hero);
        panel.addView(text("Les corrections proviennent de vos fichiers de formation ; elles ne constituent pas une vérification réglementaire actuelle.",13,muted));
        panel.addView(text(usingPersonal?"Banque personnelle":"Banque intégrée · disponible hors connexion",14,muted));
        if(!bundled.isEmpty()&&usingPersonal)panel.addView(button("Utiliser la banque intégrée",()->chooseBank(false)));
        if(!personal.isEmpty()&&!usingPersonal)panel.addView(button("Utiliser ma banque personnelle",()->chooseBank(true)));
        panel.addView(button(bank.isEmpty()?"Importer la banque QCM":"Importer / remplacer ma banque personnelle",()->{close();chooseImport.run();}));
        if(bank.isEmpty()){panel.addView(text("Téléchargez banque-qcm-ssiap.json, puis sélectionnez-le ici. Le carnet utilise ensuite la banque hors connexion.",15,fg));panel.addView(button("Fermer révisions",this::close));return;}
        section("01 / CHOISIR LE NIVEAU");LinearLayout row=horizontal();equal(row,button("SSIAP 1"+(level==1?" ✓":""),()->{level=1;setup();}));equal(row,button("SSIAP 2"+(level==2?" ✓":""),()->{level=2;setup();}));panel.addView(row);
        section("02 / CONFIGURER LA SÉRIE");TreeSet<String> chapters=new TreeSet<>();for(Question q:bank)if(q.level==level)chapters.add(q.chapter);
        ArrayList<String> choices=new ArrayList<>();choices.add("Tous les chapitres");choices.addAll(chapters);
        Spinner chapter=new Spinner(host);chapter.setContentDescription("Chapitre QCM");chapter.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_spinner_dropdown_item,choices));styleSpinner(chapter);addSpaced(panel,chapter);
        Spinner size=new Spinner(host);size.setContentDescription("Nombre de questions");size.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_spinner_dropdown_item,new String[]{"10 questions","20 questions","40 questions","Toutes les questions"}));size.setSelection(2);styleSpinner(size);addSpaced(panel,size);
        Spinner difficulty=new Spinner(host);difficulty.setContentDescription("Type de difficulté");difficulty.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_spinner_dropdown_item,new String[]{"Toutes les questions","Réponse unique","Réponses multiples","Mes erreurs"}));styleSpinner(difficulty);addSpaced(panel,difficulty);
        CheckBox chrono=check("Chronomètre : 30 secondes par question",timed);panel.addView(chrono);
        CheckBox examen=check("Examen blanc (correction en fin de série)",exam);panel.addView(examen);
        CheckBox pictures=check("Illustrations des questions",prefs.getBoolean("show-pictures",true));
        pictures.setOnCheckedChangeListener((v,enabled)->prefs.edit().putBoolean("show-pictures",enabled).apply());
        panel.addView(pictures);
        panel.addView(text(usingPersonal?"Une scène de formation accompagne les énoncés personnels sans correspondance.":"Images IA hors connexion. Touchez la scène pour l’agrandir. Fiez-vous à l’énoncé pour répondre.",13,muted));
        CheckBox sound=check("Sons des réponses",soundEnabled());panel.addView(sound);
        sound.setOnCheckedChangeListener((v,enabled)->{
            prefs.edit().putBoolean("answer-sounds",enabled).apply();
            if(!enabled)sounds.stop();
        });
        panel.addView(text("Deux sons en correction immédiate. Examen blanc et questions passées restent silencieux.",13,muted));
        panel.addView(button("Écouter les sons",this::previewSounds));
        LinearLayout metrics=card();metrics.addView(text("Toutes banques · Séries terminées : "+prefs.getInt("sessions-"+level,0)+" · Dernière note : "+prefs.getString("last-"+level,"—"),14,fg));
        metrics.addView(text("Questions à revoir : "+pool(null,true).size(),14,muted));addSpaced(panel,metrics);
        if(prefs.contains(draftKey()))panel.addView(button("Reprendre la série sauvegardée",this::resumeDraft));
        panel.addView(button("Commencer la série",()->{
            timed=chrono.isChecked();exam=examen.isChecked();
            ArrayList<Question> list=pool(chapter.getSelectedItemPosition()==0?null:choices.get(chapter.getSelectedItemPosition()),false);
            int mode=difficulty.getSelectedItemPosition();Set<String> errors=missed();
            list.removeIf(q->(mode==1&&q.correct.size()!=1)||(mode==2&&q.correct.size()<2)||(mode==3&&!errors.contains(q.id)));
            int[] lengths={10,20,40,Integer.MAX_VALUE};start(list,lengths[size.getSelectedItemPosition()],false);
        }));
        panel.addView(button("Examen intensif · 4 × 40",()->{
            ArrayList<Question> list=pool(null,false);if(list.size()<160){toast("Au moins 160 questions distinctes du niveau sont nécessaires");return;}
            timed=chrono.isChecked();exam=true;start(list,160,true);
        }));
        section("03 / SUIVI ET RÉVISION");panel.addView(button("Revoir mes erreurs",()->{timed=chrono.isChecked();exam=false;start(pool(null,true),Integer.MAX_VALUE,false);}));
        panel.addView(button("Smart Learning",this::smartLearning));
        panel.addView(button("Historique et progression",this::history));
        panel.addView(button("Statistiques par chapitre",()->{timed=chrono.isChecked();chapterStats();}));
        panel.addView(button("Fermer révisions",this::close));
    }
    private void start(ArrayList<Question> list,int max,boolean intensiveMode){Collections.shuffle(list);startOrdered(list,max,intensiveMode);}
    private void startOrdered(ArrayList<Question> list,int max,boolean intensiveMode){
        if(list.isEmpty()){toast("Aucune question disponible");return;}
        Runnable launch=()->{
            session=new ArrayList<>(list.subList(0,Math.min(max,list.size())));
            attempts.clear();index=0;score=0;intensive=intensiveMode;sessionId=UUID.randomUUID().toString();question();
        };
        if(prefs.contains(draftKey()))new AlertDialog.Builder(host).setTitle("Remplacer la série sauvegardée ?")
            .setNegativeButton("Annuler",null).setPositiveButton("Remplacer",(d,i)->launch.run()).show();
        else launch.run();
    }
    private void scorePanel(boolean reveal){
        int done=attempts.size(),total=session.size();
        ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(1,total));bar.setProgress(done);bar.setContentDescription("Progression de la série");tintBar(bar,accent);panel.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
        panel.addView(text("Progression : "+done+"/"+total+" · "+Math.max(0,total-done)+" restantes",13,muted));
        if(!reveal){panel.addView(text("Examen blanc · score masqué",14,accent));return;}
        int skipped=0;for(Attempt a:attempts)if(a.expired)skipped++;
        TextView scoreView=text("Score : "+score+" / "+done+" · "+grade(score,done),18,accent);scoreView.setTypeface(null,android.graphics.Typeface.BOLD);panel.addView(scoreView);
        panel.addView(text("Bonnes : "+score+" · Erreurs : "+(done-score-skipped)+" · Passées : "+skipped,13,fg));
        if(done>0)panel.addView(text("Réussite : "+String.format(Locale.FRANCE,"%.0f %%",100.0*score/done),13,muted));
    }
    private void question(){question(Collections.emptySet(),30000);}
    private void question(Set<Integer> selected,long ms){
        answered=false;background=false;remaining=ms;deadline=0;boxes.clear();Question q=session.get(index);shell("SSIAP "+level+" · Question "+(index+1)+"/"+session.size());
        if(intensive)panel.addView(text("Examen intensif · Série "+(index/40+1)+"/4 · Question "+(index%40+1)+"/40",16,accent));
        panel.addView(text(q.chapter,14,muted));
        if(timed){clock=new CountdownView(remaining);int height=Math.max(dp(46),(int)Math.ceil(25*host.getResources().getDisplayMetrics().scaledDensity)+dp(22));panel.addView(clock,new LinearLayout.LayoutParams(-1,height));}
        scorePanel(!exam);
        LinearLayout prompt=card();TextView questionText=text(q.text,21,fg);questionText.setTypeface(null,android.graphics.Typeface.BOLD);prompt.addView(questionText);
        if(prefs.getBoolean("show-pictures",true))illustrations.add(prompt,q,index,timed);
        prompt.addView(text("Sélectionnez toutes les réponses exactes.",14,muted));addSpaced(panel,prompt);
        for(int i=0;i<q.options.size();i++){
            CheckBox b=check((i+1)+". "+q.options.get(i),selected.contains(i));b.setContentDescription("Réponse "+(i+1));styleAnswer(b,b.isChecked());boxes.add(b);addSpaced(panel,b);b.setOnCheckedChangeListener((v,c)->{styleAnswer(b,c);saveDraft();});
        }
        CheckBox favorite=check("Question favorite",favoriteIds().contains(q.id));panel.addView(favorite);
        favorite.setOnCheckedChangeListener((v,c)->setFavorite(q,c));
        panel.addView(button("Lire la question",()->speak(q.text+". "+String.join(". ",q.options))));
        panel.addView(button("Valider la réponse",()->submit(false)));
        panel.addView(button("Passer la question",()->submit(true)));
        panel.addView(button("Quitter la série",this::confirmExit));
        if(timed){deadline=SystemClock.elapsedRealtime()+remaining;handler.post(tick);}
        saveDraft();
    }
    private void submit(boolean expired){
        if(answered||session.isEmpty()||index>=session.size())return;
        Set<Integer> chosen=new LinkedHashSet<>();for(int i=0;i<boxes.size();i++)if(boxes.get(i).isChecked())chosen.add(i);
        if(!expired&&chosen.isEmpty()){toast("Sélectionnez au moins une réponse");return;}
        answered=true;handler.removeCallbacks(tick);
        Attempt attempt=new Attempt(session.get(index),chosen,expired);attempts.add(attempt);if(attempt.ok)score++;
        remaining=0;saveDraft();
        if(exam){next();return;}
        correction(attempt);
        if(!background)sounds.play(AnswerFeedback.cue(soundEnabled(),exam,attempt.expired,attempt.ok));
    }
    private void correction(Attempt attempt){
        answered=true;shell(attempt.ok?"Réponse correcte":"Correction");
        TextView banner=text(attempt.ok?"✓ Réponse correcte":attempt.expired?"Temps écoulé ou question passée":"Réponse à revoir",18,attempt.ok?goodColor():errorColor());banner.setTypeface(null,android.graphics.Typeface.BOLD);banner.setPadding(dp(12),dp(8),dp(12),dp(8));styleCard(banner,attempt.ok?(dark?0xFF14352E:0xFFE0F4E9):(dark?0xFF41252A:0xFFFCE5E5),attempt.ok?goodColor():errorColor(),12);addSpaced(panel,banner);
        scorePanel(true);
        explain(attempt,false);
        panel.addView(button("Explication IA locale",()->{Question question=attempt.question;StringBuilder context=new StringBuilder(question.text).append("\nCorrigé fourni : ");for(int i:question.correct)context.append(question.options.get(i)).append(" ; ");context.append("\nSource de la banque : ").append(question.source);host.openTutor("Explique le corrigé fourni, sans modifier les réponses.",context.toString());}));
        panel.addView(button("Question suivante",this::next));
        panel.addView(button("Quitter la série",this::confirmExit));
    }
    private void explain(Attempt attempt,boolean report){
        Question q=attempt.question;
        panel.addView(text(q.text,18,fg));
        if(!q.image.isEmpty()){
            if(report)panel.addView(button("Voir l’illustration",()->illustrations.openFromReport(q)));
            else illustrations.add(panel,q,index,false);
        }
        if(attempt.expired)panel.addView(text("Question passée ou temps écoulé.",14,muted));
        for(int i=0;i<q.options.size();i++){
            boolean correct=q.correct.contains(i),selected=attempt.selected.contains(i);
            String tag=correct?(selected?"✓ Bonne réponse · sélectionnée : ":"✓ Bonne réponse · manquante : "):selected?"✗ Votre réponse · ":"";
            TextView option=text(tag+q.options.get(i),16,correct?goodColor():selected?errorColor():muted);
            option.setPadding(dp(10),dp(8),dp(10),dp(8));styleCard(option,correct?(dark?0xFF14352E:0xFFE0F4E9):selected?(dark?0xFF41252A:0xFFFCE5E5):cardColor(),correct?goodColor():selected?errorColor():lineColor(),10);addSpaced(panel,option);
        }
        int missing=0,wrong=0;for(int i:q.correct)if(!attempt.selected.contains(i))missing++;for(int i:attempt.selected)if(!q.correct.contains(i))wrong++;
        panel.addView(text("Réponses exactes manquantes : "+missing+" · Réponses fausses cochées : "+wrong,14,muted));
        panel.addView(text(attempt.ok?"À retenir : vous avez sélectionné toutes les réponses du corrigé.":missing>0&&wrong>0?"À travailler : distinguez les choix exacts des distracteurs, puis mémorisez les réponses manquantes.":missing>0?"À travailler : retrouvez toutes les réponses exactes, pas seulement une partie.":wrong>0?"À travailler : éliminez les choix absents du corrigé.":"À travailler : relisez la question et comparez vos choix au corrigé.",14,fg));
        panel.addView(text("Correction issue de : "+q.source,12,muted));
    }
    private void next(){if(++index<session.size())question();else results();}
    private void stopSpeech(){if(tts!=null)tts.stop();}
    private void speak(String phrase){
        if(ttsReady){tts.speak(phrase,android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,UUID.randomUUID().toString());return;}
        if(tts!=null){toast("Voix française locale indisponible ou en préparation");return;}
        tts=new android.speech.tts.TextToSpeech(host,status->{
            if(tts==null||status!=android.speech.tts.TextToSpeech.SUCCESS){toast("Synthèse vocale indisponible");return;}
            android.speech.tts.Voice best=null;
            Set<android.speech.tts.Voice> voices=tts.getVoices();
            if(voices!=null)for(android.speech.tts.Voice voice:voices){
                if(!"fr".equals(voice.getLocale().getLanguage())||voice.isNetworkConnectionRequired()||(voice.getFeatures()!=null&&voice.getFeatures().contains("notInstalled")))continue;
                if(best==null||voice.getQuality()>best.getQuality())best=voice;
            }
            if(best==null||tts.setVoice(best)!=android.speech.tts.TextToSpeech.SUCCESS){toast("Installez une voix française hors connexion dans les réglages Android");return;}
            ttsReady=true;if(active()&&!background&&!answered)tts.speak(phrase,android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,UUID.randomUUID().toString());
        });
    }
    private JSONArray historyData(){
        try{return new JSONArray(prefs.getString(historyKey(),"[]"));}catch(Exception e){return new JSONArray();}
    }
    private JSONObject chapterData(){
        try{return new JSONObject(prefs.getString(historyKey()+"-chapters","{}"));}catch(Exception e){return new JSONObject();}
    }
    private String grade(int good,int total){return total==0?"—":String.format(Locale.FRANCE,"%.1f/20",20.0*good/total);}
    private void history(){
        shell("Historique SSIAP "+level);
        JSONArray rows=historyData();panel.addView(text("Examens et entraînements terminés · "+rows.length()+" (100 derniers)",15,muted));
        if(rows.length()==0)panel.addView(text("Aucune série terminée.",16,fg));
        else{
            final int start=Math.max(0,rows.length()-12);
            View chart=new View(host){
                @Override protected void onDraw(android.graphics.Canvas c){
                    super.onDraw(c);android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                    float left=dp(26),right=getWidth()-dp(8),top=dp(12),bottom=getHeight()-dp(22);
                    p.setColor(muted);p.setTextSize(dp(10));p.setStrokeWidth(1);
                    for(int val=0;val<=20;val+=5){float y=bottom-(bottom-top)*val/20f;c.drawLine(left,y,right,y,p);c.drawText(""+val,0,y+dp(3),p);}
                    float px=0,py=0;p.setColor(accent);p.setStrokeWidth(dp(2));
                    int n=rows.length()-start;
                    for(int i=0;i<n;i++){JSONObject a=rows.optJSONObject(start+i);float x=n==1?(left+right)/2:left+(right-left)*i/(n-1f);float y=bottom-(bottom-top)*a.optInt("good")/Math.max(1,a.optInt("total"));if(i>0)c.drawLine(px,py,x,y,p);c.drawCircle(x,y,dp(3),p);px=x;py=y;}
                }
            };chart.setContentDescription("Courbe des notes des douze dernières séries");panel.addView(chart,new LinearLayout.LayoutParams(-1,dp(160)));
        }
        java.text.DateFormat fmt=new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE);
        for(int i=rows.length()-1;i>=0;i--){JSONObject a=rows.optJSONObject(i);if(a==null)continue;panel.addView(text(fmt.format(new Date(a.optLong("date")))+" · "+(a.optBoolean("intensive")?"Intensif":a.optBoolean("exam")?"Examen blanc":"Révision")+" · "+a.optInt("good")+"/"+a.optInt("total")+" · "+grade(a.optInt("good"),a.optInt("total")),15,fg));}
        panel.addView(button("Retour aux révisions",this::setup));
    }
    private void startTargetedRevision(RevisionProgress.Chapter<Question> chapter){
        List<Question> planned=chapter.practice(10);
        if(planned.isEmpty())return;
        exam=false;
        startOrdered(new ArrayList<>(planned),10,false);
    }

    private void chapterStats(){
        shell("Statistiques SSIAP "+level);
        JSONObject stats=chapterData(),learning=learningData();
        long now=System.currentTimeMillis();
        TreeMap<String,RevisionProgress.Chapter<Question>> chapters=new TreeMap<>();
        for(Question q:bank)if(q.level==level){
            JSONObject entry=learningEntry(learning,q);
            long scheduledAt=entry==null?0:entry.optLong("due");
            chapters.computeIfAbsent(q.chapter,RevisionProgress.Chapter::new)
                .add(q,statusOf(entry),scheduledAt,now);
        }
        RevisionProgress.Chapter<Question> recommended=RevisionProgress.recommended(chapters.values());
        if(recommended!=null){
            LinearLayout next=card();
            next.addView(text("Chapitre conseillé : "+recommended.name,18,accent));
            next.addView(text("Les erreurs passent en premier, puis les révisions dues et les questions jamais évaluées.",14,fg));
            next.addView(button("Lancer une révision ciblée · "+Math.min(10,recommended.reviewable())+" question(s)",
                ()->startTargetedRevision(recommended)));
            addSpaced(panel,next);
        }else if(!chapters.isEmpty()){
            panel.addView(text("Aucune révision ciblée nécessaire pour le moment.",15,fg));
        }
        if(chapters.isEmpty())panel.addView(text("Aucune question pour ce niveau dans cette banque.",15,fg));
        for(RevisionProgress.Chapter<Question> chapter:chapters.values()){
            LinearLayout box=card();
            JSONObject attempts=stats.optJSONObject(chapter.name);
            int total=attempts==null?0:attempts.optInt("total"),good=attempts==null?0:attempts.optInt("good");
            box.addView(text(chapter.name+" · "+good+"/"+total+" · "+grade(good,total),15,fg));
            String coverage="Questions évaluées : "+chapter.seen+" / "+chapter.total;
            box.addView(text(coverage,15,fg));
            ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);
            bar.setMax(chapter.total);bar.setProgress(chapter.seen);bar.setContentDescription(coverage);
            tintBar(bar,accent);box.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
            box.addView(text("Maîtrisées : "+chapter.mastered+" · À retravailler : "+chapter.errors,14,fg));
            box.addView(text("Jamais évaluées : "+chapter.unseen()+" · Autres révisions dues : "+chapter.due,13,muted));
            if(chapter.reviewable()>0)box.addView(button("Réviser : "+chapter.name,()->startTargetedRevision(chapter)));
            else box.addView(button("S’entraîner : "+chapter.name,()->{exam=false;start(pool(chapter.name,false),10,false);}));
            addSpaced(panel,box);
        }
        panel.addView(button("Retour aux révisions",this::setup));
    }
    private void recordResult(int total,String grade){
        JSONArray history=historyData();JSONObject stats=chapterData();
        for(int i=0;i<history.length();i++)if(sessionId.equals(history.optJSONObject(i).optString("id"))){prefs.edit().remove(draftKey()).commit();return;}
        try{
            JSONObject row=new JSONObject();row.put("id",sessionId);row.put("date",System.currentTimeMillis());row.put("good",score);row.put("total",total);row.put("exam",exam);row.put("intensive",intensive);
            history.put(row);while(history.length()>100)history.remove(0);
            for(Attempt a:attempts){JSONObject chapter=stats.optJSONObject(a.question.chapter);if(chapter==null){chapter=new JSONObject();stats.put(a.question.chapter,chapter);}
                chapter.put("total",chapter.optInt("total")+1);chapter.put("good",chapter.optInt("good")+(a.ok?1:0));}
            JSONObject learning=learningData();long now=System.currentTimeMillis();
            for(Attempt a:attempts){
                JSONObject entry=learningEntry(learning,a.question);
                if(entry==null){entry=new JSONObject();entry.put("fingerprint",signature(a.question));}
                int streak=LearningSchedule.nextStreak(entry.optInt("streak"),a.ok);
                entry.put("fingerprint",signature(a.question));
                entry.put("attempts",entry.optInt("attempts")+1);entry.put("correct",entry.optInt("correct")+(a.ok?1:0));
                entry.put("streak",streak);entry.put("lastCorrect",a.ok);entry.put("due",LearningSchedule.nextDue(now,streak,a.ok));
                learning.put(a.question.id,entry);
            }
            // Keep only records for the current version of this bank and level.
            Set<String> currentIds=new HashSet<>();for(Question q:bank)if(q.level==level&&learningEntry(learning,q)!=null)currentIds.add(q.id);
            Iterator<String> it=learning.keys();while(it.hasNext())if(!currentIds.contains(it.next()))it.remove();
            String day=new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date(now));
            int today=todayCount()+attempts.size();
            boolean ok=prefs.edit().putString(learningKey(),learning.toString()).putString(learningKey()+"-day",day).putInt(learningKey()+"-today",today)
                .putString(historyKey(),history.toString()).putString(historyKey()+"-chapters",stats.toString())
                .putInt("sessions-"+level,prefs.getInt("sessions-"+level,0)+1).putString("last-"+level,grade).remove(draftKey()).commit();
            if(!ok)toast("Historique non sauvegardé");
        }catch(Exception e){toast("Historique non sauvegardé");}
    }
    private void results(){
        handler.removeCallbacks(tick);
        int total=session.size();
        String grade=String.format(Locale.FRANCE,"%.1f/20",20.0*score/total);
        recordResult(total,grade);
        shell("Résultat SSIAP "+level);
        LinearLayout result=card();TextView gradeView=text("Note : "+grade,32,accent);gradeView.setTypeface(null,android.graphics.Typeface.BOLD);gradeView.setGravity(Gravity.CENTER);result.addView(gradeView);
        TextView correctView=text(score+" / "+total+" bonnes réponses",20,fg);correctView.setGravity(Gravity.CENTER);result.addView(correctView);addSpaced(panel,result);
        scorePanel(true);
        if(intensive)for(int block=0;block<4;block++){int good=0;for(int j=block*40;j<(block+1)*40;j++)if(attempts.get(j).ok)good++;panel.addView(text("Série "+(block+1)+" : "+good+"/40 · "+grade(good,40),16,fg));}
        panel.addView(text("Barème d’entraînement : 1 point uniquement si toutes les réponses exactes sont sélectionnées et aucune réponse fausse. Ce résultat n’est pas une certification officielle.",14,muted));
        ArrayList<Question> review=new ArrayList<>();
        for(Attempt a:attempts)if(!a.ok)review.add(a.question);
        if(!review.isEmpty()){
            panel.addView(button("Refaire les erreurs de cette série · "+review.size(),()->{
                exam=false;timed=false;startOrdered(review,review.size(),false);
            }));
            panel.addView(text("Questions ratées ou passées, sans chronomètre et avec correction immédiate.",13,muted));
        }
        for(Attempt a:attempts)if(!a.ok){panel.addView(text("À revoir · "+a.question.chapter,15,accent));explain(a,true);}
        panel.addView(button("Nouvelle série",this::setup));panel.addView(button("Fermer révisions",this::close));
    }
}
