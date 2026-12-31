package fr.philou.calepinssiap;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.AtomicFile;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;

public class NativeCalepinActivity extends Activity {
    // Keep the same preference file name when the test APK uses an applicationId suffix.
    @Override public android.content.SharedPreferences getPreferences(int mode){
        return getSharedPreferences("NativeCalepinActivity",mode);
    }
    private static final int PICK_JSON=10, SAVE_JSON=11, PICK_PHOTO=12, DICTATE=13, SAVE_PDF=14, CAMERA=15, AUTH=16, SAVE_MULTIPAGE=19, SAVE_AUDIO=20, MIC_PERMISSION=21, PICK_QCM=22, PICK_PDF_ATTACHMENT=23, SAVE_PDF_ATTACHMENT=24, PICK_AI_MODEL=26, SAVE_PLAIN_BACKUP=27, PICK_PLAIN_BACKUP=28;
    private static final int LIMIT=StorageBudget.NOTE_LIMIT;
    private static final String[] CATEGORIES={"Général","Prise de service","Ronde","Anomalie","Intervention","Consigne","Relève","Formation"};
    private static final String[] STATUS={"Note simple","À suivre","En cours","Terminé"};
    private static final String[] STATUS_KEYS={"none","todo","doing","done"};
    private static final String[] VIEWS={"Carnet actif","À suivre","Favoris","Archives"};
    private static final Pattern TASK=Pattern.compile("^\\s*- \\[([ xX])\\]\\s*(.*)$");
    private final ArrayList<JSONObject> notes=new ArrayList<>(),trash=new ArrayList<>();
    private long lastInteraction=0,backgroundSince=0;
    private boolean securityBusy=false,autoLockRequested=false,aiBusy=false;
    private android.speech.tts.TextToSpeech tutorTts;
    private android.app.Dialog oralSpeechDialog;
    private boolean tutorTtsReady=false;
    private android.app.Dialog tutorDialog;
    private final Runnable idleCheck=this::checkIdle;
    private AtomicFile store;
    private boolean encrypted=false,locked=false,authPending=false,initialized=false;
    private Bundle startupState;
    private byte[] pendingPlainBackup;
    private boolean blocked=false,editing=false,dirty=false,building=false;
    private JSONObject current;
    private LinearLayout root,body,list,tasks;
    private EditText title,content,site,tags,search;
    private Spinner category,followup,catFilter;
    private final Button[] noteViews=new Button[VIEWS.length];
    private CheckBox pinned;
    private TextView status,photoCount;
    private String pendingExport;
    private JSONObject pendingPdf;
    private JSONObject pendingPagesNote;
    private int[] pendingPageOrder;
    private String pendingPagesTitle;
    private boolean pendingPagesCaptions;
    private String cameraFile,cameraNoteId,pickerNoteId;
    private String provisionalPhotoDraft;
    private static final int PHOTO_NORMAL=0, PHOTO_SCAN=1, PHOTO_OCR=2;
    private int cameraMode=PHOTO_NORMAL,pickerMode=PHOTO_NORMAL;
    private Button photoGallery,agendaButton,folderButton;
    private boolean ocrBusy=false,transcriptionBusy=false;
    private QcmAcademy academy;
    private java.util.concurrent.atomic.AtomicBoolean transcriptionCancel;
    private Button audioButton,audioPause;
    private LinearLayout recordingBar;
    private TextView audioClock;
    private android.media.MediaRecorder recorder;
    private File audioTemp;
    private long recordingStarted,recordedMillis,recordingLimit=AudioTools.MAX_DURATION;
    private boolean recordingPaused=false;
    private String recordingNoteId,permissionNoteId;
    private JSONObject pendingClip;
    private byte[] pendingAudioExport;
    private byte[] pendingPdfAttachment;
    private String attachmentNoteId;
    private android.media.MediaPlayer audioPlayer;
    private final Runnable audioTick=new Runnable(){public void run(){
        if(recorder==null||audioClock==null)return;
        long duration=audioDuration();
        audioClock.setText((recordingPaused?"Pause · ":"REC · ")+AudioTools.duration(duration)+" / "+AudioTools.duration(recordingLimit));
        if(duration>=recordingLimit){finishRecording();return;}
        handler.postDelayed(this,250);
    }};
    private static final String[] AGENDA_TYPES={"Formation","Examen","Rendez-vous","Service","Personnel","Autre"};
    private String profile="Moi", query="";
    private int viewIndex=0,categoryIndex=0;
    // A view-only session: never add a new note format or a separate notebook.
    private String formationModeId="";
    private boolean formationAwake=false;
    private String noteFolderFilter="";
    private int noteMediaFilter=0,noteSort=0;
    private static final String[] NOTE_MEDIA={"Toutes les notes","Avec PDF","Avec photos","Avec audio","Avec manuscrit","Sans pièce jointe"};
    private static final String[] NOTE_SORT={"Favoris puis modification récente","Modification récente","Titre A à Z","Création ancienne à récente"};
    private boolean dark=false;
    private String themeMode="auto";
    private int bg,fg,muted,accent,surface,outline,signature;
    private static final String[] THEME_LABELS={"Automatique","Clair","Sombre"};
    private static final String[] THEME_KEYS={"auto","light","dark"};
    private final TextWatcher watcher=new TextWatcher(){
        public void beforeTextChanged(CharSequence s,int a,int c,int f){}
        public void onTextChanged(CharSequence s,int a,int b,int c){if(editing&&!building){dirty=true;scheduleSave();}}
        public void afterTextChanged(Editable e){}
    };
    private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable autoSave=()->{if(editing&&dirty)saveCurrent(false);};

    @Override public void onCreate(Bundle state){
        android.content.SharedPreferences prefs=getPreferences(0);
        themeMode=prefs.getString("themeMode",prefs.contains("dark")?(prefs.getBoolean("dark",false)?"dark":"light"):"auto");
        dark="dark".equals(themeMode)||("auto".equals(themeMode)&&(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES);
        setTheme(dark?R.style.CalepinDark:R.style.CalepinLight);
        super.onCreate(state);
        applyPrivacy();
        store=new AtomicFile(new File(getFilesDir(),"calepin-native.json"));
        AudioTools.cleanCache(getCacheDir());
        profile=getPreferences(0).getString("profile","Moi");
        startupState=state;
        if(getPreferences(0).getBoolean("appLock",false)){locked=true;showLocked();return;}
        initializeNotebook();
    }
    private void initializeNotebook(){
        if(initialized)return;initialized=true;locked=false;Bundle state=startupState;startupState=null;
        try{load();}catch(Exception|OutOfMemoryError e){blocked=true;notes.clear();trash.clear();Log.e("CalepinNative","Storage unreadable",e);}
        showHome();
        if(state!=null&&!blocked){
            cameraFile=state.getString("cameraFile");cameraNoteId=state.getString("cameraNoteId");pickerNoteId=state.getString("pickerNoteId");
            cameraMode=state.getInt("cameraMode",PHOTO_NORMAL);pickerMode=state.getInt("pickerMode",PHOTO_NORMAL);
            provisionalPhotoDraft=state.getString("provisionalPhotoDraft");
            String id=state.getString("editorNoteId");
            if(id!=null)for(JSONObject n:notes)if(id.equals(n.optString("id"))){showEditor(copy(n));break;}
        }
        lastInteraction=android.os.SystemClock.elapsedRealtime();autoLockRequested=false;scheduleIdle();
        Log.i("CalepinNative","NATIVE_HOME_SHOWN");
        if(blocked)new AlertDialog.Builder(this).setTitle("Stockage inaccessible").setMessage("Le fichier des notes n’a pas été modifié. Le carnet est en lecture seule afin de préserver les données.").setPositiveButton("OK",null).show();
    }
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private String date(long time){return new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE).format(new Date(time));}
    private void colors(){
        bg=Color.parseColor(dark?"#0B101C":"#F1F5F9");
        fg=Color.parseColor(dark?"#E5EDF8":"#172554");
        muted=Color.parseColor(dark?"#AABCD2":"#475569");
        accent=Color.parseColor(dark?"#67E8F9":"#075985");
        surface=Color.parseColor(dark?"#142032":"#FFFFFF");
        outline=Color.parseColor(dark?"#42566E":"#B6C7D9");
        signature=Color.parseColor(dark?"#D8B4FE":"#6B21A8");
    }
    private android.graphics.drawable.GradientDrawable panel(int fill,int stroke,int radius){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(fill);d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;
    }
    private void sectionStyle(View v){
        v.setBackground(panel(surface,outline,12));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,dp(4),0,dp(4));v.setLayoutParams(p);
    }
    private void themePicker(){
        new AlertDialog.Builder(this).setTitle("Thème de l’application")
            .setSingleChoiceItems(THEME_LABELS,index(THEME_KEYS,themeMode),(d,i)->{
                getPreferences(0).edit().putString("themeMode",THEME_KEYS[i]).apply();
                d.dismiss();recreate();
            }).setNegativeButton("Annuler",null).show();
    }
    private String themeLabel(){return THEME_LABELS[index(THEME_KEYS,themeMode)];}
    private void about(){
        new AlertDialog.Builder(this).setTitle("Calepin SSIAP")
            .setMessage("Cyberpunk SSIAP Intelligence · v"+BuildConfig.VERSION_NAME+"\nby Philou Cyberpunk\n\nCarnet personnel Android natif. Notes hors connexion.\nNe remplace pas la main courante officielle.\nLe chiffrement local est activable dans Sécurité du carnet. Les exports JSON/PDF ordinaires restent non chiffrés.")
            .setPositiveButton("Fermer",null).show();
    }
    private LinearLayout vertical(){LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.VERTICAL);return x;}
    private LinearLayout horizontal(){LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.HORIZONTAL);return x;}
    private TextView label(String value,int size){TextView x=new TextView(this);x.setText(value);x.setTextSize(size);x.setTextColor(fg);x.setPadding(0,dp(5),0,dp(5));return x;}
    private Button button(String value,Runnable action){
        Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setMinHeight(dp(48));b.setTextColor(accent);
        b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(dark?0x3367E8F9:0x22075985),panel(surface,outline,12),null));
        b.setPadding(dp(8),dp(8),dp(8),dp(8));b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(3),0,dp(3));b.setLayoutParams(p);
        return b;
    }
    private void equal(LinearLayout row,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(v,p);}
    private void applySystemBars(View attachedRoot){
        if(attachedRoot!=root||!attachedRoot.isAttachedToWindow())return;
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        if(android.os.Build.VERSION.SDK_INT>=30){
            android.view.WindowInsetsController controller=attachedRoot.getWindowInsetsController();
            if(controller!=null){
                int mask=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(dark?0:mask,mask);
            }
        }else{
            int mask=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            View decor=getWindow().getDecorView();
            decor.setSystemUiVisibility((decor.getSystemUiVisibility()&~mask)|(dark?0:mask));
        }
        attachedRoot.requestApplyInsets();
    }
    private void shell(){
        colors();root=vertical();root.setBackgroundColor(bg);
        // Install the window decor before touching window insets. On Android 35,
        // PhoneWindow.getInsetsController() can throw while decor is still null.
        getWindow().getDecorView();
        if(android.os.Build.VERSION.SDK_INT>=30){
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(i.left,i.top,i.right,i.bottom);return insets;});
        }
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){v.post(()->applySystemBars(v));}
            @Override public void onViewDetachedFromWindow(View v){}
        });
        setContentView(root);
        final View installedRoot=root;
        installedRoot.post(()->applySystemBars(installedRoot));
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        body=vertical();body.setPadding(dp(14),dp(10),dp(14),dp(20));sc.addView(body);
        TextView footer=label("by Philou Cyberpunk",12);footer.setTextColor(signature);footer.setGravity(android.view.Gravity.CENTER);footer.setPadding(dp(8),dp(5),dp(8),dp(5));root.addView(footer);
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private EditText field(String hint,String value,boolean multi){
        EditText e=new EditText(this);e.setTextColor(fg);e.setHintTextColor(muted);e.setHint(hint);e.setContentDescription(hint);
        e.setText(value);e.setTextSize(16);sectionStyle(e);e.setPadding(dp(12),dp(10),dp(12),dp(10));e.setMinHeight(dp(48));
        if(multi){e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);e.setGravity(android.view.Gravity.TOP);e.setMinLines(7);}
        else{e.setSingleLine(true);e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);}
        return e;
    }
    private Spinner spinner(String[] values,int selected,String name){
        Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,values){
            @Override public View getView(int p,View v,android.view.ViewGroup parent){TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(fg);t.setPadding(dp(12),dp(8),dp(12),dp(8));return t;}
            @Override public View getDropDownView(int p,View v,android.view.ViewGroup parent){TextView t=(TextView)super.getDropDownView(p,v,parent);t.setTextColor(fg);t.setBackgroundColor(surface);return t;}
        };s.setAdapter(a);sectionStyle(s);s.setPadding(dp(4),dp(4),dp(4),dp(4));s.setMinimumHeight(dp(48));s.setPopupBackgroundDrawable(panel(surface,outline,8));s.setSelection(Math.max(0,selected));s.setContentDescription(name);return s;
    }
    private void selection(Spinner s,Runnable fn){s.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int i,long id){fn.run();}public void onNothingSelected(AdapterView<?> p){}});}
    private static int index(String[] a,String s){for(int i=0;i<a.length;i++)if(a[i].equals(s))return i;return 0;}
    private void put(JSONObject o,String k,Object v){try{o.put(k,v);}catch(JSONException e){throw new IllegalArgumentException(e);}}
    private JSONObject copy(JSONObject o){try{return new JSONObject(o.toString());}catch(Exception e){throw new IllegalArgumentException(e);}}
    private JSONArray array(){JSONArray data=new JSONArray(notes);for(JSONObject n:trash)data.put(n);return data;}
    private long heapLimit(){return Runtime.getRuntime().maxMemory();}
    private int notebookQuota(){return StorageBudget.quota(heapLimit());}
    private byte[] read(InputStream in)throws IOException{return readBounded(in,notebookQuota()+65536);}
    private byte[] readBounded(InputStream in,int max)throws IOException{
        if(in==null)throw new IOException("No stream");try(InputStream src=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n,total=0;while((n=src.read(buf))!=-1){total+=n;if(total>max)throw new IOException("Trop volumineux pour la mémoire disponible");out.write(buf,0,n);}return out.toByteArray();
        }
    }
    private void load()throws Exception{
        if(!store.getBaseFile().exists()&&!new File(store.getBaseFile().getPath()+".bak").exists()){if(getPreferences(0).getBoolean("encrypted",false))throw new IOException("Carnet chiffré manquant");return;}
        byte[] stored=read(store.openRead());
        encrypted=SecureCodec.startsWith(stored,SecureCodec.LOCAL_MAGIC);
        if(!encrypted&&getPreferences(0).getBoolean("encrypted",false))throw new IOException("Format chiffré attendu");
        byte[] bytes=encrypted?DeviceVault.decrypt(stored):stored;
        JSONArray a=new JSONArray(new String(bytes,StandardCharsets.UTF_8));
        if(encrypted)getPreferences(0).edit().putBoolean("encrypted",true).apply();
        for(int i=0;i<a.length();i++){JSONObject n=a.getJSONObject(i);if(!n.has("id")||n.optJSONArray("images")==null)throw new JSONException("Note invalide");if(n.optLong("deletedAt",0)>0)trash.add(n);else notes.add(n);}
    }
    private boolean persist(){
        if(blocked){toast("Stockage en lecture seule");return false;}
        FileOutputStream out=null;
        try{byte[] bytes=array().toString().getBytes(StandardCharsets.UTF_8);if(!StorageBudget.canWrite(bytes.length,storageUsed(),getFilesDir().getUsableSpace(),heapLimit()))throw new IOException("Quota ou espace disque insuffisant");
            if(encrypted)bytes=DeviceVault.encrypt(bytes);
            out=store.startWrite();out.write(bytes);store.finishWrite(out);return true;
        }catch(Exception|OutOfMemoryError e){if(out!=null)store.failWrite(out);Log.e("CalepinNative","Échec de la persistance du carnet",e);toast("Enregistrement impossible : espace ou mémoire insuffisants");return false;}
    }
    private boolean replaceNote(JSONObject n){
        int i=-1;for(int j=0;j<notes.size();j++)if(notes.get(j).optString("id").equals(n.optString("id"))){i=j;break;}
        JSONObject old=i>=0?notes.set(i,n):null;if(i<0)notes.add(n);
        if(persist())return true;
        if(i>=0)notes.set(i,old);else notes.remove(notes.size()-1);return false;
    }
    private JSONObject blank(){
        JSONObject n=new JSONObject();long now=System.currentTimeMillis();
        put(n,"id",UUID.randomUUID().toString());put(n,"title","");put(n,"content","");put(n,"site","");put(n,"tags","");put(n,"category","Général");put(n,"followup","none");put(n,"pinned",false);put(n,"archived",false);put(n,"images",new JSONArray());put(n,"photoMeta",new JSONArray());put(n,"ink",new JSONArray());put(n,"audio",new JSONArray());put(n,"pdfAttachments",new JSONArray());put(n,"author",profile);put(n,"createdAt",now);put(n,"updatedAt",now);return n;
    }
    private final Runnable refreshNotes=()->{if(!editing&&!locked&&list!=null&&list.isAttachedToWindow())renderList();};
    private void showHome(){
        formationModeId="";formationAwake=false;
        handler.removeCallbacks(refreshNotes);
        editing=false;dirty=false;handler.removeCallbacks(autoSave);shell();
        LinearLayout hero=vertical();
        android.graphics.drawable.GradientDrawable heroBg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{dark?0xFF192D46:0xFFE1F3FA,dark?0xFF162036:0xFFF1EAFB});
        heroBg.setCornerRadius(dp(18));heroBg.setStroke(dp(1),outline);hero.setBackground(heroBg);
        hero.setPadding(dp(14),dp(8),dp(14),dp(8));
        TextView heading=label("Calepin SSIAP",27);heading.setTextColor(accent);heading.setTypeface(null,android.graphics.Typeface.BOLD);hero.addView(heading);
        TextView edition=label("CYBERPUNK SSIAP INTELLIGENCE · v"+BuildConfig.VERSION_NAME,11);edition.setTextColor(signature);edition.setLetterSpacing(0.045f);hero.addView(edition);
        TextView profileLine=label("Carnet de poche · "+profile,14);profileLine.setTextColor(muted);hero.addView(profileLine);
        body.addView(hero);
        if(getPreferences(0).getBoolean("backupReminder",false)&&System.currentTimeMillis()-getPreferences(0).getLong("lastPlainBackup",0)>=7L*86400000L)body.addView(button("Rappel : sauvegarde conseillée",this::backupPro));
        LinearLayout actions=horizontal();equal(actions,button("+ Nouvelle note",()->{if(!blocked)showEditor(blank());else toast("Stockage indisponible");}));equal(actions,button("Menu",this::menu));body.addView(actions);
        LinearLayout notebook=horizontal();
        equal(notebook,button("Note rapide",this::startQuickNote));
        equal(notebook,button("Accéder aux notes",()->jumpHome("04 / CARNET PERSONNEL")));
        body.addView(notebook);
        JSONObject recent=latestActiveNote();
        if(recent!=null&&!blocked){
            String name=recent.optString("title").trim();
            Button resume=button("Reprendre la dernière note\n"+(name.isEmpty()?"Note sans titre":name),()->showEditor(copy(recent)));
            resume.setMaxLines(2);resume.setEllipsize(android.text.TextUtils.TruncateAt.END);body.addView(resume);
        }
        addDocumentShortcuts();
        LinearLayout cockpit=horizontal();equal(cockpit,button("Cockpit Professional",this::openProfessional));equal(cockpit,button("Recherche globale",this::openProfessionalSearch));body.addView(cockpit);
        LinearLayout options=horizontal();equal(options,button("Thème : "+themeLabel(),this::themePicker));equal(options,button("Simulateur SSI",this::openSsiPanel));body.addView(options);
        addHomeMetrics();
        homeSection("01 / RESSOURCES ET FORMATION");
        body.addView(button("Formation sûreté · Agent de sécurité",this::openAps));
        body.addView(button("Formation SST · Secourisme du travail",this::openSst));
        body.addView(button("Programme officiel SSIAP 1",this::openSsiapOneProgram));
        body.addView(button("Fiches mémo SSIAP 1",this::openSsiapOneMemos));
        body.addView(button("Fiches mémo SSIAP 2",()->openMemos(2)));
        body.addView(button("Smart Learning Expert",this::openSmartLearning));
        body.addView(button("Programme officiel SSIAP 2",this::openSsiapTwoProgram));
        body.addView(button("Convention collective – IDCC 1351",this::openCollectiveAgreement));
        LinearLayout resources=horizontal();
        equal(resources,button("Aide-mémoire juridique",this::legalGuide));
        equal(resources,button("Mes formations",this::formationGuide));body.addView(resources);
        LinearLayout professional=horizontal();equal(professional,button("Rapports et modèles",this::reportGuide));equal(professional,button("Sécurité du carnet",this::securityMenu));body.addView(professional);
        LinearLayout study=horizontal();equal(study,button("Révisions SSIAP 1 / SSIAP 2",this::openAcademy));equal(study,button("Encyclopédie SSIAP",this::openLibrary));body.addView(study);
        body.addView(button("Réglementation Expert",this::showSsiapRegulations));
        homeSection("02 / SIMULATIONS ET EXAMENS");
        body.addView(button("Simulateur PC sécurité incendie",this::openPcSimulator));
        body.addView(button("Terrain Academy — cas pratiques",this::openTerrainAcademy));
        body.addView(button("SSI Pro QCM",this::openSsiQcm));
        body.addView(button("Examen SSIAP Expert",this::openExpertExam));
        body.addView(button("SSIAP 2 — Oral Academy",this::openOralAcademy));
        homeSection("03 / ACTIVITÉ PROFESSIONNELLE");
        body.addView(button("Assistant SSIAP Intelligence",()->openTutor("","")));
        homeSection("04 / CARNET PERSONNEL");
        TextView section=label("Mes notes",19);section.setTextColor(accent);body.addView(section);
        search=field("Rechercher une note",query,false);body.addView(search);
        for(int row=0;row<VIEWS.length;row+=2){
            LinearLayout shortcuts=horizontal();
            for(int i=row;i<Math.min(row+2,VIEWS.length);i++){
                final int view=i;
                noteViews[i]=button(VIEWS[i],()->{
                    viewIndex=view;hideKeyboard();renderList();
                });
                equal(shortcuts,noteViews[i]);
            }
            body.addView(shortcuts);
        }
        LinearLayout filters=horizontal();
        equal(filters,button("Filtres et dossiers du Calepin",this::showNotebookFilters));
        equal(filters,button("Réinitialiser la recherche",()->{
            noteFolderFilter="";noteMediaFilter=0;noteSort=0;viewIndex=0;categoryIndex=0;
            search.setText("");catFilter.setSelection(0);hideKeyboard();renderList();
        }));
        body.addView(filters);
        String[] cs=new String[CATEGORIES.length+1];cs[0]="Toutes les catégories";System.arraycopy(CATEGORIES,0,cs,1,CATEGORIES.length);
        catFilter=spinner(cs,categoryIndex,"Filtrer par catégorie");body.addView(catFilter);
        status=label("",14);status.setTextColor(muted);sectionStyle(status);status.setPadding(dp(12),dp(10),dp(12),dp(10));body.addView(status);list=vertical();body.addView(list);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){query=s.toString();handler.removeCallbacks(refreshNotes);handler.postDelayed(refreshNotes,160);}public void afterTextChanged(Editable e){}});
        LinearLayout create=horizontal();
        equal(create,button("Créer une note dans le Calepin",()->{if(!blocked)showEditor(blank());else toast("Stockage indisponible");}));
        equal(create,button("Formation sur site — prise de notes",this::startFormationNote));
        body.addView(create,body.indexOfChild(list));
        selection(catFilter,()->{
            categoryIndex=Math.max(0,catFilter.getSelectedItemPosition());renderList();
        });
        renderList();
        styleHomeActions();
        addHomeNavigation();
        body.setFocusableInTouchMode(true);body.requestFocus();
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
    }
    private JSONObject latestActiveNote(){
        JSONObject latest=null;
        for(JSONObject n:notes){
            if(n.optBoolean("archived"))continue;
            if(latest==null||n.optLong("updatedAt")>latest.optLong("updatedAt"))latest=n;
        }
        return latest;
    }
    private void homeSection(String title){
        TextView t=label(title,13);
        t.setTextColor(signature);t.setTypeface(null,android.graphics.Typeface.BOLD);t.setLetterSpacing(0.045f);
        t.setPadding(dp(10),dp(10),dp(10),dp(8));t.setBackground(panel(dark?0xFF1C273B:0xFFE8EDF7,outline,10));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(12),0,dp(5));t.setLayoutParams(lp);
        t.setTag("home-section:"+title);body.addView(t);
    }
    private LinearLayout homeMetric(int number,String caption){
        LinearLayout box=vertical();box.setBackground(panel(surface,outline,12));box.setPadding(dp(5),dp(7),dp(5),dp(7));
        TextView value=label(Integer.toString(number),23);value.setGravity(android.view.Gravity.CENTER);value.setTextColor(accent);value.setTypeface(null,android.graphics.Typeface.BOLD);box.addView(value);
        TextView name=label(caption,12);name.setGravity(android.view.Gravity.CENTER);name.setTextColor(muted);box.addView(name);
        return box;
    }
    private void addHomeMetrics(){
        LinearLayout metrics=horizontal();
        equal(metrics,homeMetric(SsiapLibrary.SHEETS.length,"Fiches techniques"));
        equal(metrics,homeMetric(TerrainAcademy.DATA.length,"Cas pratiques"));
        equal(metrics,homeMetric(SsiapDiagrams.TITLES.length,"Schémas SSIAP"));
        body.addView(metrics);
    }
    private void styleHomeButton(Button b,boolean primary,boolean fullWidth){
        b.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));
        b.setTextColor(primary?Color.WHITE:fg);
        int fill=primary?(dark?0xFF155E75:0xFF075985):surface;
        b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(dark?0x4467E8F9:0x33075985),panel(fill,primary?accent:outline,14),null));
        if(fullWidth){b.setGravity(android.view.Gravity.START|android.view.Gravity.CENTER_VERTICAL);b.setPadding(dp(16),dp(9),dp(12),dp(9));}
    }
    private void styleHomeActions(){
        // Only the home action buttons are styled, not note cards or quiz choices.
        for(int i=0;i<body.getChildCount();i++){
            View child=body.getChildAt(i);
            if(child==search)break;
            if(child instanceof Button){Button b=(Button)child;styleHomeButton(b,false,true);}
            else if(child instanceof LinearLayout){
                LinearLayout row=(LinearLayout)child;
                if(row.getOrientation()!=LinearLayout.HORIZONTAL)continue;
                for(int j=0;j<row.getChildCount();j++)if(row.getChildAt(j) instanceof Button){
                    Button b=(Button)row.getChildAt(j);
                    String name=b.getText().toString();
                    styleHomeButton(b,name.equals("+ Nouvelle note")||name.equals("Note rapide")||name.equals("Recherche globale"),false);
                }
            }
        }
    }
    private void jumpHome(String section){
        if(editing||locked||!(body.getParent() instanceof ScrollView))return;
        ScrollView scroll=(ScrollView)body.getParent();
        hideKeyboard();
        if(section.isEmpty()){scroll.scrollTo(0,0);return;}
        View anchor=body.findViewWithTag("home-section:"+section);
        if(anchor==null)return;
        android.graphics.Rect bounds=new android.graphics.Rect(0,0,anchor.getWidth(),anchor.getHeight());
        body.offsetDescendantRectToMyCoords(anchor,bounds);
        scroll.scrollTo(0,Math.max(0,bounds.top-dp(5)));
    }
    private void addHomeNavigation(){
        LinearLayout nav=horizontal();nav.setPadding(dp(3),dp(2),dp(3),dp(2));nav.setBackgroundColor(surface);
        String[] names={"Accueil","Cours","Examens","Outils","Notes"};
        String[] sections={"","01 / RESSOURCES ET FORMATION","02 / SIMULATIONS ET EXAMENS","03 / ACTIVITÉ PROFESSIONNELLE","04 / CARNET PERSONNEL"};
        for(int i=0;i<names.length;i++){
            final String destination=sections[i];Button b=button(names[i],()->jumpHome(destination));
            b.setTextSize(12);b.setMinWidth(0);b.setMinimumWidth(0);b.setMaxLines(2);
            b.setPadding(dp(2),dp(3),dp(2),dp(3));b.setTextColor(accent);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);nav.addView(b,lp);
        }
        root.addView(nav,root.getChildCount()-1,new LinearLayout.LayoutParams(-1,-2));
    }
    private LinearLayout professionalPanel(){
        LinearLayout p=vertical();p.setBackground(panel(surface,outline,14));p.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(5),0,dp(5));p.setLayoutParams(lp);return p;
    }
    private void professionalHeading(LinearLayout p,String text){
        TextView t=label(text,16);t.setTextColor(accent);t.setTypeface(null,android.graphics.Typeface.BOLD);p.addView(t);
    }
    private void professionalLink(LinearLayout p,android.app.Dialog d,String text,Runnable target){
        p.addView(button(text,()->{if(!roundAvailable())return;d.dismiss();target.run();}));
    }
    private int professionalHistory(String store,String key){
        try{return new JSONArray(getSharedPreferences(store,MODE_PRIVATE).getString(key,"[]")).length();}catch(Exception e){return 0;}
    }
    private String professionalLastExam(int level){
        try{JSONArray a=new JSONArray(getSharedPreferences("ssiap-expert-exam",MODE_PRIVATE).getString("history-"+level,"[]"));JSONObject row=a.optJSONObject(a.length()-1);return row==null?"—":row.optString("grade","—");}catch(Exception e){return "—";}
    }
    private void openProfessional(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"CYBERPUNK SSIAP PROFESSIONAL");
        layout.addView(label("Cockpit Professional · v"+BuildConfig.VERSION_NAME,14));
        layout.addView(button("Fermer cockpit",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        LinearLayout p=professionalPanel();professionalHeading(p,"FORMATION · progression locale");
        p.addView(label(SsiapLibrary.SHEETS.length+" fiches techniques · "+SsiapRegulations.ENTRIES.length+" références réglementaires",15));
        android.content.SharedPreferences q=getSharedPreferences("qcm-academy",MODE_PRIVATE);
        for(int level=1;level<=2;level++){
            p.addView(label("SSIAP "+level+" · QCM : "+q.getInt("sessions-"+level,0)+" série(s) · dernière note "+q.getString("last-"+level,"—"),15));
            p.addView(label("Écrit Expert "+level+" : "+professionalLastExam(level)+" · "+professionalHistory("ssiap-expert-exam","history-"+level)+" résultat(s)",14));
        }
        int evaluated=0,good=0;android.content.SharedPreferences reg=getSharedPreferences("ssiap-regulation",MODE_PRIVATE);
        for(SsiapRegulations.Entry entry:SsiapRegulations.ENTRIES){int v=reg.getInt("answer-"+entry.code,0);if(v!=0)evaluated++;if(v==1)good++;}
        p.addView(label("Réglementation : "+evaluated+"/"+SsiapRegulations.ENTRIES.length+" évaluées · "+good+" correctes",15));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(SsiapRegulations.ENTRIES.length);bar.setProgress(evaluated);bar.setContentDescription("Progression réglementation");p.addView(bar);
        professionalLink(p,d,"Formation sûreté · Agent de sécurité",this::openAps);
        professionalLink(p,d,"Formation SST · Secourisme du travail",this::openSst);
        professionalLink(p,d,"Examen SSIAP Expert",this::openExpertExam);professionalLink(p,d,"Révisions SSIAP 1 / SSIAP 2",this::openAcademy);
        professionalLink(p,d,"Programme officiel SSIAP 1",this::openSsiapOneProgram);professionalLink(p,d,"Programme officiel SSIAP 2",this::openSsiapTwoProgram);professionalLink(p,d,"Recherche globale",this::openProfessionalSearch);professionalLink(p,d,"Convention collective – IDCC 1351",this::openCollectiveAgreement);professionalLink(p,d,"Questions convention collective",this::openCollectiveQuestions);a.addView(p);
        p=professionalPanel();professionalHeading(p,"SIMULATIONS · entraînements enregistrés");
        p.addView(label("PC : "+professionalHistory("ssiap-pc","history")+" · SSI : "+professionalHistory("ssiap-ssi-simulator","history")+" · Oral QCM : "+professionalHistory("ssiap-oral-qcm","history"),15));
        professionalLink(p,d,"SSIAP 2 — Oral Academy",this::openOralAcademy);professionalLink(p,d,"Simulateur SSI",this::openSsiPanel);professionalLink(p,d,"Simulateur PC sécurité incendie",this::openPcSimulator);professionalLink(p,d,"SSI Pro QCM",this::openSsiQcm);a.addView(p);
        p=professionalPanel();professionalHeading(p,"TERRAIN · carnet personnel");
        int active=0,follow=0;for(JSONObject n:notes)if(!n.optBoolean("archived")){active++;if(Arrays.asList("todo","doing").contains(n.optString("followup")))follow++;}
        p.addView(label(active+" note(s) actives · "+follow+" à suivre",15));
        professionalLink(p,d,"Calepin — Mes notes",()->jumpHome("04 / CARNET PERSONNEL"));a.addView(p);
        p=professionalPanel();professionalHeading(p,"SÉCURITÉ · sauvegardes");
        long last=getPreferences(0).getLong("lastPlainBackup",0);
        p.addView(label("Dernière sauvegarde JSON : "+(last>0?date(last):"Aucune"),15));
        p.addView(label("Chiffrement local du carnet : "+(encrypted?"actif":"non activé")+" · Les préférences des modules restent distinctes.",14));
        professionalLink(p,d,"Backup Pro",this::backupPro);professionalLink(p,d,"Sécurité du carnet",this::securityMenu);a.addView(p);
        layout.addView(label("by Philou Cyberpunk · résultats d’entraînement indicatifs",12));d.setContentView(layout);d.show();
        if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);if(privacyEnabled())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void collectiveSource(String url){
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("Navigateur indisponible");}
    }
    private android.content.SharedPreferences collectiveBookmarks(){return getSharedPreferences("ccn-bookmarks",MODE_PRIVATE);}
    private LinearLayout collectivePage(){
        LinearLayout layout=vertical();
        layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        if(android.os.Build.VERSION.SDK_INT>=30){
            layout.setOnApplyWindowInsetsListener((v,insets)->{
                android.graphics.Insets edges=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(dp(12)+edges.left,dp(6)+edges.top,dp(12)+edges.right,dp(6)+edges.bottom);
                return insets;
            });
        }
        return layout;
    }
    private void showCollectiveEntry(CollectiveAgreement.Entry entry){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=collectivePage();
        professionalHeading(layout,entry.title);layout.addView(button("Fermer la fiche convention",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        a.addView(label(entry.theme+" · "+entry.code,14));
        CheckBox saved=new CheckBox(this);saved.setText("Favori convention");saved.setTextColor(fg);
        saved.setChecked(collectiveBookmarks().getBoolean(entry.title,false));
        saved.setOnCheckedChangeListener((v,on)->{
            android.content.SharedPreferences.Editor edit=collectiveBookmarks().edit();
            if(on)edit.putBoolean(entry.title,true);else edit.remove(entry.title);
            edit.apply();
        });
        a.addView(saved);
        TextView summary=label(entry.summary,17);summary.setTextIsSelectable(true);a.addView(summary);
        a.addView(label(CollectiveAgreement.CHECKED,13));a.addView(label(CollectiveAgreement.NOTICE,13));
        a.addView(button("Consulter la source officielle",()->collectiveSource(entry.url)));
        a.addView(button("Convention intégrale sur Légifrance",()->collectiveSource(CollectiveAgreement.OFFICIAL)));
        d.setContentView(layout);d.show();if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);if(privacyEnabled())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void finishCollectiveDialog(android.app.Dialog d,LinearLayout layout){
        layout.setFocusableInTouchMode(true);layout.requestFocus();d.setContentView(layout);d.show();
        if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);d.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);if(privacyEnabled())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private EditText collectiveNumber(LinearLayout a,String name,String value){
        a.addView(label(name,14));EditText e=field(name,value,false);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);a.addView(e);return e;
    }
    private String collectiveMoney(java.math.BigDecimal n){return java.text.NumberFormat.getCurrencyInstance(Locale.FRANCE).format(n);}
    private java.math.BigDecimal collectiveValue(EditText e,String max){return CollectivePay.value(e.getText().toString(),new java.math.BigDecimal(max));}
    private Button collectiveTime(int[] times,int i,String name){
        Button b=button("",()->{});
        Runnable show=()->b.setText(name+" · "+CollectivePay.Shift.duration(times[i]));
        show.run();
        b.setOnClickListener(v->new android.app.TimePickerDialog(this,(picker,h,m)->{
            times[i]=60*h+m;show.run();
        },times[i]/60,times[i]%60,true).show());
        return b;
    }
    private void openCollectiveShift(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=collectivePage();
        professionalHeading(layout,"Ma vacation · Nuit et dimanche");
        layout.addView(button("Fermer la vacation",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout box=vertical();scroll.addView(box);
        box.addView(label("Une plage continue de travail effectif. Si la fin précède le début, elle tombe le lendemain. En cas de coupure, comptez chaque plage séparément. Hors changement d’heure.",15));
        box.addView(label("Jour de début",14));
        Spinner day=spinner(new String[]{"Lundi","Mardi","Mercredi","Jeudi","Vendredi","Samedi","Dimanche"},5,"Jour de départ");
        box.addView(day);
        int[] times={20*60,8*60};
        LinearLayout period=horizontal();
        equal(period,collectiveTime(times,0,"Début"));equal(period,collectiveTime(times,1,"Fin"));box.addView(period);
        String[] jobs=new String[CollectivePay.ROWS.length];
        for(int i=0;i<jobs.length;i++)jobs[i]=CollectivePay.ROWS[i].label();
        box.addView(label("Grille du 1er janvier 2026 · Régime général hors aéroportuaire",14));
        Spinner job=spinner(jobs,2,"Coefficient de la vacation");box.addView(job);
        LinearLayout output=vertical();
        Runnable run=()->{
            output.removeAllViews();
            try{
                CollectivePay.Shift s=new CollectivePay.Shift(Math.max(0,day.getSelectedItemPosition()),times[0],times[1]);
                java.math.BigDecimal min=CollectivePay.ROWS[Math.max(0,job.getSelectedItemPosition())].amount(2026);
                java.math.BigDecimal night=s.premium(min,s.night),sun=s.premium(min,s.sunday);
                professionalHeading(output,"Durée · "+CollectivePay.Shift.duration(s.worked)+(times[1]<times[0]?" · Fin le lendemain":""));
                output.addView(label("Nuit · "+CollectivePay.Shift.duration(s.night)+" · "+collectiveMoney(night),16));
                output.addView(label("Dimanche · "+CollectivePay.Shift.duration(s.sunday)+" · "+collectiveMoney(sun),16));
                output.addView(label("Dont "+CollectivePay.Shift.duration(s.both)+" en commun",15));
                professionalHeading(output,"Majorations estimées · "+collectiveMoney(night.add(sun)));
                if(s.worked>720)output.addView(label("Plus de 12 h saisies. Vérifiez la durée effective, les pauses et les limites applicables.",15));
                output.addView(label("Chaque ligne représente 10 % du minimum horaire ("+collectiveMoney(min)+" / 151,67 h) pour les heures concernées. Les heures communes ouvrent deux calculs distincts. Base, jours fériés, heures supplémentaires et paniers exclus. Vérifiez vos accords.",14));
            }catch(IllegalArgumentException e){output.addView(label(e.getMessage(),16));}
        };
        box.addView(output);
        selection(day,run);selection(job,run);run.run();
        for(int i=0;i<period.getChildCount();i++)((Button)period.getChildAt(i)).addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){run.run();}
            public void afterTextChanged(Editable s){}
        });
        box.addView(button("Source · Travail du dimanche",()->collectiveSource(CollectiveAgreement.SUNDAY)));
        box.addView(button("Source · Travail de nuit",()->collectiveSource(CollectiveAgreement.NIGHT)));
        box.addView(button("Grille 2026 sur Légifrance",()->collectiveSource(CollectivePay.SOURCE)));
        finishCollectiveDialog(d,layout);
    }
    private void openCollectivePay(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=collectivePage();
        professionalHeading(layout,"Grilles et simulateur de rémunération");
        layout.addView(button("Fermer simulateur de paie",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        a.addView(label(CollectivePay.NOTICE,14));
        a.addView(label("Année de la grille publiée",14));Spinner year=spinner(new String[]{"2026","2025"},0,"Année de la grille");a.addView(year);
        String[] jobs=new String[CollectivePay.ROWS.length];for(int i=0;i<jobs.length;i++)jobs[i]=CollectivePay.ROWS[i].label();
        a.addView(label("Catégorie et coefficient",14));Spinner job=spinner(jobs,2,"Coefficient conventionnel");a.addView(job);
        TextView minimum=label("",17);a.addView(minimum);
        Runnable update=()->{int y=year.getSelectedItemPosition()==0?2026:2025;CollectivePay.Row row=CollectivePay.ROWS[Math.max(0,job.getSelectedItemPosition())];minimum.setText("Minimum de grille : "+collectiveMoney(row.amount(y))+" brut / 151,67 h");};
        selection(year,update);selection(job,update);update.run();
        a.addView(button("Afficher les 25 coefficients",()->{
            int y=year.getSelectedItemPosition()==0?2026:2025;StringBuilder grid=new StringBuilder("Grille au 01/01/"+y+" · 151,67 h\n\n");
            for(CollectivePay.Row row:CollectivePay.ROWS)grid.append(row.label()).append(" : ").append(collectiveMoney(row.amount(y))).append("\n");
            new AlertDialog.Builder(this).setTitle("Grille conventionnelle "+y).setMessage(grid.toString()).setPositiveButton("Fermer",null).setNeutralButton("Source officielle",(x,w)->collectiveSource(CollectivePay.SOURCE)).show();
        }));
        a.addView(button("Source de la grille",()->collectiveSource(CollectivePay.SOURCE)));
        a.addView(label("Simulation temps plein, hors sûreté aéroportuaire. Saisissez les heures déjà reconnues comme majorables. Un champ salaire vide utilise la grille, pas un salaire garanti aujourd’hui.",14));
        EditText base=collectiveNumber(a,"Salaire de base brut mensuel (vide = grille)","");
        a.addView(label("Taux d’ancienneté applicable à confirmer",14));final int[] rates={0,2,5,8,10,12};Spinner senior=spinner(new String[]{"0 %","2 %","5 %","8 %","10 %","12 %"},0,"Taux ancienneté");a.addView(senior);
        EditText night=collectiveNumber(a,"Heures de nuit éligibles (21 h – 6 h)","0");
        EditText sunday=collectiveNumber(a,"Heures du dimanche éligibles (0 h – 24 h)","0");
        a.addView(label("Incluez les heures communes dans chacune des deux lignes. Saisissez les fractions en décimal, par exemple 7,50 pour 7 h 30.",14));
        EditText extra=collectiveNumber(a,"Heures supplémentaires déjà décomptées","0");
        EditText rate=collectiveNumber(a,"Majoration de ces heures en % (à vérifier)","25");
        EditText other=collectiveNumber(a,"Autres primes brutes saisies (hors nuit et dimanche)","0");
        EditText meals=collectiveNumber(a,"Nombre de paniers éligibles (annexe IV)","0");
        TextView result=label("Renseignez vos hypothèses puis calculez.",16);result.setTextIsSelectable(true);
        a.addView(button("Calculer la simulation",()->{
            try{
                int y=year.getSelectedItemPosition()==0?2026:2025;CollectivePay.Row row=CollectivePay.ROWS[Math.max(0,job.getSelectedItemPosition())];
                java.math.BigDecimal b=base.getText().toString().trim().isEmpty()?row.amount(y):collectiveValue(base,"50000");
                CollectivePay.Result v=CollectivePay.calculate(row,y,b,rates[Math.max(0,senior.getSelectedItemPosition())],collectiveValue(night,"250"),collectiveValue(sunday,"120"),collectiveValue(extra,"150"),collectiveValue(rate,"100"),collectiveValue(other,"50000"),collectiveValue(meals,"31"));
                result.setText("Estimation brute : "+collectiveMoney(v.gross)+"\nBase : "+collectiveMoney(v.base)+"\nAncienneté : "+collectiveMoney(v.seniority)+"\nNuit (10 % du minimum horaire) : "+collectiveMoney(v.night)+"\nDimanche (10 % du minimum horaire) : "+collectiveMoney(v.sunday)+"\nHeures supplémentaires (base mensuelle / 151,67 + taux saisi) : "+collectiveMoney(v.extra)+"\nAutres primes brutes : "+collectiveMoney(v.other)+"\nPaniers séparés du brut simulé : "+collectiveMoney(v.meal)+"\n"+(b.compareTo(row.amount(y))<0?"Attention : base saisie inférieure à la grille sélectionnée.\n":"")+"Le résultat n’est pas une fiche de paie ; assiette, cumul, repos et cotisations à vérifier.");
                hideKeyboard();
            }catch(Exception e){result.setText("Saisie invalide : vérifiez les nombres, le taux et la catégorie (pas de prime d’ancienneté conventionnelle pour les cadres).");}
        }));
        a.addView(result);finishCollectiveDialog(d,layout);
    }
    private void openCollectiveLeave(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=collectivePage();
        professionalHeading(layout,"Estimation des congés payés");layout.addView(button("Fermer calcul congés",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        a.addView(label("Estimation en jours ouvrables pour une période de référence de 12 mois. Saisir les mois équivalents déjà reconnus comme travail effectif (y compris les assimilations applicables), sans les compter deux fois. Pas de calcul de report ni de congés supplémentaires.",14));
        EditText work=collectiveNumber(a,"Mois équivalents de travail effectif","12"),ill=collectiveNumber(a,"Mois de maladie non professionnelle","0"),taken=collectiveNumber(a,"Jours ouvrables déjà pris sur cette période","0");
        TextView result=label("",17);result.setTextIsSelectable(true);
        a.addView(button("Calculer les congés",()->{try{
            java.math.BigDecimal w=collectiveValue(work,"12"),m=collectiveValue(ill,"12"),t=collectiveValue(taken,"365");
            java.math.BigDecimal balance=CollectivePay.leave(w,m,t);
            result.setText("Solde estimé : "+balance.stripTrailingZeros().toPlainString()+" jour(s) ouvrable(s)\nAcquisition calculée : "+balance.add(t).stripTrailingZeros().toPlainString()+" jour(s)\nVérifier les périodes assimilées, l’arrondi de fin de période, les reports et le bulletin de paie.");hideKeyboard();
        }catch(Exception e){result.setText("Saisie invalide : les deux périodes ne doivent pas dépasser 12 mois au total.");}}));
        a.addView(result);
        professionalHeading(a,"Solde N-1 du bulletin");
        a.addView(label("Utilisez une seule unité, jours ouvrables ou ouvrés. Le solde indiqué sur la paie tient déjà compte des jours imputés. Ne les retirez pas une deuxième fois.",14));
        EditText initial=collectiveNumber(a,"Solde N-1 encore disponible",""),planned=collectiveNumber(a,"Jours N-1 prévus et non déduits","0");
        TextView remainder=label("",16);remainder.setTextIsSelectable(true);
        a.addView(button("Vérifier mon solde N-1",()->{
            try{
                java.math.BigDecimal left=CollectivePay.outstanding(collectiveValue(initial,"365"),collectiveValue(planned,"365"));
                remainder.setText((left.signum()<0?"Dépassement du solde N-1 · ":"Reste à planifier sur N-1 · ")+left.abs().stripTrailingZeros().toPlainString()+" jour(s)\nVérifiez la date limite et la validation des demandes avec votre employeur.");
                hideKeyboard();
            }catch(IllegalArgumentException error){remainder.setText("Renseignez deux nombres positifs ou nuls, en jours.");}
        }));
        a.addView(remainder);
        a.addView(button("Source officielle — congés payés",()->collectiveSource(CollectiveAgreement.LEAVE)));finishCollectiveDialog(d,layout);
    }
    private android.app.Dialog collectiveQuestionDialog,collectiveLibraryDialog;
    private void openCollectiveQuestions(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        collectiveQuestionDialog=d;
        d.setOnDismissListener(x->{if(collectiveQuestionDialog==d)collectiveQuestionDialog=null;if(tutorTts!=null)tutorTts.stop();});
        LinearLayout layout=collectivePage();
        professionalHeading(layout,"Assistant convention collective · IDCC 1351");
        layout.addView(label("Recherche documentaire sans IA · reformulation IA locale facultative · aucune question envoyée sur Internet",13));
        layout.addView(button("Fermer les questions",d::dismiss));
        EditText input=field("Votre question sur la convention","",false);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(350)});layout.addView(input);
        ScrollView scroll=new ScrollView(this);LinearLayout area=vertical();scroll.addView(area);
        final String[] last={""};TextView answer=label("",16);answer.setTextIsSelectable(true);
        Runnable ask=()->{
            if(!roundAvailable())return;
            String value=input.getText().toString().trim();if(value.isEmpty()){toast("Saisissez une question");return;}hideKeyboard();
            CollectiveQuestionEngine.Result result=CollectiveQuestionEngine.answer(value);
            last[0]=CollectiveQuestionEngine.document(result);
            area.removeAllViews();scroll.scrollTo(0,0);
            professionalHeading(area,"Réponse documentaire");
            answer.setText(last[0]);area.addView(answer);
            for(CollectiveAgreement.Entry e:result.entries)area.addView(button("Source : "+e.title,()->collectiveSource(e.url)));
            area.addView(button("Consulter la convention sur Légifrance",()->collectiveSource(CollectiveAgreement.OFFICIAL)));
            area.addView(button("Code du travail numérique — IDCC 1351",()->collectiveSource(CollectiveAgreement.GUIDE)));
            area.addView(button("Copier la réponse et ses références",()->{
                android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Réponse IDCC 1351",last[0]));toast("Réponse copiée");}
            }));
            area.addView(button("Lire la réponse",()->speakTutor(last[0])));
            if(!result.entries.isEmpty())area.addView(button("Explication IA locale (facultative)",()->{
                if(!roundAvailable())return;
                if(aiBusy){toast("Traitement IA en cours");return;}
                if(!aiCompatible()||!aiModel().isFile()){toast("Modèle IA compatible non installé");return;}
                StringBuilder context=new StringBuilder();for(int i=0;i<Math.min(3,result.entries.size());i++){CollectiveAgreement.Entry e=result.entries.get(i);context.append(e.code).append(" : ").append(e.summary).append("\n");}
                String prompt="Reformule brièvement en français les extraits documentaires fournis. N’ajoute aucun chiffre, droit, article ou conclusion non présent dans les extraits. Indique les éléments manquants. Ce texte est explicatif, pas un avis juridique.\nQuestion : "+value+"\nExtraits :\n"+SsiapTutor.clip(context.toString(),1800);
                TextView generated=label("Explication IA en cours · texte non vérifié",15);generated.setTextIsSelectable(true);area.addView(generated);
                aiBusy=true;String mode=aiMode(),name=aiName();File model=aiModel();
                new Thread(()->{
                    String response;
                    try{response=SsiapLocalEngine.answer(getApplicationContext(),model,prompt,mode,name).getText();}
                    catch(Exception|LinkageError|OutOfMemoryError e){response="IA indisponible. Les fiches documentaires restent consultables.";}
                    final String output=response;runOnUiThread(()->{aiBusy=false;if(!roundAvailable()||!d.isShowing()||!generated.isAttachedToWindow())return;generated.setText("Explication générée localement — non vérifiée, consultez les sources ci-dessus.\n\n"+output);});
                },"ccn-local-explanation").start();
            }));

            area.addView(button("Conserver cette réponse dans mes notes",()->{String report="Question : "+value+"\n\n"+last[0];new AlertDialog.Builder(this).setTitle("Conserver volontairement ?").setMessage("La question et la réponse seront copiées dans une note du carnet, selon ses réglages de stockage. Évitez les informations personnelles inutiles.").setNegativeButton("Annuler",null).setPositiveButton("Créer la note",(x,w)->{d.dismiss();if(collectiveLibraryDialog!=null)collectiveLibraryDialog.dismiss();roundNote("Question IDCC 1351","Formation",report);}).show();}));
        };
        layout.addView(button("Rechercher la réponse",ask));
        layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        professionalHeading(area,"Exemples de questions");
        for(String q:new String[]{"Quel est le coefficient d’un SSIAP 2 ?","Je travaille le dimanche de nuit, les primes se cumulent-elles ?","Combien de paniers pour une vacation de 12h ?","Comment poser mes CP N-1 ?","Que prévoit l’article 7.07 ?","Quelle prime d’étalement pour mes congés ?","Comment calculer la prime d’ancienneté ?","Quelles sont les règles du travail de nuit ?","Ai-je droit à une prime de panier ?","Quels sont mes droits aux congés payés ?","Quelles sont les règles des heures supplémentaires ?","Mon employeur peut-il modifier mon planning ?","Que se passe-t-il si mon prestataire change ?","Puis-je travailler douze heures ?"}){
            area.addView(button(q,()->{input.setText(q);ask.run();}));
        }
        area.addView(label(CollectiveAgreement.NOTICE,13));
        layout.setFocusableInTouchMode(true);layout.requestFocus();d.setContentView(layout);d.show();
        if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);d.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);if(privacyEnabled())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void openCollectiveAgreement(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        collectiveLibraryDialog=d;
        LinearLayout layout=collectivePage();
        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);
        TextView name=label("Convention collective\nIDCC 1351",17);
        name.setTextColor(accent);header.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(button("Fermer convention",d::dismiss),new LinearLayout.LayoutParams(0,-2,0.8f));
        layout.addView(header,new LinearLayout.LayoutParams(-1,-2));
        EditText search=field("Rechercher dans la convention","",false);
        search.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(250)});
        layout.addView(search);
        LinearLayout options=horizontal();
        Spinner filter=spinner(CollectiveAgreement.THEMES,0,"Thème convention");
        options.addView(filter,new LinearLayout.LayoutParams(0,-2,1));
        CheckBox only=new CheckBox(this);only.setText("Favoris");only.setTextColor(fg);
        options.addView(only,new LinearLayout.LayoutParams(-2,-2));layout.addView(options,new LinearLayout.LayoutParams(-1,-2));
        TextView count=label("",14);layout.addView(count);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout list=vertical();scroll.addView(list);
        LinearLayout dashboard=vertical();list.addView(dashboard);
        dashboard.addView(button("Poser une question sur la convention",this::openCollectiveQuestions));
        dashboard.addView(button("Ma vacation · Nuit et dimanche",this::openCollectiveShift));
        LinearLayout tools=horizontal();equal(tools,button("Grilles et simulateur",this::openCollectivePay));equal(tools,button("Calcul congés",this::openCollectiveLeave));dashboard.addView(tools);
        professionalHeading(dashboard,"Questions fréquentes");
        for(String[] pair:new String[][]{{"Planning","Congés N-1"},{"Panier 12 h","Jour férié"},{"Fractionnement","Ancienneté"}}){
            LinearLayout row=horizontal();
            for(String topic:pair)equal(row,button(topic,()->search.setText(topic)));
            dashboard.addView(row);
        }
        LinearLayout entries=vertical();list.addView(entries);
        list.addView(button("Convention intégrale sur Légifrance",()->collectiveSource(CollectiveAgreement.OFFICIAL)));
        list.addView(button("Code du travail numérique",()->collectiveSource(CollectiveAgreement.GUIDE)));
        list.addView(label("Brochure 3196 · "+CollectiveAgreement.CHECKED,13));list.addView(label(CollectiveAgreement.NOTICE,13));
        Runnable refresh=()->{
            entries.removeAllViews();int found=0;
            String q=search.getText().toString().trim();
            int theme=Math.max(0,filter.getSelectedItemPosition());
            boolean defaults=q.isEmpty()&&theme==0&&!only.isChecked();
            dashboard.setVisibility(defaults?View.VISIBLE:View.GONE);
            if(!defaults)entries.addView(button("Tous les repères",()->{
                search.setText("");filter.setSelection(0);only.setChecked(false);hideKeyboard();
            }));
            for(CollectiveAgreement.Entry e:CollectiveQuestionEngine.search(q,theme)){
                boolean saved=collectiveBookmarks().getBoolean(e.title,false);
                if(only.isChecked()&&!saved)continue;
                found++;
                entries.addView(button(e.title+"\n"+(saved?"★  ":"")+e.code,()->{hideKeyboard();showCollectiveEntry(e);}));
            }
            count.setText(found+" repère(s) · hors connexion");
            if(found==0)entries.addView(label(only.isChecked()?"Aucun favori pour ces critères. Ouvrez une fiche et cochez « Favori convention ».":"Aucune fiche trouvée. Essayez un mot comme « panier » ou un article comme « 7.07 ».",15));
        };
        Runnable reset=()->{refresh.run();scroll.scrollTo(0,0);};
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){reset.run();}public void afterTextChanged(Editable e){}});
        only.setOnCheckedChangeListener((v,checked)->reset.run());
        android.content.SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->refresh.run();
        collectiveBookmarks().registerOnSharedPreferenceChangeListener(listener);
        d.setOnDismissListener(x->{
            collectiveBookmarks().unregisterOnSharedPreferenceChangeListener(listener);
            if(collectiveLibraryDialog==d)collectiveLibraryDialog=null;
        });
        selection(filter,reset);refresh.run();finishCollectiveDialog(d,layout);
    }
    private android.content.SharedPreferences programPrefs(){return getSharedPreferences("ssiap-library",MODE_PRIVATE);}
    private SsiapOneProgram.Lesson[] programLessons(int level){return level==1?SsiapOneProgram.LESSONS:SsiapTwoProgram.LESSONS;}
    private String[] programParts(int level){return level==1?SsiapOneProgram.PARTS:SsiapTwoProgram.PARTS;}
    private String programKey(int level,SsiapOneProgram.Lesson l){return (level==1?"done-":"done2-")+l.id();}
    private int programDone(int level,int part){int n=0;for(SsiapOneProgram.Lesson l:programLessons(level))if((part==0||part==l.part)&&programPrefs().getBoolean(programKey(level,l),false))n++;return n;}
    private int programCount(int level,int part){return level==1?SsiapOneProgram.count(part):SsiapTwoProgram.count(part);}
    private int programMinutes(int level,int part){return level==1?SsiapOneProgram.minutes(part):SsiapTwoProgram.minutes(part);}
    private String programTime(int m){return (m/60)+" h"+(m%60==0?"":" "+m%60);}
    private String programSource(int level){return level==1?SsiapOneProgram.SOURCE:SsiapTwoProgram.SOURCE;}
    private String programNotice(int level){return level==1?SsiapOneProgram.NOTICE:"Support de révision SSIAP 2. Les 70 h sont celles du référentiel, hors examen et déplacement. Les applications pratiques et pédagogiques réelles restent obligatoires ; les scores ne certifient pas l’aptitude.";}
    private void openSsiapOneProgram(){openProgram(1);}
    private void openSsiapTwoProgram(){openProgram(2);}
    private void openProgram(int level){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Programme officiel SSIAP "+level);
        layout.addView(label("Annexe "+(level==1?"II":"III")+" · arrêté du 2 mai 2005 · "+(level==1?"67 heures · 24 séquences":"70 heures · 16 séquences"),15));
        layout.addView(button("Fermer le programme SSIAP "+level,d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        final Runnable[] refreshRef={null};
        Runnable refresh=()->{
            a.removeAllViews();int done=programDone(level,0),total=programCount(level,0);a.addView(label("Progression personnelle : "+done+"/"+total+" séquences révisées",17));
            ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(total);bar.setProgress(done);a.addView(bar);
            a.addView(label(level==1?"24 séquences · 72 sous-chapitres · 72 questions corrigées":"16 séquences · 16 questions corrigées · accès Oral Academy et simulateurs",15));
            a.addView(label("Chaque séquence propose une illustration générée par IA. Touchez l’image pour l’agrandir. Les détails peuvent différer du matériel réel.",14));
            a.addView(label(programNotice(level),13));
            for(int i=1;i<=programParts(level).length;i++){final int part=i;a.addView(button("Partie "+part+" — "+programParts(level)[part-1]+"\n"+programTime(programMinutes(level,part))+" · "+programDone(level,part)+"/"+programCount(level,part)+" révisées",()->openProgramPart(level,part,()->{if(d.isShowing())refreshRef[0].run();})));}
            a.addView(button("Examen SSIAP Expert",()->{d.dismiss();openExpertExam();}));
            a.addView(button("QCM SSIAP",()->{d.dismiss();openAcademy();}));
            if(level==2)a.addView(button("SSIAP 2 — Oral Academy",()->{d.dismiss();openOralAcademy();}));
            a.addView(button("Consulter l’annexe "+(level==1?"II":"III")+" officielle",()->collectiveSource(programSource(level))));
        };refreshRef[0]=refresh;
        d.setOnShowListener(x->refresh.run());refresh.run();finishCollectiveDialog(d,layout);
    }
    private void openProgramPart(int level,int part,Runnable after){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Partie "+part+" — "+programParts(level)[part-1]);layout.addView(button("Fermer la partie",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        final Runnable[] render={null};
        render[0]=()->{a.removeAllViews();a.addView(label(programTime(programMinutes(level,part))+" · "+programDone(level,part)+"/"+programCount(level,part)+" révisées",16));for(SsiapOneProgram.Lesson l:programLessons(level))if(l.part==part)a.addView(button(l.id()+" — "+l.title+"\n"+l.duration()+" · "+(programPrefs().getBoolean(programKey(level,l),false)?"Révisée":"À réviser"),()->showProgramLesson(level,l,render[0])));};
        render[0].run();d.setOnDismissListener(x->after.run());finishCollectiveDialog(d,layout);
    }
    private void showSsiapOneLesson(SsiapOneProgram.Lesson lesson,Runnable after){showProgramLesson(1,lesson,after);}
    private void addCourseImage(LinearLayout page,int level,SsiapOneProgram.Lesson lesson){
        CourseImage image=CourseImage.forLesson(level,lesson);
        if(image==null)return;
        Bitmap bitmap;
        try(InputStream input=getAssets().open(image.asset)){
            bitmap=BitmapFactory.decodeStream(input);
        }catch(IOException e){
            Log.w("CalepinNative","Illustration indisponible : "+image.asset,e);
            return;
        }
        if(bitmap==null)return;
        LinearLayout card=professionalPanel();
        TextView tag=label("ILLUSTRATION IA  ·  SSIAP "+level+"  /  "+lesson.id(),12);
        tag.setTextColor(accent);
        card.addView(tag);
        ImageView preview=new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setMaxHeight(dp(265));
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setImageBitmap(bitmap);
        preview.setContentDescription("Agrandir l’illustration de la séquence "+lesson.id());
        Runnable open=()->showIllustration(bitmap,image.caption,lesson.title);
        preview.setOnClickListener(v->open.run());
        card.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        card.addView(label(image.caption,15));
        card.addView(button("Agrandir l’image",open));
        page.addView(card);
    }

    android.app.Dialog showIllustration(Bitmap bitmap,String description,String title){
        if(!roundAvailable())return null;
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();
        layout.setBackgroundColor(bg);
        layout.setPadding(dp(10),dp(6),dp(10),dp(6));
        LinearLayout nav=horizontal();
        TextView header=label(title,16);
        header.setMaxLines(2);
        header.setEllipsize(android.text.TextUtils.TruncateAt.END);
        equal(nav,header);
        equal(nav,button("Fermer l’image",dialog::dismiss));
        layout.addView(nav);
        PhotoTools.ZoomView zoom=new PhotoTools.ZoomView(this,bitmap);
        zoom.setContentDescription("Illustration agrandie · "+title);
        layout.addView(zoom,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout controls=horizontal();
        equal(controls,button("− Zoom",()->zoom.changeZoom(.7f)));
        equal(controls,button("Recentrer",zoom::reset));
        equal(controls,button("+ Zoom",()->zoom.changeZoom(1.4f)));
        layout.addView(controls);
        ScrollView notes=new ScrollView(this);
        TextView caption=label(description+"\nIllustration générée par IA. Les détails et marquages peuvent différer du matériel réel.",14);
        notes.addView(caption);
        layout.addView(notes,new LinearLayout.LayoutParams(-1,dp(getResources().getConfiguration().screenHeightDp<480?52:112)));
        // La vignette du cours utilise toujours ce bitmap après fermeture.
        dialog.setOnDismissListener(d->zoom.release());
        finishCollectiveDialog(dialog,layout);
        return dialog;
    }

    private void showProgramLesson(int level,SsiapOneProgram.Lesson lesson,Runnable after){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,lesson.id()+" — "+lesson.title);
        layout.addView(label("Durée du référentiel : "+lesson.duration(),14));
        layout.addView(button("Fermer le cours",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        professionalHeading(a,"Objectif");a.addView(label(lesson.objective,16));
        addCourseImage(a,level,lesson);
        professionalHeading(a,"Cours de révision");TextView course=label(lesson.course,16);course.setTextIsSelectable(true);a.addView(course);
        a.addView(button("Fiche mémo de la séquence",()->showMemo(level,lesson)));
        if(level==1){a.addView(button("Cours détaillé — 3 sous-chapitres",()->showSsiapOneDetails(lesson)));a.addView(button("Révision complémentaire — 2 questions",()->showSsiapOneExtraQuiz(lesson)));}
        professionalHeading(a,"Application pédagogique");a.addView(label(lesson.practice,15));
        professionalHeading(a,"Question de mémorisation");a.addView(label(lesson.question,16));
        TextView feedback=label("",15);String[] options=lesson.options();java.util.List<String> choices=new ArrayList<>(Arrays.asList(options));Collections.shuffle(choices);
        for(String choice:choices)a.addView(button(choice,()->{boolean correct=choice.equals(lesson.correct);feedback.setText((correct?"Bonne réponse. ":"À revoir. Réponse : "+lesson.correct+". ")+lesson.explanation);}));
        a.addView(feedback);String key=programKey(level,lesson);
        TextView state=label(programPrefs().getBoolean(key,false)?"Séquence révisée":"Séquence à réviser",14);a.addView(state);
        a.addView(button("Marquer la séquence comme révisée",()->{if(programPrefs().edit().putBoolean(key,true).commit()){state.setText("Séquence révisée");toast("Progression enregistrée");after.run();}else toast("Progression non enregistrée");}));
        a.addView(button("Remettre cette séquence à réviser",()->{if(programPrefs().edit().remove(key).commit()){state.setText("Séquence à réviser");after.run();}}));
        if((level==1&&lesson.part==3&&lesson.sequence==5)||(level==2&&lesson.part==2))a.addView(button("SSI Pro QCM",this::openSsiQcm));
        if(level==2&&lesson.part==4)a.addView(button("Simulateur PC sécurité incendie",this::openPcSimulator));
        if(level==2&&lesson.part==1&&lesson.sequence==3)a.addView(button("SSIAP 2 — Oral Academy",this::openOralAcademy));
        if(level==1&&(lesson.part<=3))a.addView(button("50 schémas SSIAP",this::showSsiapDiagrams));
        a.addView(button("Référentiel officiel — annexe "+(level==1?"II":"III"),()->collectiveSource(programSource(level))));
        a.addView(label(programNotice(level),13));
        d.setOnDismissListener(x->after.run());finishCollectiveDialog(d,layout);
    }
    private void openSsiapOneMemos(){openMemos(1);}
    private SsiapOneMemos.Memo memo(int level,String id){return level==1?SsiapOneMemos.forId(id):SsiapTwoMemos.forId(id);}
    private String favoriteMemoKey(int level,String id){return "memo-fav-"+level+"-"+id;}
    private void openMemos(int level){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Fiches mémo SSIAP "+level);
        layout.addView(label(level==1?"24 fiches · 5 parties · Révision rapide":"16 fiches · 4 parties · Révision rapide",15));
        layout.addView(button("Fermer les fiches mémo",d::dismiss));
        EditText search=field("Rechercher une fiche mémo","",false);layout.addView(search);
        CheckBox favorites=new CheckBox(this);favorites.setText("Favoris uniquement");favorites.setTextColor(fg);layout.addView(favorites);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        Runnable refresh=()->{
            a.removeAllViews();String q=ProfessionalSearch.normalize(search.getText().toString());
            int found=0,part=0;
            for(SsiapOneProgram.Lesson l:programLessons(level)){
                SsiapOneMemos.Memo m=memo(level,l.id());
                if(favorites.isChecked()&&!programPrefs().getBoolean(favoriteMemoKey(level,l.id()),false))continue;
                String text=ProfessionalSearch.normalize(l.id()+" "+l.title+" "+String.join(" ",m.points)+" "+m.trap+" "+m.recall);
                if(!q.isEmpty()&&ProfessionalSearch.rank(ProfessionalSearch.normalize(l.title),text,q)<0)continue;
                if(part!=l.part){part=l.part;professionalHeading(a,"Partie "+part+" — "+programParts(level)[part-1]);}
                a.addView(button(l.id()+" — "+l.title,()->showMemo(level,l)));found++;
            }
            if(found==0)a.addView(label("Aucune fiche correspondante.",15));
        };
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});
        favorites.setOnCheckedChangeListener((v,checked)->refresh.run());
        refresh.run();finishCollectiveDialog(d,layout);
    }
    private void showSsiapOneMemo(SsiapOneProgram.Lesson lesson){showMemo(1,lesson);}
    private void showMemo(int level,SsiapOneProgram.Lesson lesson){
        if(!roundAvailable())return;
        SsiapOneMemos.Memo m=memo(level,lesson.id());
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Mémo "+lesson.id()+" — "+lesson.title);layout.addView(button("Fermer la fiche mémo",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        a.addView(label("Partie "+lesson.part+" · "+lesson.duration()+" au référentiel",14));
        addCourseImage(a,level,lesson);
        professionalHeading(a,"À retenir");
        StringBuilder report=new StringBuilder("Mémo "+lesson.id()+" — "+lesson.title+"\n\nÀ retenir\n");
        for(String point:m.points){TextView t=label("• "+point,16);t.setTextIsSelectable(true);a.addView(t);report.append("• ").append(point).append("\n");}
        professionalHeading(a,"Piège à éviter");a.addView(label(m.trap,16));professionalHeading(a,"Rappel examen");a.addView(label(m.recall,16));
        report.append("\nPiège à éviter\n").append(m.trap).append("\n\nRappel examen\n").append(m.recall).append("\n\n").append(programSource(level));
        a.addView(button("Copier la fiche mémo",()->{
            android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            if(cb!=null){cb.setPrimaryClip(android.content.ClipData.newPlainText("Mémo SSIAP "+level,report.toString()));toast("Fiche copiée");}
        }));
        CheckBox favorite=new CheckBox(this);favorite.setTextColor(fg);favorite.setText("Fiche favorite");favorite.setChecked(programPrefs().getBoolean(favoriteMemoKey(level,lesson.id()),false));favorite.setOnCheckedChangeListener((v,checked)->{if(!programPrefs().edit().putBoolean(favoriteMemoKey(level,lesson.id()),checked).commit())toast("Favori non enregistré");});a.addView(favorite);
        a.addView(button("Écouter la fiche mémo",()->{smartSpeechDialog=d;speakTutor(report.toString().split("https://")[0]);}));
        a.addView(button("Imprimer / enregistrer en PDF",()->printSmartMemo("SSIAP "+level+" - "+lesson.title,report.toString())));
        d.setOnDismissListener(x->{if(smartSpeechDialog==d){smartSpeechDialog=null;if(tutorTts!=null)tutorTts.stop();}});
        a.addView(button("Lire le cours complet",()->{d.dismiss();showProgramLesson(level,lesson,()->{});}));
        a.addView(button("Référentiel — source officielle",()->collectiveSource(programSource(level))));
        a.addView(label("Synthèse de mémorisation, non exhaustive. "+programNotice(level),13));
        finishCollectiveDialog(d,layout);
    }
    private android.app.Dialog smartSpeechDialog;
    private void printSmartMemo(String title,String report){
        if(!roundAvailable())return;
        android.print.PrintManager manager=(android.print.PrintManager)getSystemService(PRINT_SERVICE);
        if(manager==null){toast("Impression indisponible");return;}
        android.webkit.WebView view=new android.webkit.WebView(this);
        view.setWebViewClient(new android.webkit.WebViewClient(){
            @Override public void onPageFinished(android.webkit.WebView v,String url){
                if(!roundAvailable()){v.destroy();return;}
                manager.print(title,v.createPrintDocumentAdapter(title),new android.print.PrintAttributes.Builder().setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4).build());
            }
        });
        view.loadDataWithBaseURL(null,"<html><meta charset='UTF-8'><body style='font-family:sans-serif;padding:24px'><h2>Calepin SSIAP — fiche mémo</h2><p style='white-space:pre-wrap'>"+android.text.TextUtils.htmlEncode(report)+"</p></body></html>","text/html","UTF-8",null);
    }
    private int smartDay(){return (int)Math.max(0,Math.min(99970,java.time.LocalDate.now().toEpochDay()));}
    private Map<String,SmartLearning.State> smartStates(java.util.List<SmartLearning.Card> cards){
        Map<String,SmartLearning.State> states=new HashMap<>();
        for(SmartLearning.Card c:cards)try{states.put(c.id,SmartLearning.State.parse(programPrefs().getString("smart-"+c.id,"0|0|0|0")));}catch(Exception e){states.put(c.id,SmartLearning.State.empty());}
        return states;
    }
    private void openSmartLearning(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Smart Learning Expert");
        layout.addView(button("Fermer Smart Learning",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        Runnable refresh=()->{
            a.removeAllViews();a.addView(label(SmartLearning.cards(0).size()+" cartes · "+SmartLearning.cards(1).size()+" SSIAP 1 + "+SmartLearning.cards(2).size()+" SSIAP 2",17));
            for(int level=1;level<=2;level++){final int l=level;java.util.List<SmartLearning.Card> cards=SmartLearning.cards(l);Map<String,SmartLearning.State> states=smartStates(cards);
                int reviewed=0;long attempts=0,known=0;for(SmartLearning.State st:states.values()){if(st.seen>0)reviewed++;attempts+=st.seen;known+=st.known;}
                int due=SmartLearning.due(cards,states,smartDay()).size();
                professionalHeading(a,"SSIAP "+l);a.addView(label(reviewed+"/"+cards.size()+" cartes vues · "+due+" à revoir · "+(attempts==0?"aucune évaluation":Math.round(100.0*known/attempts)+" % de réponses déclarées connues"),15));
                int weak=SmartLearning.weak(cards,states).size();
                ProgressBar coverage=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
                coverage.setMax(cards.size());coverage.setProgress(reviewed);coverage.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));a.addView(coverage,new LinearLayout.LayoutParams(-1,dp(9)));
                a.addView(label(weak+" carte(s) oubliée(s) · "+(cards.size()-reviewed)+" nouvelle(s)",14));
                Button retry=button("Points faibles SSIAP "+l+" — "+weak+" carte(s)",()->{d.dismiss();startSmartSession(l,false,true);});retry.setEnabled(weak>0);a.addView(retry);
                a.addView(button("Réviser SSIAP "+l+" — cartes dues",()->{d.dismiss();startSmartSession(l,false);}));
                a.addView(button("Entraînement chronométré SSIAP "+l,()->{d.dismiss();startSmartSession(l,true);}));
            }
            a.addView(button("Glossaire SSIAP",this::showSmartGlossary));a.addView(button("Fiches mémo SSIAP 1",this::openSsiapOneMemos));a.addView(button("Fiches mémo SSIAP 2",()->openMemos(2)));
            a.addView(button("20 mémos techniques complémentaires",this::showExtraSmartMemos));
            a.addView(button("50 schémas SSIAP",this::showSsiapDiagrams));
            a.addView(label("Révisions espacées : 1, 3, 7, 14, 30 jours. Une carte oubliée redevient prioritaire. Auto-évaluation, pas une note officielle. Le mode chronométré de 10 cartes / 5 minutes ne modifie pas le planning de révision.",14));
        };refresh.run();finishCollectiveDialog(d,layout);
    }
    private void startSmartSession(int level,boolean timed){startSmartSession(level,timed,false);}
    private void startSmartSession(int level,boolean timed,boolean weakOnly){
        if(!roundAvailable())return;
        java.util.List<SmartLearning.Card> cards=SmartLearning.cards(level);
        if(timed)Collections.shuffle(cards);else if(weakOnly)cards=SmartLearning.weak(cards,smartStates(cards));else cards=SmartLearning.due(cards,smartStates(cards),smartDay());
        final java.util.List<SmartLearning.Card> session=new ArrayList<>(cards.subList(0,Math.min(cards.size(),timed?10:20)));
        if(session.isEmpty()){toast(weakOnly?"Aucun point faible enregistré":"Aucune carte due aujourd’hui");openSmartLearning();return;}
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,timed?"Entraînement chronométré":"Cartes de révision SSIAP "+level);
        TextView progress=label("",16);layout.addView(progress);TextView clock=label("",14);if(timed)layout.addView(clock);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(session.size());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));layout.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
        layout.addView(button("Quitter les cartes",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        final int[] pos={0},correct={0};final boolean[] ended={false};final long deadline=android.os.SystemClock.elapsedRealtime()+300000;
        final Runnable[] render={null},tick={null};
        render[0]=()->{
            area.removeAllViews();scroll.scrollTo(0,0);bar.setProgress(pos[0]);
            if(ended[0]||pos[0]>=session.size()){
                ended[0]=true;handler.removeCallbacks(tick[0]);progress.setText("Bilan : "+correct[0]+"/"+session.size()+" cartes déclarées connues");area.addView(label("Cartes évaluées : "+pos[0]+"/"+session.size(),16));area.addView(button("Retour Smart Learning",()->{d.dismiss();openSmartLearning();}));return;
            }
            SmartLearning.Card c=session.get(pos[0]);progress.setText("Carte "+(pos[0]+1)+"/"+session.size());
            LinearLayout questionPanel=professionalPanel();professionalHeading(questionPanel,c.title);questionPanel.addView(label(c.question,19));area.addView(questionPanel);
            Button reveal=button("Afficher la réponse",()->{});area.addView(reveal);
            reveal.setOnClickListener(v->{if(ended[0]||!reveal.isEnabled())return;reveal.setEnabled(false);
                LinearLayout answerPanel=professionalPanel();professionalHeading(answerPanel,"Réponse");answerPanel.addView(label(c.answer,19));answerPanel.addView(label(c.explanation,15));area.addView(answerPanel);
                final int currentIndex=pos[0];for(boolean ok:new boolean[]{true,false})area.addView(button(ok?"Je connais":"À revoir",()->{
                    if(ended[0]||pos[0]!=currentIndex||(timed&&android.os.SystemClock.elapsedRealtime()>=deadline))return;
                    if(!timed){SmartLearning.State st=smartStates(Collections.singletonList(c)).get(c.id);if(!programPrefs().edit().putString("smart-"+c.id,st.rate(ok,smartDay()).encode()).commit()){toast("Résultat non enregistré");return;}}
                    if(ok)correct[0]++;pos[0]++;render[0].run();
                }));
            });
        };
        tick[0]=()->{if(!d.isShowing()||ended[0])return;long remain=Math.max(0,(deadline-android.os.SystemClock.elapsedRealtime()+999)/1000);clock.setText(String.format(Locale.FRANCE,"%02d:%02d restantes",remain/60,remain%60));if(remain==0){ended[0]=true;render[0].run();}else handler.postDelayed(tick[0],1000);};
        d.setOnDismissListener(x->handler.removeCallbacks(tick[0]));render[0].run();finishCollectiveDialog(d,layout);if(timed)tick[0].run();
    }
    private void showSmartGlossary(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Glossaire SSIAP");layout.addView(button("Fermer le glossaire",d::dismiss));
        EditText search=field("Rechercher un sigle ou un terme","",false);layout.addView(search);TextView count=label("",14);layout.addView(count);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        Runnable refresh=()->{a.removeAllViews();String q=ProfessionalSearch.normalize(search.getText().toString());int found=0;for(String[] g:SmartLearning.GLOSSARY)if(ProfessionalSearch.normalize(g[0]+" "+g[1]).contains(q)){professionalHeading(a,g[0]);a.addView(label(g[1],16));found++;}
            count.setText(found+" terme(s) sur "+SmartLearning.GLOSSARY.length);if(found==0)a.addView(label("Aucun terme correspondant.",15));scroll.scrollTo(0,0);};
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});refresh.run();finishCollectiveDialog(d,layout);
    }
    private void showExtraSmartMemos(){
        if(roundAvailable())new TechnicalMemoUi().open();
    }

    private final class TechnicalMemoUi {
        final android.content.SharedPreferences prefs=getSharedPreferences("technical-memos",MODE_PRIVATE);
        final Map<String,Bitmap> previews=new HashMap<>();
        final EditText search=field("Rechercher un mémo technique","",false);
        final LinearLayout list=vertical();
        final ScrollView scroll=new ScrollView(NativeCalepinActivity.this);
        final CheckBox favorites=new CheckBox(NativeCalepinActivity.this);
        int level=0;

        android.app.Dialog dialog(){
            return new android.app.Dialog(NativeCalepinActivity.this,
                dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        }
        void open(){
            android.app.Dialog d=dialog();
            LinearLayout root=collectivePage();
            professionalHeading(root,"Mémos techniques complémentaires");
            root.addView(button("Fermer les mémos techniques",d::dismiss));
            root.addView(label("20 mémos complémentaires · 10 SSIAP 1 + 10 SSIAP 2",14));
            root.addView(search);
            LinearLayout levels=horizontal();
            Button[] tabs=new Button[3];
            for(int i=0;i<3;i++){
                final int selected=i;
                tabs[i]=button(i==0?"Tous":"SSIAP "+i,()->{
                    level=selected;
                    for(int t=0;t<tabs.length;t++)styleHomeButton(tabs[t],t==level,false);
                    refresh(true);
                });
                styleHomeButton(tabs[i],i==0,false);equal(levels,tabs[i]);
            }
            root.addView(levels);
            favorites.setText("Mes mémos favoris");favorites.setTextColor(fg);
            favorites.setOnCheckedChangeListener((v,checked)->refresh(true));root.addView(favorites);
            scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
            search.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int a,int c,int f){}
                public void onTextChanged(CharSequence s,int a,int b,int c){refresh(true);}
                public void afterTextChanged(Editable e){}
            });
            refresh(true);finishCollectiveDialog(d,root);
        }
        boolean favorite(TechnicalMemos.Memo m){return prefs.getBoolean("fav/"+m.sheet.id,false);}
        void refresh(boolean reset){
            int offset=reset?0:scroll.getScrollY();
            list.removeAllViews();
            List<TechnicalMemos.Memo> shown=new ArrayList<>();
            String query=search.getText().toString();
            for(TechnicalMemos.Memo m:TechnicalMemos.ALL){
                if((level==0||m.level==level)&&(!favorites.isChecked()||favorite(m))&&m.matches(query))shown.add(m);
            }
            if(shown.isEmpty()){
                list.addView(label("Aucun mémo correspondant.",16));
                list.addView(button("Effacer la recherche et afficher aussi les non-favoris",()->{favorites.setChecked(false);search.setText("");refresh(true);}));
                return;
            }
            Map<String,?> results=prefs.getAll();
            List<TechnicalMemos.Item> all=TechnicalMemos.questions(shown,results,false);
            List<TechnicalMemos.Item> missed=TechnicalMemos.questions(shown,results,true);
            int good=0;
            for(TechnicalMemos.Item i:all)if(Boolean.TRUE.equals(results.get(i.key)))good++;
            list.addView(label(shown.size()+" mémo(s) · Dernières réponses justes "+good+" / "+all.size(),14));
            ProgressBar bar=new ProgressBar(NativeCalepinActivity.this,null,android.R.attr.progressBarStyleHorizontal);
            bar.setMax(all.size());bar.setProgress(good);list.addView(bar);
            Button quiz=button("QCM des mémos · "+all.size()+" questions",()->quiz(all,()->refresh(false)));
            styleHomeButton(quiz,true,false);list.addView(quiz);
            if(!missed.isEmpty())list.addView(button("Revoir mes erreurs · "+missed.size(),()->quiz(missed,()->refresh(false))));
            for(int i=0;i<shown.size();i++){
                final int pos=i;
                TechnicalMemos.Memo m=shown.get(i);
                int passed=0;
                for(int n=0;n<m.quizzes.length;n++)if(Boolean.TRUE.equals(results.get(new TechnicalMemos.Item(m,n).key)))passed++;
                Button tile=button(m.sheet.title+"\nSSIAP "+m.level+"   ·   "+passed+"/2"+(favorite(m)?"   ★":""),()->detail(shown,pos));
                styleHomeButton(tile,false,true);
                Bitmap small=previews.get(m.asset);
                if(small==null){small=assetImage(m.asset,4);if(small!=null)previews.put(m.asset,small);}
                if(small!=null){
                    android.graphics.drawable.BitmapDrawable icon=new android.graphics.drawable.BitmapDrawable(getResources(),small);
                    icon.setBounds(0,0,dp(88),dp(52));tile.setCompoundDrawablesRelative(icon,null,null,null);tile.setCompoundDrawablePadding(dp(10));
                }
                list.addView(tile);
            }
            list.addView(label("Images IA et situations fictives. Backup Pro inclut les résultats par question et les favoris.",13));
            list.addView(label(SsiapLibrary.NOTICE,13));
            scroll.post(()->scroll.scrollTo(0,offset));
        }
        void scene(LinearLayout page,TechnicalMemos.Memo m,boolean full){
            Bitmap image=assetImage(m.asset,1);
            if(image==null)return;
            ImageView view=new ImageView(NativeCalepinActivity.this);
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);view.setAdjustViewBounds(true);
            view.setMaxHeight(dp(full?240:120));view.setImageBitmap(image);
            view.setContentDescription("Agrandir la scène · "+m.sheet.title);
            Runnable enlarge=()->showIllustration(image,full?m.caption:"Scène de contexte pour le QCM.",m.sheet.title);
            view.setOnClickListener(v->enlarge.run());
            page.addView(view,new LinearLayout.LayoutParams(-1,-2));
            if(full){
                page.addView(label(m.caption,15));
                page.addView(button("Agrandir l’image",enlarge));
            }
        }
        void reveal(LinearLayout area,String title,String action,String body){
            LinearLayout card=professionalPanel();
            professionalHeading(card,title);
            TextView answer=label(body,16);answer.setVisibility(View.GONE);
            Button toggle=button(action,()->{});
            toggle.setOnClickListener(v->{
                boolean open=answer.getVisibility()!=View.VISIBLE;
                answer.setVisibility(open?View.VISIBLE:View.GONE);
                toggle.setText(open?"Masquer la réponse":action);
            });
            card.addView(toggle);card.addView(answer);area.addView(card);
        }
        void detail(List<TechnicalMemos.Memo> shown,int start){
            hideKeyboard();
            android.app.Dialog d=dialog();
            LinearLayout root=collectivePage(),area=vertical();
            root.addView(button("Retour aux mémos",d::dismiss));
            ScrollView sc=new ScrollView(NativeCalepinActivity.this);
            sc.addView(area);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout nav=horizontal();root.addView(nav);
            int[] cursor={start};
            Runnable render=()->{
                area.removeAllViews();nav.removeAllViews();sc.scrollTo(0,0);
                TechnicalMemos.Memo m=shown.get(cursor[0]);
                SsiapLibrary.Sheet s=m.sheet;
                professionalHeading(area,"SSIAP "+m.level+" · Mémo "+(cursor[0]+1)+" / "+shown.size());
                area.addView(label(s.title,22));
                scene(area,m,true);
                CheckBox favorite=new CheckBox(NativeCalepinActivity.this);
                favorite.setText("Mémo favori");favorite.setTextColor(fg);favorite.setChecked(favorite(m));
                favorite.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean("fav/"+s.id,checked).apply());
                area.addView(favorite);
                professionalHeading(area,"Le principe");
                area.addView(label(s.summary,16));area.addView(label(m.principle,16));
                professionalHeading(area,"Méthode");
                area.addView(label(m.method,16));
                LinearLayout trap=professionalPanel();
                professionalHeading(trap,"Piège à éviter");trap.addView(label(m.trap,16));area.addView(trap);
                professionalHeading(area,"Cas pratique");
                reveal(area,m.situation,"Voir le corrigé du cas",m.solution);
                professionalHeading(area,"Rappel à voix haute");
                reveal(area,s.question,"Afficher la réponse — "+s.title,s.answer);
                professionalHeading(area,"À retenir");area.addView(label(s.tip,16));
                area.addView(button("QCM de ce mémo · 2 questions",()->quiz(
                    TechnicalMemos.questions(Collections.singletonList(m),prefs.getAll(),false),()->refresh(false))));
                String sequence=KnowledgeExpert.find(s.id).sequence;
                for(SsiapOneProgram.Lesson lesson:programLessons(m.level))if(lesson.id().equals(sequence)){
                    area.addView(button("Cours associé · "+lesson.title,()->showProgramLesson(m.level,lesson,()->{})));break;
                }
                professionalHeading(area,"Approfondir en ligne");
                area.addView(button(m.source,()->collectiveSource(m.url)));
                if(m.level==1)area.addView(button("Programme SSIAP 1 · Annexe II",()->collectiveSource(SsiapOneProgram.SOURCE)));
                area.addView(label("Illustration générée par IA. Les détails peuvent différer du matériel réel.",13));
                area.addView(label(SsiapLibrary.NOTICE,13));
            };
            Button prev=button("Précédent",()->{}),next=button("Suivant",()->{});
            Runnable show=()->{
                render.run();
                prev.setEnabled(cursor[0]>0);next.setEnabled(cursor[0]+1<shown.size());
                equal(nav,prev);equal(nav,next);
            };
            prev.setOnClickListener(v->{cursor[0]--;show.run();});
            next.setOnClickListener(v->{cursor[0]++;show.run();});
            show.run();d.setOnDismissListener(x->refresh(false));finishCollectiveDialog(d,root);
        }

        void quiz(List<TechnicalMemos.Item> input,Runnable after){
            if(input.isEmpty())return;
            hideKeyboard();
            List<TechnicalMemos.Item> items=new ArrayList<>(input);
            if(items.size()>2)Collections.shuffle(items);
            List<TechnicalMemos.Item> errors=new ArrayList<>();
            android.app.Dialog d=dialog();
            LinearLayout root=collectivePage(),area=vertical();
            root.addView(button("Quitter le QCM mémo",d::dismiss));
            ScrollView sc=new ScrollView(NativeCalepinActivity.this);
            sc.addView(area);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
            class Round {
                int index=0,score=0;
                void draw(){
                    area.removeAllViews();sc.scrollTo(0,0);
                    if(index==items.size()){
                        professionalHeading(area,"Bilan des mémos");
                        area.addView(label(score+" / "+items.size()+" bonnes réponses",20));
                        area.addView(label(String.format(Locale.FRANCE,"Note · %.1f / 20",20.0*score/items.size()),20));
                        if(errors.isEmpty())area.addView(label("Bravo, toutes les réponses sont justes.",16));
                        else{
                            area.addView(button("Rejouer les erreurs · "+errors.size(),()->{
                                items.clear();items.addAll(errors);errors.clear();index=0;score=0;draw();
                            }));
                            for(TechnicalMemos.Item item:errors){
                                LinearLayout card=professionalPanel();
                                professionalHeading(card,item.memo.sheet.title);
                                card.addView(label(item.quiz.prompt,16));
                                card.addView(label(item.quiz.answer+"\n"+item.quiz.why,16));area.addView(card);
                            }
                        }
                        area.addView(button("Terminer",d::dismiss));return;
                    }
                    TechnicalMemos.Item item=items.get(index);
                    TechnicalMemos.Quiz q=item.quiz;
                    professionalHeading(area,"Question "+(index+1)+" / "+items.size());
                    TextView counter=label("SSIAP "+item.memo.level+" · Score "+score+" / "+index,15);
                    area.addView(counter);
                    scene(area,item.memo,false);
                    area.addView(label(q.prompt,19));
                    area.addView(label("Une seule réponse",14));
                    List<String> options=new ArrayList<>(q.options);
                    Collections.shuffle(options);
                    LinearLayout choices=vertical();area.addView(choices);
                    for(String option:options){
                        Button choice=button(option,()->{
                            if(choices.getTag()!=null)return;
                            choices.setTag(Boolean.TRUE);
                            boolean ok=option.equals(q.answer);
                            prefs.edit().putBoolean(item.key,ok).apply();
                            if(ok)score++;else errors.add(item);
                            counter.setText("SSIAP "+item.memo.level+" · Score "+score+" / "+(index+1));
                            choices.removeAllViews();
                            choices.addView(label("Votre choix · "+option,16));
                            LinearLayout feedback=professionalPanel();
                            professionalHeading(feedback,ok?"Bonne réponse":"Réponse incorrecte");
                            if(!ok)feedback.addView(label("Réponse attendue · "+q.answer,17));
                            feedback.addView(label(q.why,16));
                            area.addView(feedback);
                            Button next=button(index+1==items.size()?"Voir le bilan":"Question suivante",()->{index++;draw();});
                            styleHomeButton(next,true,false);area.addView(next);
                            sc.post(()->sc.fullScroll(View.FOCUS_DOWN));
                        });
                        styleHomeButton(choice,false,true);choices.addView(choice);
                    }
                }
            }
            new Round().draw();d.setOnDismissListener(x->after.run());finishCollectiveDialog(d,root);
        }
    }

    private void showSsiapOneDetails(SsiapOneProgram.Lesson lesson){
        if(!roundAvailable())return;
        SsiapOneChapters.Detail data=SsiapOneChapters.forId(lesson.id());
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Cours détaillé — "+lesson.title);layout.addView(button("Fermer les sous-chapitres",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        addCourseImage(a,1,lesson);
        a.addView(label("Objectif : "+lesson.objective,15));professionalHeading(a,"Sommaire des sous-chapitres");
        final TextView[] headings=new TextView[data.titles.length];
        for(int i=0;i<data.titles.length;i++){final int j=i;a.addView(button((i+1)+" — "+data.titles[i],()->{if(headings[j]!=null){int[] parent=new int[2],target=new int[2];a.getLocationOnScreen(parent);headings[j].getLocationOnScreen(target);scroll.smoothScrollTo(0,target[1]-parent[1]);}}));}
        for(int i=0;i<data.titles.length;i++){TextView h=label((i+1)+" · "+data.titles[i],19);h.setTextColor(accent);headings[i]=h;a.addView(h);TextView p=label(data.paragraphs[i],16);p.setTextIsSelectable(true);a.addView(p);}
        professionalHeading(a,"Application pédagogique");a.addView(label(lesson.practice,15));
        a.addView(button("Révision complémentaire — 2 questions",()->showSsiapOneExtraQuiz(lesson)));
        a.addView(button("Annexe II — source officielle",()->collectiveSource(SsiapOneProgram.SOURCE)));
        if(lesson.id().equals("2.1")){a.addView(button("CCH R143-19 — catégories ERP",()->collectiveSource("https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000043818977/")));a.addView(button("CCH R146-3 — définition IGH",()->collectiveSource("https://www.legifrance.gouv.fr/codes/article_lc/LEGIARTI000043819081/")));}
        if(lesson.id().equals("1.1")||lesson.id().equals("4.5"))a.addView(button("INRS — incendie et moyens d’extinction",()->collectiveSource("https://www.inrs.fr/risques/incendie-lieu-travail/evacuation-intervention-consignes-securite.html")));
        a.addView(label("Sous-chapitres pédagogiques originaux, non intitulés réglementaires. "+SsiapOneProgram.NOTICE,13));
        finishCollectiveDialog(d,layout);
    }
    private void showSsiapOneExtraQuiz(SsiapOneProgram.Lesson lesson){
        if(!roundAvailable())return;
        SsiapOneChapters.Detail data=SsiapOneChapters.forId(lesson.id());
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Révision complémentaire — "+lesson.title);layout.addView(button("Fermer la révision complémentaire",d::dismiss));
        TextView score=label("Score de cette série : 0/2 · 0 réponse(s)",16);layout.addView(score);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout a=vertical();scroll.addView(a);
        final int[] totals={0,0};
        for(int i=0;i<data.questions.length;i++){
            SsiapOneChapters.Quiz q=data.questions[i];professionalHeading(a,"Question "+(i+1));a.addView(label(q.question,16));
            TextView feedback=label("",15);ArrayList<String> choices=new ArrayList<>(Arrays.asList(q.options()));Collections.shuffle(choices);
            ArrayList<Button> options=new ArrayList<>();final boolean[] answered={false};
            for(String choice:choices){Button b=button(choice,()->{if(answered[0])return;answered[0]=true;totals[0]++;boolean ok=choice.equals(q.correct);if(ok)totals[1]++;for(Button x:options)x.setEnabled(false);feedback.setText((ok?"Bonne réponse. ":"À revoir. Réponse : "+q.correct+". ")+q.explanation);score.setText("Score de cette série : "+totals[1]+"/2 · "+totals[0]+" réponse(s)");});options.add(b);a.addView(b);}
            a.addView(feedback);
        }
        a.addView(button("Recommencer les 2 questions",()->{d.dismiss();showSsiapOneExtraQuiz(lesson);}));
        a.addView(label("Score d’entraînement de la série, non enregistré et distinct de la progression de lecture.",13));finishCollectiveDialog(d,layout);
    }
    private void openProfessionalSearch(){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Recherche globale SSIAP");layout.addView(button("Fermer recherche globale",d::dismiss));
        layout.addView(label((SsiapLibrary.SHEETS.length+SsiapRegulations.ENTRIES.length+CollectiveAgreement.ENTRIES.length+SsiapOneProgram.LESSONS.length+SsiapTwoProgram.LESSONS.length)+" ressources embarquées · sans Internet · aucune note personnelle indexée.",14));
        EditText input=field("Mot-clé ou article (MS 53, désenfumage…)", "",false);layout.addView(input);
        Spinner filter=spinner(new String[]{"Tous","Fiche","Article","Convention","Cours SSIAP 1","Cours SSIAP 2"},0,"Type de ressource");layout.addView(filter);
        TextView count=label("Saisissez au moins deux caractères.",14);layout.addView(count);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout results=vertical();scroll.addView(results);
        Runnable run=()->{
            if(!d.isShowing()||!roundAvailable())return;
            results.removeAllViews();scroll.scrollTo(0,0);
            String query=input.getText().toString();String kind=new String[]{"Tous","Fiche","Article","Convention","Cours SSIAP 1","Cours SSIAP 2"}[Math.max(0,filter.getSelectedItemPosition())];
            java.util.List<ProfessionalSearch.Hit> hits=ProfessionalSearch.search(query,kind,30);
            count.setText(ProfessionalSearch.normalize(query).length()<2?"Saisissez au moins deux caractères.":hits.size()+" résultat(s) affiché(s) · 30 maximum");
            for(ProfessionalSearch.Hit hit:hits){
                results.addView(button(hit.title+"\n"+hit.kind+" · "+hit.detail,()->{
                    if(!roundAvailable())return;
                    if(hit.kind.equals("Fiche")){d.dismiss();showLibrarySheet(SsiapLibrary.SHEETS[hit.index],null,null);}
                    else if(hit.kind.equals("Convention"))showCollectiveEntry(CollectiveAgreement.ENTRIES[hit.index]);
                    else if(hit.kind.equals("Cours SSIAP 1"))showSsiapOneLesson(SsiapOneProgram.LESSONS[hit.index],()->{});
                    else if(hit.kind.equals("Cours SSIAP 2"))showProgramLesson(2,SsiapTwoProgram.LESSONS[hit.index],()->{});
                    else showSsiapRegulationEntry(SsiapRegulations.ENTRIES[hit.index],()->{});
                }));
            }
        };
        input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){handler.removeCallbacks(run);handler.postDelayed(run,180);}public void afterTextChanged(Editable e){}});
        selection(filter,run);d.setOnDismissListener(x->handler.removeCallbacks(run));
        layout.setFocusableInTouchMode(true);layout.requestFocus();d.setContentView(layout);d.show();if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);d.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);if(privacyEnabled())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private String norm(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
    private void showNotebookFilters(){
        if(blocked||locked)return;
        hideKeyboard();
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(12));
        ArrayList<String> keys=new ArrayList<>();keys.add("");keys.add("\u0001");
        ArrayList<String> labels=new ArrayList<>();labels.add("Tous les dossiers");labels.add("Notes non classées");
        TreeSet<String> paths=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for(JSONObject n:notes){String folder=FolderTools.folder(n),path=FolderTools.path(n);if(!folder.isEmpty())paths.add(folder);if(!path.isEmpty())paths.add(path);}
        keys.addAll(paths);labels.addAll(paths);
        form.addView(label("Dossier ou sous-dossier",14));
        Spinner folders=spinner(labels.toArray(new String[0]),Math.max(0,keys.indexOf(noteFolderFilter)),"Dossier du Calepin");form.addView(folders);
        form.addView(label("Pièces jointes",14));Spinner media=spinner(NOTE_MEDIA,noteMediaFilter,"Type de pièce jointe");form.addView(media);
        form.addView(label("Tri",14));Spinner sorting=spinner(NOTE_SORT,noteSort,"Tri des notes");form.addView(sorting);
        form.addView(label("La recherche porte sur les textes, titres, mots-clés, noms de PDF, légendes photo et transcriptions audio enregistrées. Le contenu interne des PDF n'est pas indexé.",13));
        new AlertDialog.Builder(this).setTitle("Filtres et dossiers du Calepin").setView(form).setNegativeButton("Annuler",null).setPositiveButton("Appliquer",(d,w)->{
            noteFolderFilter=keys.get(folders.getSelectedItemPosition());noteMediaFilter=media.getSelectedItemPosition();noteSort=sorting.getSelectedItemPosition();renderList();
        }).show();
    }
    private String pdfSearchText(JSONObject n){
        StringBuilder b=new StringBuilder();JSONArray docs=n.optJSONArray("pdfAttachments");
        if(docs!=null)for(int i=0;i<docs.length();i++){JSONObject doc=docs.optJSONObject(i);if(doc!=null)b.append(doc.optString("name")).append(' ');}
        return b.toString();
    }
    private boolean noteHasPhotos(JSONObject n){JSONArray photos=n.optJSONArray("images");return photos!=null&&photos.length()>0;}
    private boolean noteHasInk(JSONObject n){JSONArray ink=n.optJSONArray("ink"),sig=n.optJSONArray("journalSignature");return (ink!=null&&ink.length()>0)||(sig!=null&&sig.length()>0);}
    private void renderList(){
        list.removeAllViews();int active=0,follow=0,favs=0,shown=0;
        for(int i=0;i<noteViews.length;i++){
            Button b=noteViews[i];
            b.setSelected(i==viewIndex);
            styleHomeButton(b,i==viewIndex,false);
        }
        final String normalizedQuery=NotebookSearch.normalize(query);
        ArrayList<JSONObject> sorted=new ArrayList<>(notes);
        sorted.sort((a,b)->{
            if(noteSort==2){int cmp=NotebookSearch.normalize(a.optString("title")).compareTo(NotebookSearch.normalize(b.optString("title")));if(cmp!=0)return cmp;}
            if(noteSort==3)return Long.compare(a.optLong("createdAt"),b.optLong("createdAt"));
            if(noteSort==0){int p=Boolean.compare(b.optBoolean("pinned"),a.optBoolean("pinned"));if(p!=0)return p;}
            return Long.compare(b.optLong("updatedAt"),a.optLong("updatedAt"));
        });
        for(JSONObject n:sorted){
            boolean archived=n.optBoolean("archived"),flag=n.optBoolean("pinned");String st=n.optString("followup");
            boolean next=st.equals("todo")||st.equals("doing");
            if(!archived){active++;if(next)follow++;if(flag)favs++;}
            if(archived!=(viewIndex==3)||viewIndex==1&&!next||viewIndex==2&&!flag)continue;
            if(categoryIndex>0&&!CATEGORIES[categoryIndex-1].equals(n.optString("category")))continue;
            if(!NotebookSearch.folderMatches(noteFolderFilter,FolderTools.path(n)))continue;
            if(!NotebookSearch.mediaMatches(noteMediaFilter,PdfAttachments.count(n)>0,noteHasPhotos(n),AudioTools.count(n)>0,noteHasInk(n)))continue;
            if(!normalizedQuery.isEmpty()&&!NotebookSearch.matches(normalizedQuery,n.optString("title")+" "+n.optString("content")+" "+n.optString("site")+" "+n.optString("tags")+" "+n.optString("category")+" "+n.optString("author")+" "+FolderTools.path(n)+" "+AudioTools.searchText(n)+" "+PhotoTools.searchText(n)+" "+pdfSearchText(n)))continue;
            String t=n.optString("title","Note sans titre");if(t.trim().isEmpty())t="Note sans titre";
            String desc=n.optString("category","Général")+" · "+date(n.optLong("updatedAt",System.currentTimeMillis()))+(agendaDate(n)==null?"":"\n"+agendaText(n))+(FolderTools.folder(n).isEmpty()?"":"\n"+FolderTools.path(n));
            int photoTotal=n.optJSONArray("images").length();
            if(photoTotal>0)desc+=" · "+photoTotal+(photoTotal==1?" photo":" photos");
            String preview=n.optString("content");if(preview.length()>90)preview=preview.substring(0,90)+"…";
            Button item=button((flag?"★ ":"")+t+"\n"+desc+(preview.isEmpty()?"":"\n"+preview),()->showEditor(copy(n)));
            item.setGravity(android.view.Gravity.LEFT|android.view.Gravity.CENTER_VERTICAL);item.setPadding(dp(12),dp(8),dp(12),dp(8));list.addView(item);shown++;
        }
        status.setText(VIEWS[viewIndex]+" : "+shown+" note(s) affichée(s)\n"
                +active+" active(s) · "+follow+" à suivre · "+favs+" favori(s)"
                +(noteFolderFilter.isEmpty()?"":" · "+(noteFolderFilter.equals("\u0001")?"Non classées":noteFolderFilter))
                +(noteMediaFilter==0?"":" · "+NOTE_MEDIA[noteMediaFilter]));
        if(shown==0)list.addView(label(
                !normalizedQuery.isEmpty()||categoryIndex>0||!noteFolderFilter.isEmpty()||noteMediaFilter!=0
                ?"Aucune note ne correspond à la recherche ou aux filtres."
                :new String[]{"Aucune note active.","Aucune note à suivre.","Aucune note favorite.","Aucune note archivée."}[viewIndex],16));
    }
    private void startQuickNote(){
        if(blocked||locked){toast("Stockage indisponible");return;}
        showEditor(blank());
        final EditText noteBody=content;
        final String noteId=current.optString("id");
        noteBody.requestFocus();
        noteBody.post(()->{
            if(editing&&!locked&&content==noteBody&&noteBody.hasFocus()&&noteId.equals(current.optString("id"))){
                InputMethodManager keyboard=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                if(keyboard!=null)keyboard.showSoftInput(noteBody,InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }
    private void showEditor(JSONObject n){
        handler.removeCallbacks(refreshNotes);
        final boolean formationMode=!formationModeId.isEmpty()&&formationModeId.equals(n.optString("id"));
        if(!formationMode){formationModeId="";formationAwake=false;}
        current=n;editing=true;dirty=false;building=true;shell();
        root.setKeepScreenOn(formationMode&&formationAwake);
        body.addView(label("Note personnelle",24));body.addView(label("Créée : "+date(n.optLong("createdAt",System.currentTimeMillis())),13));
        LinearLayout nav=horizontal();nav.setPadding(dp(10),0,dp(10),0);nav.setBackgroundColor(surface);
        equal(nav,button("Retour",this::leaveEditor));Button save=button("Enregistrer",()->{if(settleAudio()&&saveCurrent(true)){hideKeyboard();showHome();}});
        styleHomeButton(save,true,false);equal(nav,save);
        root.addView(nav,0,new LinearLayout.LayoutParams(-1,-2));
        title=field("Titre de la note",n.optString("title"),false);body.addView(title);
        if(formationMode){
            TextView courseHeading=label("FORMATION SUR SITE · SAISIE RAPIDE",14);courseHeading.setTextColor(accent);body.addView(courseHeading);
            body.addView(label(FolderTools.path(n)+(n.optString("site").isEmpty()?"":" · "+n.optString("site")),13));
        }
        final int courseInsertIndex=body.getChildCount();
        LinearLayout capture=horizontal();equal(capture,button("Appareil photo",this::camera));equal(capture,button("Importer photo",this::pickPhoto));body.addView(capture);
        LinearLayout attachments=horizontal();
        photoGallery=button("",this::showPhotos);equal(attachments,photoGallery);
        equal(attachments,button(inkButtonText(n),this::openInk));body.addView(attachments);
        content=field("Écrire ici…",n.optString("content"),true);body.addView(content);
        LinearLayout quick=horizontal();equal(quick,button("+ Heure",()->insert("["+date(System.currentTimeMillis())+"] ")));equal(quick,button("+ Tâche",()->insert("- [ ] ")));equal(quick,button("Modèle",this::template));body.addView(quick);
        addDocumentShortcuts();
        LinearLayout documents=horizontal();equal(documents,button("PDF multipage",this::multipage));audioButton=button(audioLabel(n),this::audioMenu);equal(documents,audioButton);body.addView(documents);
        body.addView(button("Documents PDF · "+PdfAttachments.count(n),this::pdfAttachments));
        if(!formationMode)body.addView(noteCardActions());
        body.addView(button("Outils de rédaction",this::noteWritingTools));
        body.addView(button(formationMode?"Revenir à l’éditeur standard":"Activer le mode formation",()->toggleFormationMode(formationMode)));
        tasks=vertical();body.addView(tasks);renderTasks();
        if(formationMode){
            // Prioritize writing and quick markers; all existing media and editing tools remain below.
            body.removeView(content);body.removeView(quick);body.removeView(tasks);
            content.setMinLines(10);content.setTextSize(18);
            LinearLayout course=professionalPanel();professionalHeading(course,"Prise de notes en direct");
            course.addView(label("Ajoutez vos repères au fil du cours. Les questions à revoir deviennent des tâches cochables.",13));
            LinearLayout r1=horizontal();equal(r1,button("+ Point essentiel",()->insert("À RETENIR : ")));equal(r1,button("+ Question à revoir",()->insert("- [ ] Question : ")));course.addView(r1);
            LinearLayout r2=horizontal();equal(r2,button("+ Exemple terrain",()->insert("EXEMPLE : ")));equal(r2,button("+ Consigne",()->insert("CONSIGNE : ")));course.addView(r2);
            LinearLayout r3=horizontal();equal(r3,button("+ Référence",()->insert("RÉFÉRENCE À VÉRIFIER : ")));equal(r3,button("+ Heure",()->insert("["+date(System.currentTimeMillis())+"] ")));course.addView(r3);
            course.addView(noteCardActions());
            course.addView(button("Enregistrer sans quitter",()->{if(settleAudio())saveCurrent(true);}));
            CheckBox awake=new CheckBox(this);awake.setText("Garder l’écran allumé pendant cette note");awake.setTextColor(fg);awake.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));awake.setChecked(formationAwake);
            awake.setOnCheckedChangeListener((v,checked)->{formationAwake=checked;root.setKeepScreenOn(checked);});course.addView(awake);
            body.addView(content,courseInsertIndex);body.addView(course,courseInsertIndex+1);body.addView(quick,courseInsertIndex+2);body.addView(tasks,courseInsertIndex+3);
        }
        agendaButton=button(agendaText(n),()->{if(plan(current)!=null)toast("Horaires historiques conservés en lecture seule");else editAgenda();});body.addView(agendaButton);
        if(plan(n)!=null)body.addView(label(planningSummary(n)+" · Historique",13));
        folderButton=button(folderLabel(n),this::editFolder);body.addView(folderButton);
        body.addView(button("Suggérer un dossier",this::suggestNotebookFolder));
        body.addView(label("Catégorie",14));category=spinner(CATEGORIES,index(CATEGORIES,n.optString("category")),"Catégorie");body.addView(category);
        site=field("Site / secteur",n.optString("site"),false);body.addView(site);
        tags=field("Mots-clés",n.optString("tags"),false);body.addView(tags);
        body.addView(label("Suivi",14));followup=spinner(STATUS,index(STATUS_KEYS,n.optString("followup")),"Suivi");body.addView(followup);
        pinned=new CheckBox(this);pinned.setText("Favori");pinned.setTextColor(fg);pinned.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));pinned.setChecked(n.optBoolean("pinned"));body.addView(pinned);
        photoCount=label("",14);body.addView(photoCount);updatePhotos();
        LinearLayout extras=horizontal();equal(extras,button("Dictée",this::dictate));equal(extras,button("PDF",this::pdf));body.addView(extras);
        LinearLayout more=horizontal();equal(more,button(n.optBoolean("archived")?"Désarchiver":"Archiver",()->{if(!settleAudio())return;put(current,"archived",!current.optBoolean("archived"));dirty=true;if(saveCurrent(false))showHome();}));equal(more,button("Dupliquer",this::duplicate));body.addView(more);
        if(journalType(n)>=0){body.addView(label("Ancienne note · "+n.optString("journalType")+" · "+date(n.optLong("journalAt",n.optLong("createdAt"))),13));body.addView(button(InkPage.clean(n.optJSONArray("journalSignature")).length()>0?"Signature manuscrite · enregistrée":"Signature manuscrite",this::journalSignature));}
        body.addView(button("Analyser cette note avec l’IA",()->{if(!settleAudio()||!saveCurrent(false))return;new AlertDialog.Builder(this).setTitle("Analyser un extrait de note ?").setMessage("Seul le titre et un extrait de texte (1000 caractères maximum) seront transmis au modèle local, pas les médias ni le reste du carnet. Retirez les données confidentielles.").setNegativeButton("Annuler",null).setPositiveButton("Analyser",(a,b)->openTutor("Propose une synthèse pédagogique de cet extrait, sans inventer de faits.",SsiapTutor.clip(current.optString("title")+"\n"+current.optString("content"),1000))).show();}));
        body.addView(button("Mettre à la corbeille",this::delete));status=label("Enregistrement automatique",13);
        if(formationMode)body.addView(status,courseInsertIndex+1);
        else body.addView(status,body.indexOfChild(quick)+1);
        for(EditText e:new EditText[]{title,content,site,tags})e.addTextChangedListener(watcher);
        content.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){if(!building)renderTasks();}public void afterTextChanged(Editable e){}});
        pinned.setOnCheckedChangeListener((v,c)->{dirty=true;scheduleSave();});
        selection(category,()->{if(!building&&!CATEGORIES[category.getSelectedItemPosition()].equals(current.optString("category"))){dirty=true;scheduleSave();}});
        selection(followup,()->{if(!building&&!STATUS_KEYS[followup.getSelectedItemPosition()].equals(current.optString("followup"))){dirty=true;scheduleSave();}});
        building=false;body.setFocusableInTouchMode(true);body.requestFocus();
    }
    private java.time.LocalDate agendaDate(JSONObject n){
        try{java.time.LocalDate d=java.time.LocalDate.parse(n.optString("agendaDate"));return d.getYear()>=1900&&d.getYear()<=2100?d:null;}catch(Exception e){return null;}
    }
    private String agendaTime(JSONObject n){
        String t=n.optString("agendaTime");return t.matches("(?:[01][0-9]|2[0-3]):[0-5][0-9]")?t:"";
    }
    private String agendaType(JSONObject n){
        String t=n.optString("agendaType");for(String v:AGENDA_TYPES)if(v.equals(t))return v;return "Autre";
    }
    private void copyAgenda(JSONObject from,JSONObject to){
        java.time.LocalDate date=agendaDate(from);
        if(date!=null){put(to,"agendaDate",date.toString());put(to,"agendaTime",agendaTime(from));put(to,"agendaType",agendaType(from));}
    }
    private String displayDay(java.time.LocalDate d){return d.format(java.time.format.DateTimeFormatter.ofPattern("EEEE d MMMM yyyy",Locale.FRANCE));}
    private String agendaText(JSONObject n){
        java.time.LocalDate d=agendaDate(n);return d==null?"Planifier dans l’agenda":"Agenda : "+d.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))+(agendaTime(n).isEmpty()?"":" · "+agendaTime(n))+" · "+agendaType(n);
    }
    private void editAgenda(){
        if(!editing||blocked)return;
        hideKeyboard();
        final String noteId=current.optString("id");
        final java.time.LocalDate[] day={agendaDate(current)==null?java.time.LocalDate.now():agendaDate(current)};
        final String[] hour={agendaTime(current)};
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(12));
        Button dayButton=button("Date : "+displayDay(day[0]),()->{});
        dayButton.setOnClickListener(v->{
            android.app.DatePickerDialog picker=new android.app.DatePickerDialog(this,(dpicker,y,m,d)->{day[0]=java.time.LocalDate.of(y,m+1,d);dayButton.setText("Date : "+displayDay(day[0]));},day[0].getYear(),day[0].getMonthValue()-1,day[0].getDayOfMonth());
            Calendar min=Calendar.getInstance();min.clear();min.set(1900,0,1);Calendar max=Calendar.getInstance();max.clear();max.set(2100,11,31);
            picker.getDatePicker().setMinDate(min.getTimeInMillis());picker.getDatePicker().setMaxDate(max.getTimeInMillis());picker.show();
        });form.addView(dayButton);
        Button timeButton=button(hour[0].isEmpty()?"Heure : journée entière":"Heure : "+hour[0],()->{});
        timeButton.setOnClickListener(v->{
            java.time.LocalTime h=hour[0].isEmpty()?java.time.LocalTime.of(9,0):java.time.LocalTime.parse(hour[0]);
            new android.app.TimePickerDialog(this,(view,hourOfDay,minute)->{hour[0]=String.format(Locale.ROOT,"%02d:%02d",hourOfDay,minute);timeButton.setText("Heure : "+hour[0]);},h.getHour(),h.getMinute(),true).show();
        });form.addView(timeButton);
        form.addView(button("Journée entière",()->{hour[0]="";timeButton.setText("Heure : journée entière");}));
        Spinner kind=spinner(AGENDA_TYPES,agendaDate(current)==null?0:index(AGENDA_TYPES,agendaType(current)),"Type d’événement");form.addView(kind);
        AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle("Planifier la note").setView(form).setNegativeButton("Annuler",null).setPositiveButton("Planifier",(dialog,which)->{
            if(!editing||!noteId.equals(current.optString("id")))return;
            put(current,"agendaDate",day[0].toString());put(current,"agendaTime",hour[0]);put(current,"agendaType",AGENDA_TYPES[kind.getSelectedItemPosition()]);
            dirty=true;agendaButton.setText(agendaText(current));saveCurrent(false);
        });
        if(agendaDate(current)!=null)builder.setNeutralButton("Retirer la date",(dialog,which)->{if(editing&&noteId.equals(current.optString("id"))){current.remove("agendaDate");current.remove("agendaTime");current.remove("agendaType");dirty=true;agendaButton.setText(agendaText(current));saveCurrent(false);}});
        builder.show();
    }
    private android.webkit.WebView ssiView;
    private android.app.Dialog ssiDialog;

    // Local simulator only. No JavaScript bridge, no file access and no external navigation.
    private void openSsiPanel(){
        if(!roundAvailable()||ssiDialog!=null)return;
        final android.webkit.WebView view;
        try{view=new android.webkit.WebView(this);}
        catch(RuntimeException e){toast("Android System WebView indisponible. Vérifiez sa mise à jour.");return;}
        android.app.Dialog dialog=new android.app.Dialog(this,android.R.style.Theme_Material_NoActionBar){
            @Override public void onBackPressed(){
                view.evaluateJavascript("typeof panelBack === 'function' && panelBack()",result->{
                    if(!"true".equals(result)&&isShowing())dismiss();
                });
            }
        };
        ssiDialog=dialog;
        ssiView=view;
        LinearLayout layout=vertical(),bar=horizontal();
        layout.setBackgroundColor(0xff0b121e);
        if(android.os.Build.VERSION.SDK_INT>=35){
            layout.setOnApplyWindowInsetsListener((v,insets)->{
                android.graphics.Insets edges=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(edges.left,edges.top,edges.right,edges.bottom);
                return insets;
            });
        }
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12),0,dp(6),0);
        TextView state=label("Ouverture du tableau…",14);
        state.setTextColor(0xffa6edff);
        state.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        bar.addView(state,new LinearLayout.LayoutParams(0,-2,1));
        bar.addView(button("Fermer le SSI",dialog::dismiss),new LinearLayout.LayoutParams(-2,-2));
        layout.addView(bar);
        layout.addView(view,new LinearLayout.LayoutParams(-1,0,1));
        // The panel consists of simple CSS instruments. Keep its rendering independent
        // of the GL driver, including on devices with a software display backend.
        view.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        view.setBackgroundColor(0xff0b121e);
        android.webkit.WebSettings settings=view.getSettings();
        settings.setUserAgentString(settings.getUserAgentString()+" CalepinSSI/17");
        settings.setCacheMode(android.webkit.WebSettings.LOAD_NO_CACHE);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setSupportMultipleWindows(false);
        final String base="https://appassets.androidplatform.net/ssi/";
        view.setWebViewClient(new android.webkit.WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest r){return true;}
            @Override public android.webkit.WebResourceResponse shouldInterceptRequest(android.webkit.WebView v,android.webkit.WebResourceRequest r){
                String url=r.getUrl().toString();
                if(url.startsWith(base)){
                    String name=url.substring(base.length());
                    String type=name.equals("index.html")?"text/html":name.equals("console.css")?"text/css":
                        (name.equals("engine.js")||name.equals("panel.js"))?"application/javascript":null;
                    if(type!=null)try{
                        return new android.webkit.WebResourceResponse(type,"UTF-8",getAssets().open("ssi/"+name));
                    }catch(IOException e){Log.e("CalepinNative","Ressource SSI manquante",e);}
                }
                return new android.webkit.WebResourceResponse("text/plain","UTF-8",404,"Not found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));
            }
            @Override public boolean onRenderProcessGone(android.webkit.WebView v,android.webkit.RenderProcessGoneDetail detail){
                dialog.dismiss();toast("Affichage du SSI interrompu. Rouvrez l’exercice.");return true;
            }
        });
        final AlertDialog[] radioWindow={null};
        view.setWebChromeClient(new android.webkit.WebChromeClient(){
            @Override public boolean onJsConfirm(android.webkit.WebView v,String url,String message,android.webkit.JsResult result){
                // Only the bundled simulator can ask to register a fictional report.
                // The HTML panel stays readable when dismissed or if the host is paused.
                if(!(base+"index.html").equals(url)||!dialog.isShowing()||isFinishing()||isDestroyed()
                        ||radioWindow[0]!=null||message==null||message.length()>512){
                    result.cancel();
                    return true;
                }
                AlertDialog call=new AlertDialog.Builder(NativeCalepinActivity.this,android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle("Retour radio · 00:15")
                    .setMessage(message)
                    .setPositiveButton("Enregistrer",(d,w)->result.confirm())
                    .setNegativeButton("Détails",(d,w)->result.cancel())
                    .setOnCancelListener(d->result.cancel())
                    .create();
                call.setCanceledOnTouchOutside(false);
                call.setOnDismissListener(d->radioWindow[0]=null);
                if(privacyEnabled() && call.getWindow()!=null)
                    call.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
                radioWindow[0]=call;
                try{
                    call.show();
                    Log.i("CalepinNative","SSI_RADIO_VISIBLE");
                }catch(android.view.WindowManager.BadTokenException e){
                    radioWindow[0]=null;
                    result.cancel();
                }
                return true;
            }
            @Override public void onReceivedTitle(android.webkit.WebView v,String title){
                if(title!=null&&title.startsWith("SSI · ")){
                    state.setText(title);
                    if(title.equals("SSI · VEILLE"))Log.i("CalepinNative","SSI_PANEL_READY");
                    if(title.equals("SSI · ALARME FEU"))Log.i("CalepinNative","SSI_EXERCISE_STARTED");
                }
            }
        });
        dialog.setOnDismissListener(d->{
            if(radioWindow[0]!=null)radioWindow[0].cancel();
            if(ssiView==view){ssiView=null;ssiDialog=null;}
            layout.removeView(view);
            view.destroy();
        });
        finishCollectiveDialog(dialog,layout);
        view.loadUrl(base+"index.html");
    }

    private void openAgenda(){
        final java.time.LocalDate[] day={java.time.LocalDate.now()};
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(12),dp(8),dp(12),dp(8));
        TextView heading=label("Calendrier / Agenda",23);heading.setTextColor(accent);layout.addView(heading);
        LinearLayout top=horizontal();equal(top,button("Aujourd’hui",()->{day[0]=java.time.LocalDate.now();renderAgenda((LinearLayout)layout.findViewWithTag("agenda-content"),day,dialog);}));equal(top,button("Fermer agenda",dialog::dismiss));layout.addView(top);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout area=vertical();area.setTag("agenda-content");scroll.addView(area);
        renderAgenda(area,day,dialog);
        TextView brand=label("by Philou Cyberpunk",12);brand.setTextColor(signature);brand.setGravity(android.view.Gravity.CENTER);layout.addView(brand);
        dialog.setContentView(layout);dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    private void renderAgenda(LinearLayout area,java.time.LocalDate[] day,android.app.Dialog dialog){
        area.removeAllViews();
        java.time.LocalDate first=day[0].withDayOfMonth(1);
        LinearLayout month=horizontal();
        Button prev=button("‹",()->{if(day[0].getYear()>1900||day[0].getMonthValue()>1){day[0]=day[0].minusMonths(1);renderAgenda(area,day,dialog);}});prev.setContentDescription("Mois précédent");
        Button next=button("›",()->{if(day[0].getYear()<2100||day[0].getMonthValue()<12){day[0]=day[0].plusMonths(1);renderAgenda(area,day,dialog);}});next.setContentDescription("Mois suivant");
        month.addView(prev,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView m=label(first.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.FRANCE)),19);m.setGravity(android.view.Gravity.CENTER);month.addView(m,new LinearLayout.LayoutParams(0,dp(48),1));
        month.addView(next,new LinearLayout.LayoutParams(dp(48),dp(48)));area.addView(month);
        LinearLayout week=horizontal();for(String name:new String[]{"Lun","Mar","Mer","Jeu","Ven","Sam","Dim"}){TextView h=label(name,11);h.setGravity(android.view.Gravity.CENTER);week.addView(h,new LinearLayout.LayoutParams(0,dp(28),1));}area.addView(week);
        Map<java.time.LocalDate,List<String>> holidays=FrenchHolidays.forYear(first.getYear());
        int holidayColor=Color.parseColor(dark?"#FDA4AF":"#9F1239");
        Map<java.time.LocalDate,Integer> counts=new HashMap<>();
        for(JSONObject n:notes){java.time.LocalDate d=agendaDate(n);if(d!=null&&!n.optBoolean("archived"))counts.put(d,counts.getOrDefault(d,0)+1);}
        int offset=first.getDayOfWeek().getValue()-1;
        int rows=(offset+first.lengthOfMonth()+6)/7;
        for(int row=0;row<rows;row++){
            LinearLayout line=horizontal();
            for(int col=0;col<7;col++){
                int number=row*7+col-offset+1;
                if(number<1||number>first.lengthOfMonth()){line.addView(new View(this),new LinearLayout.LayoutParams(0,dp(48),1));continue;}
                java.time.LocalDate date=first.withDayOfMonth(number);int count=counts.getOrDefault(date,0);
                List<String> names=holidays.get(date);boolean holiday=names!=null;
                Button cell=button(Integer.toString(number)+(holiday?" *":"")+(count>0?"\n•"+count:""),()->{day[0]=date;renderAgenda(area,day,dialog);});
                cell.setContentDescription("Date "+date.toString()+(holiday?" · Jour férié : "+String.join(" / ",names):"")+(count>0?" · "+count+" événement(s)":""));cell.setTextSize(12);cell.setMinWidth(0);cell.setMinimumWidth(0);cell.setPadding(0,0,0,0);
                if(date.equals(day[0])){cell.setBackground(panel(dark?Color.parseColor("#1D4156"):Color.parseColor("#CFFAFE"),accent,8));cell.setTypeface(null,android.graphics.Typeface.BOLD);}
                if(holiday){cell.setTextColor(holidayColor);cell.setTypeface(null,android.graphics.Typeface.BOLD);if(!date.equals(day[0]))cell.setBackground(panel(dark?Color.parseColor("#321D2A"):Color.parseColor("#FFF1F2"),holidayColor,8));}
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(1),dp(1),dp(1),dp(1));line.addView(cell,lp);
            }area.addView(line);
        }
        TextView legend=label("* Jour férié national · • Événement personnel",12);legend.setTextColor(holidayColor);area.addView(legend);
        TextView selected=label(displayDay(day[0]),19);selected.setTextColor(accent);area.addView(selected);
        List<String> selectedHolidays=holidays.get(day[0]);if(selectedHolidays!=null)for(String name:selectedHolidays){TextView holiday=label("Jour férié : "+name,16);holiday.setTextColor(holidayColor);holiday.setTypeface(null,android.graphics.Typeface.BOLD);area.addView(holiday);}
        area.addView(button("+ Nouvel événement",()->{
            if(blocked){toast("Stockage indisponible");return;}
            JSONObject n=blank();put(n,"agendaDate",day[0].toString());put(n,"agendaType","Formation");put(n,"agendaTime","");put(n,"category","Formation");dialog.dismiss();showEditor(n);dirty=true;
        }));
        ArrayList<JSONObject> events=new ArrayList<>(),created=new ArrayList<>();
        for(JSONObject n:notes){
            if(n.optBoolean("archived"))continue;
            if(day[0].equals(agendaDate(n)))events.add(n);
            else if(day[0].equals(java.time.Instant.ofEpochMilli(n.optLong("createdAt")).atZone(java.time.ZoneId.systemDefault()).toLocalDate()))created.add(n);
        }
        events.sort(Comparator.comparing(this::agendaTime).thenComparing(n->n.optString("title")));
        area.addView(label(events.size()+" événement(s)",16));
        if(events.isEmpty())area.addView(label("Aucun événement prévu",14));
        for(JSONObject n:events){String time=agendaTime(n);Button item=button((time.isEmpty()?"Journée entière":time)+" · "+agendaType(n)+"\n"+n.optString("title","Note sans titre"),()->{dialog.dismiss();showEditor(copy(n));});item.setContentDescription("Événement "+n.optString("title","Note sans titre"));area.addView(item);}
        area.addView(label("Notes créées ce jour · "+created.size(),16));
        for(JSONObject n:created){Button item=button(n.optString("title","Note sans titre"),()->{dialog.dismiss();showEditor(copy(n));});area.addView(item);}
    }
    private String inkButtonText(JSONObject n){return "Manuscrit · "+InkPage.clean(n.optJSONArray("ink")).length()+" trait(s)";}
    private void openInk(){
        if(!editing||blocked)return;
        hideKeyboard();
        final String noteId=current.optString("id");
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(10),dp(8),dp(10),dp(8));
        TextView heading=label("Page manuscrite",22);heading.setTextColor(accent);layout.addView(heading);
        TextView detail=label("Doigt ou S Pen · papier ligné · enregistrement automatique",13);detail.setTextColor(muted);layout.addView(detail);
        InkPage page=new InkPage(this,InkPage.clean(current.optJSONArray("ink")),dark);
        layout.addView(page,new LinearLayout.LayoutParams(-1,0,1));
        TextView count=label("",13);layout.addView(count);
        Runnable refresh=()->count.setText(page.count()+" trait(s) · "+(page.isStylusOnly()?"Stylet uniquement":"Doigt et stylet"));
        page.setChangedListener(()->{
            if(!editing||!noteId.equals(current.optString("id")))return;
            put(current,"ink",page.snapshot());dirty=true;scheduleSave();refresh.run();
        });
        LinearLayout controls=horizontal();
        equal(controls,button("Annuler trait",page::undo));
        equal(controls,button("Effacer tout",()->new AlertDialog.Builder(this).setTitle("Effacer la page ?").setMessage("Tous les traits manuscrits de cette note seront supprimés.").setNegativeButton("Annuler",null).setPositiveButton("Effacer",(d,w)->page.clear()).show()));
        layout.addView(controls);
        CheckBox stylus=new CheckBox(this);stylus.setText("Stylet uniquement");stylus.setTextColor(fg);stylus.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));layout.addView(stylus);
        stylus.setOnCheckedChangeListener((v,checked)->{page.setStylusOnly(checked);refresh.run();});
        layout.addView(button("Terminer le manuscrit",()->{if(!dirty||saveCurrent(false))dialog.dismiss();}));
        TextView brand=label("by Philou Cyberpunk",12);brand.setTextColor(signature);brand.setGravity(android.view.Gravity.CENTER);layout.addView(brand);
        refresh.run();dialog.setContentView(layout);
        dialog.setOnDismissListener(d->{
            if(!editing||!noteId.equals(current.optString("id")))return;
            if(dirty&&!saveCurrent(false))return;
            showEditor(copy(current));
        });
        dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    private void scheduleSave(){handler.removeCallbacks(autoSave);handler.postDelayed(autoSave,700);}
    private boolean saveCurrent(boolean manual){
        if(!editing)return true;handler.removeCallbacks(autoSave);
        JSONObject n=copy(current);String t=title.getText().toString().trim(),c=content.getText().toString();
        if(t.isEmpty()&&c.trim().isEmpty()&&site.getText().toString().trim().isEmpty()&&tags.getText().toString().trim().isEmpty()&&!pinned.isChecked()&&followup.getSelectedItemPosition()==0&&n.optJSONArray("images").length()==0&&AudioTools.count(n)==0&&PdfAttachments.count(n)==0&&InkPage.clean(n.optJSONArray("ink")).length()==0&&agendaDate(n)==null&&FolderTools.folder(n).isEmpty()&&!n.optBoolean("archived")&&notes.stream().noneMatch(x->x.optString("id").equals(n.optString("id")))){dirty=false;return true;}
        put(n,"title",t.isEmpty()?"Note sans titre":t);put(n,"content",c);put(n,"site",site.getText().toString());put(n,"tags",tags.getText().toString());put(n,"category",CATEGORIES[category.getSelectedItemPosition()]);put(n,"followup",STATUS_KEYS[followup.getSelectedItemPosition()]);put(n,"pinned",pinned.isChecked());put(n,"updatedAt",System.currentTimeMillis());
        if(!replaceNote(n)){dirty=true;status.setText("Échec de l’enregistrement");return false;}
        current=n;dirty=false;status.setText("Enregistrée à "+date(n.optLong("updatedAt")));if(manual)toast("Note enregistrée");return true;
    }
    private void hideKeyboard(){View v=getCurrentFocus();if(v!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);}
    private void leaveEditor(){if(settleAudio()&&(!dirty||saveCurrent(false))){hideKeyboard();showHome();}}
    private void insert(String s){int pos=Math.max(0,content.getSelectionStart());String prefix=pos>0&&content.getText().charAt(pos-1)!='\n'?"\n":"";content.getText().insert(pos,prefix+s);content.setSelection(Math.min(pos+prefix.length()+s.length(),content.length()));content.requestFocus();}
    private void renderTasks(){
        if(tasks==null)return;tasks.removeAllViews();
        String[] lines=content.getText().toString().split("\n",-1);
        for(int i=0;i<lines.length;i++){
            Matcher m=TASK.matcher(lines[i]);if(!m.matches())continue;
            final int line=i;CheckBox cb=new CheckBox(this);cb.setText(m.group(2).isEmpty()?"Tâche":m.group(2));cb.setTextColor(fg);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));cb.setChecked(!m.group(1).equals(" "));tasks.addView(cb);
            cb.setOnCheckedChangeListener((v,checked)->{String[] now=content.getText().toString().split("\n",-1);if(line>=now.length||!TASK.matcher(now[line]).matches())return;now[line]=now[line].replaceFirst("\\[[ xX]\\]",checked?"[x]":"[ ]");int pos=content.getSelectionStart();content.setText(String.join("\n",now));content.setSelection(Math.max(0,Math.min(pos,content.length())));});
        }
    }
    private LinearLayout noteCardActions(){
        LinearLayout row=horizontal();
        equal(row,button("+ Carte mémo",this::createNoteCard));
        equal(row,button("Réviser cette note",()->{
            if(!editing||!roundAvailable())return;
            NoteCards cards=new NoteCards();
            cards.addNote(title.getText().toString(),content.getText().toString());
            reviewCards(cards,"Cette note");
        }));
        return row;
    }

    private void createNoteCard(){
        if(!editing||!roundAvailable())return;
        String id=current.optString("id");
        hideKeyboard();
        LinearLayout form=vertical();
        form.setPadding(dp(18),dp(8),dp(18),dp(8));
        form.setBackgroundColor(bg);
        form.addView(label("La carte sera ajoutée à la fin de la note. Vous pourrez modifier ses deux lignes directement.",14));
        EditText question=field("Ma question","",false);
        EditText answer=field("Ma réponse","",true);
        answer.setMinLines(2);
        form.addView(question);
        form.addView(answer);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Nouvelle carte mémo")
            .setView(scroll).setNegativeButton("Annuler",null).setPositiveButton("Ajouter",null).create();
        if(privacyEnabled()&&dialog.getWindow()!=null)
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(!editing||!roundAvailable()||!id.equals(current.optString("id"))){dialog.dismiss();return;}
            for(EditText input:new EditText[]{question,answer}){
                if(NoteCards.line(input.getText().toString()).isEmpty()){
                    input.setError("Complétez ce champ");
                    input.requestFocus();
                    return;
                }
            }
            String pair=NoteCards.format(question.getText().toString(),answer.getText().toString());
            Editable text=content.getText();
            String separator=text.length()>0&&text.charAt(text.length()-1)!='\n'?"\n":"";
            text.append(separator+pair);
            content.setSelection(text.length());
            dialog.dismiss();
            if(saveCurrent(false))toast("Carte enregistrée dans la note");
        });
    }

    private void reviewCards(NoteCards cards,String scope){
        if(!roundAvailable())return;
        hideKeyboard();
        if(cards.size()==0){
            new AlertDialog.Builder(this).setTitle("Aucune carte complète")
                .setMessage("Dans une note, touchez « + Carte mémo » ou écrivez deux lignes consécutives.\n\nQuestion : Où se tient le cours ?\nRéponse : Salle 2\n\nVous pouvez aussi ajouter une réponse sous une question à revoir.")
                .setPositiveButton("Fermer",null).show();
            return;
        }
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();
        layout.setBackgroundColor(bg);
        layout.setPadding(dp(16),dp(12),dp(16),dp(12));
        LinearLayout nav=horizontal();
        equal(nav,label("Cartes mémo",21));
        equal(nav,button("Fermer",dialog::dismiss));
        layout.addView(nav);
        ScrollView scroll=new ScrollView(this);
        LinearLayout page=vertical();
        scroll.addView(page);
        layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        class Review implements Runnable {
            NoteCards.Session session=cards.start();
            public void run(){
                page.removeAllViews();
                NoteCards.Card card=session.current();
                LinearLayout panel=professionalPanel();
                page.addView(panel);
                if(card==null){
                    professionalHeading(panel,"Bilan de la série");
                    panel.addView(label("Acquises · "+(session.total()-session.toReview())+" / "+session.total(),24));
                    panel.addView(label("À revoir · "+session.toReview(),18));
                    if(session.toReview()>0){
                        Button retry=button("Reprendre les cartes à revoir",()->{session.retry();run();});
                        styleHomeButton(retry,true,false);
                        page.addView(retry);
                    }
                    page.addView(button("Tout recommencer",()->{session=cards.start();run();}));
                }else{
                    professionalHeading(panel,"Carte "+(session.completed()+1)+" / "+session.total());
                    ProgressBar bar=new ProgressBar(NativeCalepinActivity.this,null,android.R.attr.progressBarStyleHorizontal);
                    bar.setMax(session.total());
                    bar.setProgress(session.completed()+1);
                    bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
                    panel.addView(bar);
                    TextView source=label(scope+(card.source.isEmpty()?"":" · "+card.source),13);
                    source.setTextColor(muted);
                    panel.addView(source);
                    panel.addView(label(card.question,23));
                    if(session.revealed()){
                        professionalHeading(panel,"Ma réponse");
                        panel.addView(label(card.answer,19));
                        LinearLayout actions=horizontal();
                        equal(actions,button("À revoir",()->{session.rate(false);run();}));
                        Button known=button("Je savais",()->{session.rate(true);run();});
                        styleHomeButton(known,true,false);
                        equal(actions,known);
                        page.addView(actions);
                    }else{
                        Button reveal=button("Voir la réponse",()->{session.reveal();run();});
                        styleHomeButton(reveal,true,false);
                        page.addView(reveal);
                    }
                }
                TextView hint=label("Autoévaluation personnelle · Le bilan disparaît à la fermeture.",13);
                hint.setTextColor(muted);
                page.addView(hint);
                scroll.scrollTo(0,0);
            }
        }
        new Review().run();
        dialog.setContentView(layout);
        if(privacyEnabled()&&dialog.getWindow()!=null)
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }

    private void noteWritingTools(){
        if(!editing||locked||blocked)return;
        new AlertDialog.Builder(this).setTitle("Outils de rédaction").setItems(new String[]{"Titre de section","Liste à puces","Séparateur","Points essentiels","Questions à revoir"},(d,i)->{
            String[] snippets={"\n=== Titre ===\n","\n• ","\n────────────────\n","\nPoints essentiels :\n• ","\nQuestions à revoir :\n- [ ] "};insert(snippets[i]);
        }).setNegativeButton("Annuler",null).show();
    }
    private void suggestNotebookFolder(){
        if(!editing||blocked||locked)return;
        String suggestion=NotebookSearch.suggestedFolder(title.getText().toString()+" "+content.getText().toString()+" "+tags.getText().toString());
        if(suggestion.isEmpty()){toast("Aucun dossier unique détecté. Choisissez le classement manuellement.");return;}
        new AlertDialog.Builder(this).setTitle("Suggestion de classement").setMessage("Dossier proposé : "+suggestion+"\nSuggestion locale par mots-clés, sans modèle IA ni envoi réseau. Le sous-dossier actuel sera conservé uniquement si le dossier reste identique.")
            .setNegativeButton("Annuler",null).setPositiveButton("Classer",(d,i)->applyFolder(suggestion,suggestion.equals(FolderTools.folder(current))?FolderTools.chapter(current):"")).show();
    }
    private void template(){
        new AlertDialog.Builder(this).setTitle("Modèle SSIAP").setItems(CATEGORIES,(d,i)->{
            String[] t={"Observation :\n","Agent :\nPoste :\nInformations reçues :\nActions à suivre :\n","Début :\nFin :\nSecteur :\n- [ ] Points à contrôler\nAnomalies :\nTransmission :\n","Lieu :\nConstat factuel :\nPersonne informée :\nSuite :\n","Lieu :\nMotif :\nActions selon consignes :\nServices informés :\nSuivi :\n","Source :\nObjet :\nConsigne :\nÉchéance :\n","Agent sortant / entrant :\nÉvénements :\nConsignes :\n","Sujet :\nNotes :\n"};
            category.setSelection(i);if(title.getText().toString().trim().isEmpty())title.setText(CATEGORIES[i]);insert("["+date(System.currentTimeMillis())+"]\n"+t[i]);}).show();
    }
    private void duplicate(){if(!settleAudio()||!saveCurrent(false))return;JSONObject n=copy(current);put(n,"id",UUID.randomUUID().toString());put(n,"title",n.optString("title")+" (copie)");put(n,"createdAt",System.currentTimeMillis());put(n,"archived",false);if(plan(n)!=null){n.remove("planning");n.remove("agendaDate");n.remove("agendaTime");n.remove("agendaType");}if(journalType(n)>=0){put(n,"journalAt",System.currentTimeMillis());n.remove("journalSignature");}showEditor(n);dirty=true;scheduleSave();}
    private void delete(){
        if(blocked||locked||!settleAudio()||!saveCurrent(false))return;
        final String id=current.optString("id");
        new AlertDialog.Builder(this).setTitle("Mettre cette note à la corbeille ?").setMessage("La note, ses documents et ses médias resteront récupérables.").setNegativeButton("Annuler",null).setPositiveButton("Mettre à la corbeille",(d,w)->{
            handler.removeCallbacks(autoSave);if(trashNote(id))showHome();
        }).show();
    }
    private boolean trashNote(String id){
        if(blocked||locked)return false;
        for(int i=0;i<notes.size();i++){JSONObject n=notes.get(i);if(!id.equals(n.optString("id")))continue;
            JSONObject removed=copy(n);put(removed,"deletedAt",System.currentTimeMillis());notes.remove(i);trash.add(removed);
            if(persist()){securityEvent("Note placée en corbeille");toast("Note récupérable dans la corbeille");return true;}
            trash.remove(removed);notes.add(i,n);return false;
        }
        // A completely blank, unsaved editor has no committed note.
        return true;
    }
    private boolean restoreTrash(JSONObject n){
        if(blocked||locked||!trash.contains(n))return false;
        for(JSONObject active:notes)if(active.optString("id").equals(n.optString("id"))){toast("Identifiant déjà présent");return false;}
        JSONObject p=plan(n);
        if(p!=null&&"Vacation".equals(p.optString("kind"))){
            PlanningMath.Shift shift=PlanningMath.shift(p.optString("start"),p.optString("end"),p.optInt("break"));
            for(JSONObject active:notes){JSONObject other=plan(active);if(other==null||!"Vacation".equals(other.optString("kind")))continue;
                if(PlanningMath.overlap(PlanningMath.day(p.optString("day")),shift,PlanningMath.day(other.optString("day")),PlanningMath.shift(other.optString("start"),other.optString("end"),other.optInt("break")))){toast("Une vacation existante chevauche déjà cet horaire");return false;}
            }
        }
        JSONObject restored=copy(n);restored.remove("deletedAt");put(restored,"updatedAt",System.currentTimeMillis());int index=trash.indexOf(n);trash.remove(index);notes.add(restored);
        if(persist()){securityEvent("Note restaurée");toast("Note restaurée");return true;}
        notes.remove(restored);trash.add(index,n);return false;
    }
    private boolean purgeTrash(JSONObject item){
        if(blocked||locked)return false;
        ArrayList<JSONObject> before=new ArrayList<>(trash);
        if(item==null)trash.clear();else trash.remove(item);
        if(persist()){securityEvent(item==null?"Corbeille vidée":"Note supprimée de la corbeille");return true;}
        trash.clear();trash.addAll(before);return false;
    }
    private void openTrash(){
        if(blocked||locked){toast("Carnet indisponible");return;}
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(8),dp(12),dp(8));layout.setBackgroundColor(bg);
        layout.addView(label("Corbeille",24));layout.addView(label(trash.size()+" note(s) récupérable(s) · aucun effacement automatique",14));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        ArrayList<JSONObject> ordered=new ArrayList<>(trash);ordered.sort(Comparator.comparingLong((JSONObject n)->n.optLong("deletedAt")).reversed());
        for(JSONObject n:ordered){
            area.addView(label(n.optString("title")+" · "+date(n.optLong("deletedAt")),16));
            area.addView(label(n.optString("category")+" · "+n.optJSONArray("images").length()+" photo(s) · "+AudioTools.count(n)+" audio(s) · "+PdfAttachments.count(n)+" PDF",12));
            LinearLayout actions=horizontal();
            equal(actions,button("Restaurer la note",()->{if(restoreTrash(n)){dialog.dismiss();showHome();openTrash();}}));
            equal(actions,button("Supprimer définitivement",()->new AlertDialog.Builder(this).setTitle("Supprimer définitivement cette note ?").setMessage("Les données et pièces jointes seront retirées du carnet. Des sauvegardes antérieures peuvent encore les contenir.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(x,y)->{if(purgeTrash(n)){dialog.dismiss();showHome();openTrash();}}).show()));area.addView(actions);
        }
        if(ordered.isEmpty())area.addView(label("Corbeille vide",16));
        if(!ordered.isEmpty())layout.addView(button("Vider la corbeille",()->new AlertDialog.Builder(this).setTitle("Vider définitivement la corbeille ?").setMessage("Toutes les notes supprimées seront retirées du carnet, sans effacement physique garanti.").setNegativeButton("Annuler",null).setPositiveButton("Vider",(x,y)->{if(purgeTrash(null)){dialog.dismiss();showHome();openTrash();}}).show()));
        layout.addView(button("Fermer corbeille",dialog::dismiss));dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private String folderLabel(JSONObject n){String path=FolderTools.path(n);return path.isEmpty()?"Classer dans un dossier":"Dossier : "+path;}
    private boolean isFormation(JSONObject n){return !n.optBoolean("archived")&&("Formation".equals(n.optString("category"))||!FolderTools.folder(n).isEmpty());}
    private String[] availableFolders(){
        LinkedHashSet<String> names=new LinkedHashSet<>(Arrays.asList(FolderTools.DEFAULTS));
        for(JSONObject n:notes){String name=FolderTools.folder(n);if(!name.isEmpty())names.add(name);}
        return names.toArray(new String[0]);
    }
    private int folderColor(String folder){
        for(JSONObject n:notes)if(folder.equals(FolderTools.folder(n)))return FolderTools.color(n);
        return 0;
    }
    private void editFolder(){
        if(!editing||blocked||locked)return;
        hideKeyboard();
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(12));
        form.addView(label("Choisissez un dossier existant ou saisissez un nom personnalisé.",14));
        EditText folder=field("Nom du dossier",FolderTools.folder(current),false);
        EditText chapter=field("Sous-dossier / chapitre",FolderTools.chapter(current),false);
        folder.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(64)});
        chapter.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(64)});
        form.addView(folder);
        Spinner existing=new Spinner(this);ArrayList<String> choices=new ArrayList<>();choices.add("Choisir un dossier existant");choices.addAll(Arrays.asList(availableFolders()));
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,choices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);existing.setAdapter(adapter);existing.setContentDescription("Dossiers existants");form.addView(existing);
        form.addView(chapter);
        new AlertDialog.Builder(this).setTitle("Classer la note").setView(form).setNegativeButton("Annuler",null)
            .setNeutralButton("Retirer le classement",(dlg,i)->applyFolder("",""))
            .setPositiveButton("Classer",(dlg,i)->{String name=FolderTools.clean(folder.getText().toString());if(name.isEmpty()){toast("Nom de dossier requis");return;}applyFolder(name,FolderTools.clean(chapter.getText().toString()));}).create().show();
        existing.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> v,View item,int pos,long id){if(pos>0)folder.setText(choices.get(pos));}
            public void onNothingSelected(android.widget.AdapterView<?> v){}
        });
    }
    private void applyFolder(String name,String chapter){
        if(!editing||blocked||locked)return;
        JSONObject before=copy(current);
        if(!name.isEmpty()){
            for(String known:availableFolders())if(norm(known).equals(norm(name))){name=known;break;}
        }
        FolderTools.assign(current,name,chapter,folderColor(name));dirty=true;
        if(saveCurrent(false)){folderButton.setText(folderLabel(current));toast(name.isEmpty()?"Classement retiré":"Note classée");}
        else{current=before;dirty=true;folderButton.setText(folderLabel(current));}
    }
    private void chooseFolderColor(String folder,Runnable refresh){
        if(blocked||locked)return;
        new AlertDialog.Builder(this).setTitle("Couleur du dossier "+folder)
            .setSingleChoiceItems(FolderTools.COLOR_NAMES,folderColor(folder),(dlg,i)->{
                ArrayList<JSONObject> old=new ArrayList<>(notes);boolean changed=false;
                for(int j=0;j<notes.size();j++){JSONObject n=notes.get(j);if(folder.equals(FolderTools.folder(n))){JSONObject copy=copy(n);FolderTools.assign(copy,folder,FolderTools.chapter(copy),i);notes.set(j,copy);changed=true;}}
                if(changed&&!persist()){notes.clear();notes.addAll(old);toast("Couleur non enregistrée");}
                else if(!changed)toast("Classez une note avant de personnaliser la couleur");
                dlg.dismiss();refresh.run();
            }).setNegativeButton("Annuler",null).show();
    }
    private void toggleFormationMode(boolean active){
        if(!editing||locked||blocked||!settleAudio()||!saveCurrent(false))return;
        formationModeId=active?"":current.optString("id");formationAwake=false;
        hideKeyboard();showEditor(copy(current));
    }
    private void startFormationNote(){
        if(!roundAvailable())return;
        hideKeyboard();
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(12));
        EditText subject=field("Intitulé de la formation","",false);form.addView(subject);
        EditText folder=field("Dossier","Formations sur site",false);form.addView(folder);
        EditText chapter=field("Sous-dossier / chapitre","",false);form.addView(chapter);
        EditText location=field("Lieu / site (facultatif)","",false);form.addView(location);
        subject.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
        folder.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(64)});
        chapter.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(64)});
        location.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
        form.addView(label("Les notes restent dans le Calepin. Photos et enregistrements audio uniquement avec les autorisations nécessaires. Aucun enregistrement automatique du cours.",13));
        new AlertDialog.Builder(this).setTitle("Nouvelle formation sur site").setView(form).setNegativeButton("Annuler",null).setPositiveButton("Commencer la prise de notes",(d,w)->{
            if(!roundAvailable())return;
            JSONObject n=blank();String name=subject.getText().toString().trim();String f=FolderTools.clean(folder.getText().toString());
            put(n,"title",name.isEmpty()?"Formation du "+date(System.currentTimeMillis()):name);put(n,"category","Formation");
            put(n,"site",location.getText().toString().trim());put(n,"tags","formation sur site");
            if(f.isEmpty())f="Formations sur site";
            for(String known:availableFolders())if(norm(known).equals(norm(f))){f=known;break;}
            FolderTools.assign(n,f,FolderTools.clean(chapter.getText().toString()),folderColor(f));
            formationModeId=n.optString("id");formationAwake=false;showEditor(n);saveCurrent(false);
        }).show();
    }
    private void formationGuide(){showFolders(null,null);}
    private void showFolders(String folder,String chapter){
        hideKeyboard();
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView heading=label(folder==null?"Mes formations":chapter==null?folder:folder+" / "+chapter,24);heading.setTextColor(accent);layout.addView(heading);
        LinearLayout nav=horizontal();
        equal(nav,button("+ Note de cours",()->{if(blocked){toast("Stockage indisponible");return;}JSONObject n=blank();put(n,"category","Formation");if(folder!=null)FolderTools.assign(n,folder,chapter==null?"":chapter,folderColor(folder));dialog.dismiss();showEditor(n);}));
        equal(nav,button("Fermer formations",dialog::dismiss));layout.addView(nav);
        layout.addView(button("Formation sur site",()->{dialog.dismiss();startFormationNote();}));
        if(folder!=null){
            LinearLayout options=horizontal();
            equal(options,button("Retour aux dossiers",()->{dialog.dismiss();showFolders(chapter==null?null:folder,null);}));
            equal(options,button("Couleur du dossier",()->chooseFolderColor(folder,()->{dialog.dismiss();showFolders(folder,chapter);})));layout.addView(options);
        }
        ScrollView sc=new ScrollView(this);layout.addView(sc,new LinearLayout.LayoutParams(-1,0,1));LinearLayout entries=vertical();sc.addView(entries);
        ArrayList<JSONObject> matches=new ArrayList<>();
        for(JSONObject n:notes)if(isFormation(n)&&(folder==null||folder.equals(FolderTools.folder(n)))&&(chapter==null||chapter.equals(FolderTools.chapter(n))))matches.add(n);
        matches.sort((x,y)->Long.compare(y.optLong("updatedAt"),x.optLong("updatedAt")));
        entries.addView(button("Réviser mes cartes",()->{
            if(!roundAvailable())return;
            NoteCards cards=new NoteCards();
            for(JSONObject note:matches)cards.addNote(note.optString("title"),note.optString("content"));
            reviewCards(cards,chapter!=null?chapter:folder!=null?folder:"Mes formations");
        }));
        if(folder==null){
            entries.addView(label("Dossiers de formation",18));
            for(String name:availableFolders()){
                long count=matches.stream().filter(n->name.equals(FolderTools.folder(n))).count();
                Button item=button(name+" · "+count+" note(s)",()->{dialog.dismiss();showFolders(name,null);});
                item.setContentDescription("Dossier "+name);item.setTextColor(FolderTools.androidColor(folderColor(name),dark));entries.addView(item);
            }
        }else if(chapter==null){
            TreeSet<String> chapters=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for(JSONObject n:matches){String sub=FolderTools.chapter(n);if(!sub.isEmpty())chapters.add(sub);}
            if(!chapters.isEmpty())entries.addView(label("Sous-dossiers / chapitres",18));
            for(String sub:chapters){Button item=button(sub,()->{dialog.dismiss();showFolders(folder,sub);});item.setContentDescription("Chapitre "+sub);entries.addView(item);}
        }
        entries.addView(label(matches.size()+" note(s) de formation",16));
        if(matches.isEmpty())entries.addView(label("Aucune note de formation",14));
        for(JSONObject n:matches){
            Button item=button(n.optString("title","Note sans titre")+"\n"+(FolderTools.path(n).isEmpty()?"Non classée":FolderTools.path(n))+" · "+n.optJSONArray("images").length()+" photo(s)",()->{dialog.dismiss();showEditor(copy(n));});entries.addView(item);
        }
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    // Preserve legacy vacation metadata for Agenda, the notebook and backups.
    private static final String[] PLAN_KINDS={"Vacation","Congé","Repos","Échéance"};
    private JSONObject plan(JSONObject note){
        JSONObject p=note.optJSONObject("planning");if(p==null)return null;
        try{
            PlanningMath.day(p.getString("day"));
            String kind=p.getString("kind");if(!Arrays.asList(PLAN_KINDS).contains(kind))return null;
            if(kind.equals("Vacation"))PlanningMath.shift(p.getString("start"),p.getString("end"),p.getInt("break"));
            return p;
        }catch(Exception e){return null;}
    }
    private void copyPlanning(JSONObject from,JSONObject to){
        JSONObject p=plan(from);if(p==null)return;
        JSONObject clean=new JSONObject();String kind=p.optString("kind");
        put(clean,"kind",kind);put(clean,"day",p.optString("day"));
        if(kind.equals("Vacation")){put(clean,"start",p.optString("start"));put(clean,"end",p.optString("end"));put(clean,"break",p.optInt("break"));put(clean,"done",p.optBoolean("done"));}
        put(to,"planning",clean);put(to,"agendaDate",clean.optString("day"));put(to,"agendaTime",kind.equals("Vacation")?clean.optString("start"):"");put(to,"agendaType",kind.equals("Vacation")?"Service":"Personnel");
    }
    private String planningSummary(JSONObject n){
        JSONObject p=plan(n);if(p==null)return "";
        String kind=p.optString("kind");
        String detail=kind+" · "+p.optString("day");
        if(kind.equals("Vacation")){
            PlanningMath.Shift shift=PlanningMath.shift(p.optString("start"),p.optString("end"),p.optInt("break"));
            detail+=" · "+p.optString("start")+"–"+p.optString("end")+(shift.overnight?" (+1 j)":"")+" · "+PlanningMath.hours(shift.net)+" net · "+(p.optBoolean("done")?"Effectuée":"Prévue");
        }
        return detail;
    }
    private static final String[] JOURNAL_TYPES={"Prise de service","Fin de service","Ronde","Anomalie","Intervention","Consigne","Relève"};
    // Preserve legacy event metadata and signatures on ordinary notes and CSP imports.
    private int journalType(JSONObject n){
        String type=n.optString("journalType","");
        for(int i=0;i<JOURNAL_TYPES.length;i++)if(JOURNAL_TYPES[i].equals(type))return i;
        return -1;
    }
    private void journalSignature(){
        if(!editing||blocked||locked||journalType(current)<0)return;
        hideKeyboard();
        final String id=current.optString("id");
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(12),dp(8),dp(12),dp(8));
        layout.addView(label("Signature manuscrite",23));
        layout.addView(label("Signature personnelle graphique, non certifiée. Les notes restent modifiables.",13));
        InkPage page=new InkPage(this,InkPage.clean(current.optJSONArray("journalSignature")),dark);
        layout.addView(page,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout actions=horizontal();equal(actions,button("Annuler trait",page::undo));equal(actions,button("Effacer",page::clear));layout.addView(actions);
        LinearLayout done=horizontal();equal(done,button("Annuler",dialog::dismiss));equal(done,button("Enregistrer la signature",()->{
            if(!editing||!id.equals(current.optString("id")))return;
            JSONObject before=copy(current);put(current,"journalSignature",page.snapshot());dirty=true;
            if(saveCurrent(false)){dialog.dismiss();showEditor(copy(current));toast("Signature enregistrée");}
            else{current=before;dirty=true;}
        }));layout.addView(done);
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    private void reportGuide(){
        if(blocked){toast("Stockage indisponible");return;}
        final String[] names={"Ronde de sécurité","Anomalie technique","Incident / intervention","Assistance à personne","Prise ou relève de service","Compte rendu de formation"};
        final String[] cats={"Ronde","Anomalie","Intervention","Intervention","Relève","Formation"};
        final String[] models={
            "Secteur :\nDébut / fin :\nPoints vérifiés :\nConstats factuels :\nAnomalies et signalements :\nSuites :",
            "Lieu / équipement :\nHeure du constat :\nAnomalie observée :\nMesures prises selon consignes :\nService prévenu :\nSuivi :",
            "Lieu et heure :\nFaits constatés personnellement :\nInformations rapportées par des tiers (à distinguer) :\nActions et alertes :\nConsignes reçues :\nTransmission et suites :",
            "Lieu et heure :\nDanger constaté :\nProtection mise en place :\nSecours alertés et heure :\nAssistance selon formation / instructions :\nTransmission aux secours :",
            "Date et horaires :\nConsignes reçues :\nÉquipements et points de vigilance :\nÉvénements en cours :\nTransmission :",
            "Formation / chapitre :\nDate :\nObjectifs :\nPoints essentiels :\nQuestions à revoir :\nSupports et photos :"
        };
        new AlertDialog.Builder(this).setTitle("Rapports et modèles").setItems(names,(dialog,i)->{
            JSONObject n=blank();put(n,"title",names[i]);put(n,"category",cats[i]);put(n,"content",models[i]);showEditor(n);
        }).setNegativeButton("Fermer",null).show();
    }
    private Set<String> libraryFavorites(){return new HashSet<>(getSharedPreferences("ssiap-library",MODE_PRIVATE).getStringSet("favorites",Collections.emptySet()));}
    private File aiModel(){return new File(getFilesDir(),"ssiap-model.litertlm");}
    private boolean aiCompatible(){for(String abi:android.os.Build.SUPPORTED_ABIS)if("arm64-v8a".equals(abi))return true;return false;}
    private String aiMode(){String mode=getPreferences(0).getString("aiBackendMode","auto");return Arrays.asList("auto","cpu","gpu").contains(mode)?mode:"auto";}
    private String aiName(){return getPreferences(0).getString("aiModelName","");}
    private String aiStatus(){
        File f=aiModel();if(!aiCompatible())return "Recherche documentaire · moteur IA ARM64 indisponible";
        if(!f.isFile())return "Aucun modèle IA installé · recherche documentaire disponible";
        return "Modèle local installé · "+mib(f.length())+" · "+aiMode().toUpperCase(Locale.ROOT)+" ("+AiBackendPolicy.order(aiMode(),aiName(),f.length())[0]+" en premier)";
    }
    private void testLocalAi(){
        if(aiBusy||locked||!aiCompatible()||!aiModel().isFile()){toast("Modèle absent, incompatible ou traitement en cours");return;}
        aiBusy=true;String mode=aiMode(),name=aiName();File model=aiModel();
        android.app.ActivityManager am=(android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE);
        android.app.ActivityManager.MemoryInfo mem=new android.app.ActivityManager.MemoryInfo();if(am!=null)am.getMemoryInfo(mem);
        String device="LiteRT-LM 0.18.0 · Android "+android.os.Build.VERSION.RELEASE+" · "+android.os.Build.MODEL+"\nRAM disponible avant essai : "+mib(mem.availMem)+" / "+mib(mem.totalMem)+"\nModèle : "+mib(model.length())+"\nMode : "+mode+"\n";
        android.app.ProgressDialog progress=new android.app.ProgressDialog(this);progress.setMessage("Test réel du modèle local…");progress.setCancelable(false);progress.show();
        new Thread(()->{
            String report;
            try{
                SsiapLocalEngine.Result result=SsiapLocalEngine.answer(getApplicationContext(),model,"Réponds uniquement en français : Bonjour.",mode,name);
                report=device+"\nInférence réussie · "+result.getBackend()+" · "+result.getElapsedMs()+" ms\nRéponse : "+result.getText()+"\n"+result.getAttempts();
            }catch(Exception|LinkageError|OutOfMemoryError e){report=device+"\nÉchec : "+SsiapTutor.clip(e.getMessage(),2200);}
            final String result=report;runOnUiThread(()->{
                aiBusy=false;if(isFinishing()||isDestroyed())return;progress.dismiss();
                new AlertDialog.Builder(this).setTitle("Diagnostic du moteur IA").setMessage(result).setNegativeButton("Fermer",null).setNeutralButton("Copier le diagnostic",(a,b)->{
                    android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb!=null)cb.setPrimaryClip(android.content.ClipData.newPlainText("Diagnostic SSIAP",result));
                }).show();
            });
        },"ssiap-ai-test").start();
    }
    private void openModelLink(String url){
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("Navigateur indisponible");}
    }
    private void aiSettings(){
        if(locked||aiBusy){toast("Traitement en cours");return;}
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(8));form.addView(label(aiStatus(),14));
        form.addView(label("Importez un vrai modèle .litertlm compatible avec LiteRT-LM (ARM64). Le modèle n’est pas inclus dans l’APK ni dans Backup Pro. Plusieurs Go de stockage et de RAM peuvent être nécessaires.",13));
        String[] modes={"auto","gpu","cpu"};
        Spinner backend=spinner(new String[]{"Automatique (recommandé)","GPU puis CPU","CPU uniquement"},Arrays.asList(modes).indexOf(aiMode()),"Mode du moteur IA");form.addView(backend);
        form.addView(button("Appliquer le mode IA",()->{getPreferences(0).edit().putString("aiBackendMode",modes[backend.getSelectedItemPosition()]).apply();toast("Mode enregistré : "+aiMode());}));
        form.addView(button("Tester le moteur IA",this::testLocalAi));
        form.addView(label("1. Télécharger un modèle (navigateur externe)",16));
        form.addView(button("Télécharger Gemma 4 E2B GPU · 2,34 Go",()->openModelLink("https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it-gpu.litertlm?download=true")));
        form.addView(label("Fichier : gemma-4-E2B-it-gpu.litertlm. Le mode automatique privilégie GPU pour ce modèle. Prévoyez environ 5 Go libres pour le téléchargement et la copie.",12));
        form.addView(button("Gemma 3 270M léger · 304 Mo",()->openModelLink("https://huggingface.co/litert-community/gemma-3-270m-it")));
        form.addView(label("Connectez-vous à Hugging Face et acceptez les conditions, puis choisissez gemma3-270m-it-q8.litertlm dans Files. Choisissez le mode automatique ou CPU pour le premier essai.",12));
        form.addView(label("2. Revenez ici après le téléchargement. Sélectionnez le fichier .litertlm dans Téléchargements. N’utilisez pas les fichiers .task ou GGUF. Aucun téléchargement automatique. La compatibilité reste à tester.",13));
        form.addView(button("Importer un modèle .litertlm",()->{if(!aiCompatible()){toast("Moteur IA réservé aux appareils ARM64");return;}pick(PICK_AI_MODEL,"*/*");}));
        form.addView(button("Supprimer le modèle",()->new AlertDialog.Builder(this).setTitle("Supprimer le modèle local ?").setMessage("Les notes et QCM sont conservés.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(a,b)->{if(!aiBusy){File f=aiModel();if(!f.exists()||f.delete()){getPreferences(0).edit().remove("aiModelName").apply();toast("Modèle supprimé");}else toast("Suppression impossible");}}).show()));
        ScrollView scroll=new ScrollView(this);scroll.addView(form);new AlertDialog.Builder(this).setTitle("Moteur IA local").setView(scroll).setPositiveButton("Fermer",null).show();
    }
    private void importAiModel(Uri uri){
        if(locked||aiBusy||!aiCompatible())return;
        aiBusy=true;
        android.app.ProgressDialog progress=new android.app.ProgressDialog(this);progress.setMessage("Copie du modèle local…");progress.setCancelable(false);progress.show();
        new Thread(()->{
            File temp=new File(getFilesDir(),"ssiap-model-import.tmp");String message;
            try{
                String name="";long declared=-1;
                try(android.database.Cursor cursor=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME,android.provider.OpenableColumns.SIZE},null,null,null)){
                    if(cursor!=null&&cursor.moveToFirst()){name=cursor.getString(0);if(!cursor.isNull(1))declared=cursor.getLong(1);}
                }
                long max=4500000000L,reserve=256L*StorageBudget.MIB;
                if(name==null||!name.toLowerCase(Locale.ROOT).endsWith(".litertlm")||declared>max||(declared>0&&getFilesDir().getUsableSpace()<declared+reserve))throw new IOException("Format ou espace");
                if(temp.exists()&&!temp.delete())throw new IOException("Fichier temporaire");
                long total=0;try(InputStream in=getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(temp)){
                    if(in==null)throw new IOException("Flux");
                    byte[] buf=new byte[128*1024];int n;while((n=in.read(buf))!=-1){total+=n;if(total>max||getFilesDir().getUsableSpace()<reserve)throw new IOException("Taille ou espace");out.write(buf,0,n);}out.getFD().sync();
                }
                if(total<1000000L||(declared>0&&declared!=total))throw new IOException("Taille");
                // Atomic replacement on the same filesystem; preserve old model on copy failure.
                java.nio.file.Files.move(temp.toPath(),aiModel().toPath(),java.nio.file.StandardCopyOption.ATOMIC_MOVE,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                getPreferences(0).edit().putString("aiModelName",name).putString("aiBackendMode","auto").apply();
                message="Modèle importé. Mode automatique : "+AiBackendPolicy.order("auto",name,total)[0]+" en premier. Lancez le test du moteur.";
            }catch(Exception|OutOfMemoryError e){temp.delete();message="Import impossible : fichier .litertlm, mémoire ou espace insuffisant. Modèle précédent conservé.";}
            final String result=message;runOnUiThread(()->{aiBusy=false;if(!isFinishing()&&!isDestroyed()){progress.dismiss();toast(result);}});
        },"ssiap-model-import").start();
    }
    void openTutor(String initial,String context){
        if(locked||blocked){toast("Carnet indisponible");return;}
        if(tutorDialog!=null&&tutorDialog.isShowing())return;
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);tutorDialog=dialog;
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(8),dp(12),dp(8));layout.setBackgroundColor(bg);
        TextView heading=label("SSIAP Intelligence",23);heading.setTextColor(accent);layout.addView(heading);
        TextView status=label(aiStatus(),13);layout.addView(status);
        layout.addView(label("Assistant pédagogique · pas une consigne d’intervention ni un avis réglementaire. Sources et texte généré sont distincts.",13));
        if(!context.isEmpty())layout.addView(label("Contexte volontaire : "+SsiapTutor.clip(context,180),12));
        EditText question=field("Votre question SSIAP",initial,false);question.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(350)});layout.addView(question);
        LinearLayout controls=horizontal();equal(controls,button("Moteur IA local",this::aiSettings));equal(controls,button("Fermer assistant",dialog::dismiss));layout.addView(controls);
        LinearLayout actions=horizontal();layout.addView(actions);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        TextView output=label("",16);output.setTextIsSelectable(true);
        final String[] lastExchange={""};
        final String[] currentAnswer={""};
        Runnable search=()->{
            if(aiBusy){toast("Traitement en cours");return;}
            String value=question.getText().toString().trim();if(value.isEmpty()){toast("Saisissez une question");return;}
            List<SsiapLibrary.Sheet> matches=SsiapTutor.find(value);
            area.removeAllViews();area.addView(label("Recherche documentaire · "+matches.size()+" fiche(s)",18));
            List<SsiapRegulations.Entry> refs=SsiapRegulations.findArticles(value);
            for(SsiapRegulations.Entry e:refs){area.addView(label(e.code+" — "+e.title+"\n"+e.summary,16));area.addView(button("Source réglementaire : "+e.code,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(e.url)));}catch(Exception ex){toast("Navigateur indisponible");}}));}
            if(matches.isEmpty())area.addView(label("Aucune fiche correspondante. Essayez SSI, SDI, évacuation, ERP, IGH ou extincteur.",14));
            for(SsiapLibrary.Sheet sheet:matches){area.addView(label(sheet.asText(),15));area.addView(button("Source : "+sheet.reference,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(sheet.url)));}catch(Exception e){toast("Navigateur indisponible");}}));}
            currentAnswer[0]="";if(!matches.isEmpty()){currentAnswer[0]=matches.get(0).summary;area.addView(button("Lire la fiche à voix haute",()->speakTutor(matches.get(0).summary)));}
        };
        equal(actions,button("Rechercher les fiches",search));
        equal(actions,button("Interroger l’IA locale",()->{
            String value=question.getText().toString().trim();if(value.isEmpty()){toast("Saisissez une question");return;}
            if(aiBusy){toast("Traitement en cours");return;}if(!aiCompatible()||!aiModel().isFile()){toast("Importez d’abord un modèle compatible");status.setText(aiStatus());return;}
            List<SsiapLibrary.Sheet> matches=SsiapTutor.find(value);
            List<SsiapRegulations.Entry> refs=SsiapRegulations.findArticles(value);
            String prompt=SsiapTutor.prompt(value,context,matches,lastExchange[0])+SsiapRegulations.promptSources(refs);
            area.removeAllViews();area.addView(label("Réponse générée localement · à vérifier",18));output.setText("Analyse en cours…");area.addView(output);
            area.addView(label("Fiches documentaires proposées (non générées)",14));
            for(SsiapRegulations.Entry e:refs)area.addView(button("Source réglementaire : "+e.code,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(e.url)));}catch(Exception ex){toast("Navigateur indisponible");}}));
            if(matches.isEmpty()&&refs.isEmpty())area.addView(label("Aucune fiche correspondante : la réponse IA ne sera pas documentée.",13));
            for(SsiapLibrary.Sheet sheet:matches)area.addView(button(sheet.title+" · "+sheet.reference,()->new AlertDialog.Builder(this).setTitle(sheet.title).setMessage(sheet.asText()).setPositiveButton("Fermer",null).show()));
            currentAnswer[0]="";aiBusy=true;status.setText("Inférence locale en cours");String mode=aiMode(),name=aiName();File model=aiModel();
            new Thread(()->{
                String answer;boolean success;
                try{SsiapLocalEngine.Result response=SsiapLocalEngine.answer(getApplicationContext(),model,prompt,mode,name);answer="Moteur : "+response.getBackend()+" · "+response.getElapsedMs()+" ms\n\n"+response.getText();success=true;}
                catch(Exception|LinkageError|OutOfMemoryError e){answer="IA indisponible : "+SsiapTutor.clip(e.getMessage(),2000)+". Vérifiez le modèle, la RAM et le moteur CPU/GPU. La recherche documentaire reste disponible.";success=false;}
                final String result=answer;final boolean ok=success;
                runOnUiThread(()->{aiBusy=false;if(isFinishing()||isDestroyed()||!dialog.isShowing())return;status.setText(aiStatus());output.setText(result);
                    if(ok){currentAnswer[0]=result;lastExchange[0]=SsiapTutor.clip(value+" : "+result,240);
                        area.addView(button("Lire la réponse",()->speakTutor(result)));
                        area.addView(button("Copier la fiche IA",()->{android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb!=null){cb.setPrimaryClip(android.content.ClipData.newPlainText("Fiche IA à vérifier","Réponse générée, à vérifier :\n"+result));toast("Fiche copiée");}}));
                    }
                });
            },"ssiap-inference").start();
        }));
        layout.setFocusableInTouchMode(true);layout.requestFocus();dialog.setContentView(layout);
        dialog.setOnDismissListener(x->{if(tutorTts!=null)tutorTts.stop();if(tutorDialog==dialog)tutorDialog=null;});
        dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void speakTutor(String text){
        if(tutorTts==null){tutorTts=new android.speech.tts.TextToSpeech(this,code->{
            if(code==android.speech.tts.TextToSpeech.SUCCESS&&tutorTts!=null){tutorTtsReady=true;if((tutorDialog!=null&&tutorDialog.isShowing())||(oralSpeechDialog!=null&&oralSpeechDialog.isShowing())||(collectiveQuestionDialog!=null&&collectiveQuestionDialog.isShowing())||(smartSpeechDialog!=null&&smartSpeechDialog.isShowing()))speakTutor(text);}else toast("Voix Android indisponible");
        });return;}
        if(!tutorTtsReady){toast("Initialisation de la voix");return;}
        Set<android.speech.tts.Voice> voices=tutorTts.getVoices();
        if(voices!=null)for(android.speech.tts.Voice voice:voices)if("fr".equals(voice.getLocale().getLanguage())&&!voice.isNetworkConnectionRequired()){
            if(tutorTts.setVoice(voice)==android.speech.tts.TextToSpeech.SUCCESS){tutorTts.speak(SsiapTutor.clip(text,3500),android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"ssiap-tutor");return;}
        }
        toast("Installez une voix française hors connexion dans Android");
    }

    private ExpertExamModule expertExam;
    private void openExpertExam(){if(!roundAvailable())return;if(expertExam==null)expertExam=new ExpertExamModule(this);expertExam.open();}
    void expertTerrain(){openTerrainAcademy();}
    void expertOral(){openOralAcademy();}
    void expertPc(){openPcSimulator();}
    void expertSsi(){openSsiQcm();}
    void expertQcm(){openAcademy();}
    void expertRegulations(){showSsiapRegulations();}
    // Legacy round data remains available to portable backup, without a UI entry point.
    boolean roundAvailable(){return !locked&&!blocked&&!isFinishing()&&!isDestroyed();}
    boolean roundDark(){return dark;}
    boolean roundPrivacy(){return privacyEnabled();}
    int roundBg(){return bg;}
    int roundFg(){return fg;}
    int roundAccent(){return accent;}
    void roundNote(String heading,String kind,String report){
        if(!roundAvailable())return;
        JSONObject n=blank();put(n,"title",heading);put(n,"category",kind);put(n,"tags","rondes-pro personnel");put(n,"content",report);
        showEditor(n);
    }
    private Map<String,Integer> ssiQcmProgress(){
        Map<String,Integer> result=new HashMap<>();
        Map<String,?> all=getSharedPreferences("ssiap-ssi-simulator",MODE_PRIVATE).getAll();
        for(SsiProQcm.Question q:SsiProQcm.DATA){String key=SsiProQcm.key(q);Object v=all.get(key);if(v instanceof Integer&&((Integer)v==1||(Integer)v==2))result.put(key,(Integer)v);}
        return result;
    }
    private void showSsiQcmProgress(){
        if(!roundAvailable())return;
        Map<String,Integer> progress=ssiQcmProgress();
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Progression SSI Pro QCM");layout.addView(button("Fermer progression SSI",d::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        area.addView(label("Dernière réponse de chaque question dans une série terminée. Ce suivi n'est pas une mesure d'aptitude pratique.",14));
        for(String scenario:SsiProQcm.SCENARIOS){
            int ok=SsiProQcm.count(progress,2,scenario),wrong=SsiProQcm.count(progress,1,scenario),unseen=SsiProQcm.count(progress,0,scenario);
            LinearLayout panel=professionalPanel();professionalHeading(panel,scenario);
            panel.addView(label(ok+" juste(s) · "+wrong+" à revoir · "+unseen+" non vue(s)",14));
            ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(ok+wrong+unseen);bar.setProgress(ok);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));panel.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));area.addView(panel);
        }
        finishCollectiveDialog(d,layout);
    }
    private void openSsiQcm(){
        if(!roundAvailable())return;
        hideKeyboard();
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"SSI Pro QCM");layout.addView(button("Fermer SSI Pro QCM",d::dismiss));
        ScrollView sc=new ScrollView(this);layout.addView(sc,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();sc.addView(area);
        area.addView(label(SsiProQcm.SCENARIOS.length+" scénarios · "+SsiProQcm.DATA.length+" questions · hors connexion",18));area.addView(label(SsiProQcm.NOTICE,13));
        Map<String,Integer> progress=ssiQcmProgress();
        int mastered=SsiProQcm.count(progress,2,null),weak=SsiProQcm.count(progress,1,null),unseen=SsiProQcm.count(progress,0,null);
        LinearLayout overview=professionalPanel();professionalHeading(overview,"Mon suivi de révision");
        overview.addView(label(mastered+"/"+SsiProQcm.DATA.length+" dernières réponses justes",17));
        overview.addView(label(weak+" à revoir · "+unseen+" non vue(s)",14));
        ProgressBar coverage=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);coverage.setMax(SsiProQcm.DATA.length);coverage.setProgress(mastered);coverage.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));overview.addView(coverage,new LinearLayout.LayoutParams(-1,dp(8)));
        overview.addView(button("Progression par scénario",this::showSsiQcmProgress));
        overview.addView(label("Révision intelligente : erreurs en priorité, puis questions non vues et enfin consolidation des acquis.",14));
        overview.addView(button("Série intelligente — 10 questions",()->{List<SsiProQcm.Question> list=SsiProQcm.smartSeries(ssiQcmProgress(),10,new Random());d.dismiss();showSsiQcmSession(new SsiProQcm.Session(list),false);}));
        Button weakBtn=button("Mes points faibles — "+weak+" questions",()->{List<SsiProQcm.Question> list=SsiProQcm.review(ssiQcmProgress(),1);if(list.isEmpty())return;d.dismiss();showSsiQcmSession(new SsiProQcm.Session(list),false);});weakBtn.setEnabled(weak>0);overview.addView(weakBtn);
        Button fresh=button("Questions non vues — "+unseen,()->{List<SsiProQcm.Question> list=SsiProQcm.review(ssiQcmProgress(),0);if(list.isEmpty())return;Collections.shuffle(list);d.dismiss();showSsiQcmSession(new SsiProQcm.Session(new ArrayList<>(list.subList(0,Math.min(20,list.size())))),false);});fresh.setEnabled(unseen>0);overview.addView(fresh);area.addView(overview);
        area.addView(label("Une ou plusieurs réponses selon la question. Toutes les réponses attendues et aucune réponse fausse : 1 point. Pas de demi-point. Note indicative sur 20.",15));
        CheckBox exam=new CheckBox(this);exam.setText("Mode examen — correction finale");exam.setTextColor(fg);area.addView(exam);
        for(int n:new int[]{10,20,30,45,60})area.addView(button("Série aléatoire — "+n+" questions",()->{boolean e=exam.isChecked();d.dismiss();showSsiQcmSession(new SsiProQcm.Session(SsiProQcm.series(-1,n,new Random())),e);}));
        area.addView(button("Historique SSI",this::showSsiHistory));
        professionalHeading(area,"Choisir un scénario");
        for(int i=0;i<SsiProQcm.SCENARIOS.length;i++){final int id=i;area.addView(button(SsiProQcm.SCENARIOS[i]+" — 3 questions",()->{boolean e=exam.isChecked();d.dismiss();showSsiQcmSession(new SsiProQcm.Session(SsiProQcm.series(id,3,new Random())),e);}));}
        area.addView(button("Ressource pédagogique INRS — incendie",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(SsiProQcm.SOURCE)));}catch(Exception e){toast("Navigateur indisponible");}}));
        finishCollectiveDialog(d,layout);
    }
    private void showSsiHistory(){
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-ssi-simulator",MODE_PRIVATE);StringBuilder out=new StringBuilder();
        try{JSONArray h=new JSONArray(prefs.getString("history","[]"));for(int i=h.length()-1;i>=0;i--)out.append(h.optString(i)).append("\n\n");}catch(JSONException ignored){}
        new AlertDialog.Builder(this).setTitle("Historique SSI").setMessage(out.length()==0?"Aucune série SSI terminée":out.toString()).setPositiveButton("Fermer",null).show();
    }
    private void showSsiQcmSession(SsiProQcm.Session session,boolean exam){
        if(!roundAvailable())return;
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"SSI Pro QCM");
        TextView progress=label("",18);layout.addView(progress);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(session.total());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));layout.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
        Button quit=button("Quitter la série SSI",()->{if(session.finished()){d.dismiss();openSsiQcm();}else new AlertDialog.Builder(this).setTitle("Quitter la série ?").setMessage("La série non terminée ne sera pas enregistrée.").setNegativeButton("Continuer",null).setPositiveButton("Quitter",(x,w)->{d.dismiss();openSsiQcm();}).show();});layout.addView(quit);
        ScrollView sc=new ScrollView(this);layout.addView(sc,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();sc.addView(area);
        final Runnable[] render={null};final boolean[] saved={false};
        render[0]=()->{
            area.removeAllViews();bar.setProgress(session.answeredCount());
            if(session.finished()){
                progress.setText("Bilan SSI Pro QCM");quit.setText("Retour SSI Pro QCM");
                String result=String.format(Locale.FRANCE,"Résultat : %d/%d · %.1f/20",session.correct(),session.total(),session.grade());
                if(!saved[0]){
                    saved[0]=true;
                    android.content.SharedPreferences prefs=getSharedPreferences("ssiap-ssi-simulator",MODE_PRIVATE);
                    JSONArray h=new JSONArray();try{JSONArray old=new JSONArray(prefs.getString("history","[]"));for(int i=Math.max(0,old.length()-49);i<old.length();i++)h.put(old.optString(i));}catch(JSONException ignored){}
                    h.put(new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE).format(new Date())+" · SSI Pro QCM · "+result);
                    android.content.SharedPreferences.Editor editor=prefs.edit().putString("history",h.toString());
                    for(Map.Entry<String,Integer> entry:session.updates().entrySet())editor.putInt(entry.getKey(),entry.getValue());
                    if(!editor.commit())toast("Historique et progression non enregistrés");
                }
                area.addView(label(result,23));area.addView(label("Score indicatif : une question juste = un point. Aucune pénalité supplémentaire.",14));
                for(String name:SsiProQcm.SCENARIOS)if(session.totalFor(name)>0)area.addView(label(name+" : "+session.correctFor(name)+"/"+session.totalFor(name),15));
                List<SsiProQcm.Question> mistakes=session.mistakes();area.addView(label(mistakes.size()+" question(s) à revoir",16));
                if(!mistakes.isEmpty())area.addView(button("Rejouer mes erreurs — "+mistakes.size()+" questions",()->{d.dismiss();showSsiQcmSession(new SsiProQcm.Session(mistakes),false);}));
                final String report=result+"\n\n"+session.report()+"\n"+SsiProQcm.NOTICE;
                area.addView(button("Enregistrer le bilan dans le Calepin",()->{if(!roundAvailable())return;JSONObject n=blank();put(n,"title","SSI Pro QCM — "+date(System.currentTimeMillis()));put(n,"category","Formation");put(n,"tags","SSI Pro QCM correction");put(n,"content",report);FolderTools.assign(n,"SSIAP 2","SSI Pro QCM",folderColor("SSIAP 2"));d.dismiss();showEditor(n);}));
                professionalHeading(area,"Correction détaillée");
                for(int i=0;i<session.total();i++){LinearLayout panel=professionalPanel();panel.addView(label(session.correction(i),15));area.addView(panel);}
                sc.post(()->sc.scrollTo(0,0));return;
            }
            final int index=session.position();SsiProQcm.Question q=session.current();
            progress.setText("Question "+(index+1)+"/"+session.total()+(exam?" · Examen":" · Score "+session.correct()+"/"+session.answeredCount()));
            LinearLayout context=professionalPanel();professionalHeading(context,q.scenario);context.addView(label(q.context,16));area.addView(context);
            area.addView(label(q.prompt,20));area.addView(label(q.multiple()?"Plusieurs réponses attendues":"Une seule réponse attendue",14));
            LinearLayout answers=vertical();area.addView(answers);final int[] mask={0};
            ArrayList<CompoundButton> controls=new ArrayList<>();
            RadioGroup radio=new RadioGroup(this);radio.setOrientation(RadioGroup.VERTICAL);
            if(!q.multiple())answers.addView(radio);
            for(int i=0;i<q.choices.length;i++){
                final int bit=1<<i;
                CompoundButton option=q.multiple()?new CheckBox(this):new RadioButton(this);
                option.setId(View.generateViewId());option.setText(q.choices[i]);option.setTextColor(fg);option.setTextSize(16);option.setPadding(dp(8),dp(8),dp(8),dp(8));option.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
                controls.add(option);
                if(q.multiple())answers.addView(option);else radio.addView(option);
                option.setOnCheckedChangeListener((v,on)->{if(q.multiple()){if(on)mask[0]|=bit;else mask[0]&=~bit;}else if(on)mask[0]=bit;});
            }
            TextView feedback=label("",15);area.addView(feedback);
            Button next=button("Question suivante",()->{if(session.position()!=index||!session.answered())return;session.next();render[0].run();});next.setEnabled(false);
            Button validate=button("Valider ma réponse",()->{
                if(session.position()!=index||session.answered())return;
                if(mask[0]==0){toast("Sélectionnez une réponse.");return;}
                boolean ok=session.answer(mask[0]);for(CompoundButton c:controls)c.setEnabled(false);
                if(!exam){feedback.setBackground(panel(dark?(ok?0xFF14352E:0xFF41252A):(ok?0xFFE0F4E9:0xFFFCE5E5),outline,12));feedback.setPadding(dp(10),dp(8),dp(10),dp(8));feedback.setText(session.correction(index));}
                else feedback.setText("Réponse enregistrée. Correction en fin de série.");
                bar.setProgress(session.answeredCount());
                if(!exam)progress.setText("Question "+(index+1)+"/"+session.total()+" · Score "+session.correct()+"/"+session.answeredCount());
                next.setEnabled(true);
            });
            area.addView(validate);area.addView(next);area.addView(label(SsiProQcm.NOTICE,13));sc.post(()->sc.scrollTo(0,0));
        };
        render[0].run();finishCollectiveDialog(d,layout);
    }
    private android.content.SharedPreferences terrainStore(){
        return getSharedPreferences("terrain-academy-v1",MODE_PRIVATE);
    }
    private TerrainAcademy.Progress terrainProgress(){
        return new TerrainAcademy.Progress(terrainStore().getAll());
    }
    private void terrainMeter(LinearLayout parent,TerrainAcademy.Progress stats,int level){
        int ok=stats.passed(level),miss=stats.missed(level),total=ok+miss+stats.remaining(level);
        TextView row=label("SSIAP "+level+"    ·    "+ok+" / "+total+" réussis    ·    "+miss+" à revoir",15);
        parent.addView(row);
        ProgressBar meter=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        meter.setMax(total);meter.setProgress(ok);meter.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        meter.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(outline));
        meter.setContentDescription("SSIAP "+level+" · "+ok+" réussis sur "+total);
        parent.addView(meter,new LinearLayout.LayoutParams(-1,dp(8)));
    }
    private Button workshopButton(Workshops.Mode mode){
        return button(mode.title+" · "+mode.cards().length+" exercices",()->{
            if(roundAvailable())new WorkshopUi(mode).open();
        });
    }

    private final class WorkshopUi {
        final Workshops.Mode mode;
        final android.content.SharedPreferences prefs;
        final android.app.Dialog dialog=new android.app.Dialog(NativeCalepinActivity.this,
                dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        final ScrollView sc=new ScrollView(NativeCalepinActivity.this);
        final LinearLayout content=vertical();
        final TextView status=label("",15);
        final Button back=button("",this::goBack);
        final Random rng=new Random();
        List<Workshops.Card> series;
        int index,score;
        boolean answered;
        WorkshopUi(Workshops.Mode mode){
            this.mode=mode;
            prefs=getSharedPreferences("ateliers-"+mode.name(),MODE_PRIVATE);
        }
        void open(){
            LinearLayout root=vertical();
            root.setBackgroundColor(bg);
            root.setPadding(dp(12),dp(8),dp(12),dp(8));
            LinearLayout nav=horizontal();
            nav.setGravity(Gravity.CENTER_VERTICAL);
            TextView title=label(mode.title,19);title.setTextColor(accent);
            nav.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            nav.addView(back,new LinearLayout.LayoutParams(-2,-2));
            root.addView(nav);root.addView(status);
            sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
            dialog.setOnKeyListener((d,key,event)->{
                if(key!=android.view.KeyEvent.KEYCODE_BACK)return false;
                if(event.getAction()==android.view.KeyEvent.ACTION_UP&&!event.isCanceled())goBack();
                return true;
            });
            home();finishCollectiveDialog(dialog,root);
        }
        void goBack(){if(series==null)dialog.dismiss();else home();}
        void clear(){content.removeAllViews();sc.scrollTo(0,0);}
        void home(){
            series=null;clear();back.setText("Fermer l’atelier");
            Map<String,?> results=prefs.getAll();
            int ok=0,bad=0;
            for(Workshops.Card card:mode.cards()){
                if(Boolean.TRUE.equals(results.get(card.id)))ok++;
                if(Boolean.FALSE.equals(results.get(card.id)))bad++;
            }
            status.setText("Réussis "+ok+"  ·  À revoir "+bad+"  ·  À découvrir "+(mode.cards().length-ok-bad));
            content.addView(label(mode.intro,16));
            Button quick=button("Série de 5 exercices",()->start(Workshops.series(mode,results,false,5,rng)));
            styleHomeButton(quick,true,false);content.addView(quick);
            content.addView(label("Priorité aux erreurs puis aux exercices inédits. Chaque réponse validée est mémorisée sur cet appareil.",14));
            if(bad>0)content.addView(button("Revoir mes erreurs · "+bad,
                    ()->start(Workshops.series(mode,results,true,mode.cards().length,rng))));
            content.addView(button("Série complète",()->start(Workshops.series(mode,results,false,mode.cards().length,rng))));
            professionalHeading(content,"Choisir un exercice");
            for(Workshops.Card c:mode.cards()){
                String state=!results.containsKey(c.id)?"À découvrir":Boolean.TRUE.equals(results.get(c.id))?"Réussi":"À revoir";
                Button tile=button(c.title+"\n"+state,()->start(Collections.singletonList(c)));
                styleHomeButton(tile,false,true);content.addView(tile);
            }
            content.addView(label("Situations fictives · Entraînement non officiel hors connexion. Résultats inclus dans Backup Pro.",13));
        }
        void start(List<Workshops.Card> items){
            if(items.isEmpty()){home();return;}
            series=items;index=0;score=0;back.setText("Retour atelier");question();
        }
        void question(){
            clear();answered=false;
            Workshops.Card card=series.get(index);
            status.setText("Exercice "+(index+1)+" / "+series.size()+(index==0?"":"  ·  Score "+score+" / "+index));
            professionalHeading(content,card.title);
            content.addView(label(card.prompt,18));
            LinearLayout interaction=vertical();
            List<Integer> order=card.shuffled(rng);
            if(mode==Workshops.Mode.PC){
                content.addView(interaction);
                journal(card,interaction,order,new ArrayList<>());
            }else if(mode==Workshops.Mode.TERRAIN){
                Bitmap bitmap=assetImage(card.asset(),1);
                if(bitmap==null){
                    content.addView(label("Image indisponible. Cet exercice ne sera pas noté.",16));
                    content.addView(button("Retour aux exercices",this::home));return;
                }
                WorkshopPhoto photo=new WorkshopPhoto(NativeCalepinActivity.this,bitmap,card);
                content.addView(photo,new LinearLayout.LayoutParams(-1,-2));
                content.addView(interaction);
                Button validate=button("Valider ma zone",()->{
                    if(!photo.hasPoint())return;
                    photo.reveal();
                    finishCard(card,interaction,photo.hit(),"Votre repère est le cercle jaune. Le cadre vert indique la zone attendue.");
                });
                validate.setEnabled(false);
                interaction.addView(validate);
                interaction.addView(label("Illustration IA · Touchez à nouveau pour déplacer le cercle avant de valider.",14));
                LinearLayout alternatives=vertical();
                alternatives.setVisibility(View.GONE);
                Button toggle=button("Répondre par texte",()->alternatives.setVisibility(
                        alternatives.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
                photo.setOnClickListener(v->{
                    if(photo.hasPoint())validate.setEnabled(true);
                    else alternatives.setVisibility(View.VISIBLE);
                });
                interaction.addView(toggle);
                interaction.addView(alternatives);
                for(int i:order)alternatives.addView(button(card.answers[i],()->{
                    photo.reveal();finishCard(card,interaction,i==0,"Position choisie · "+card.answers[i]);
                }));
            }else{
                content.addView(interaction);
                professionalHeading(interaction,"Quelle réponse donner ?");
                for(int i:order)interaction.addView(button(card.answers[i],()->finishCard(card,interaction,i==0,"Votre réponse · "+card.answers[i])));
            }
        }
        void journal(Workshops.Card card,LinearLayout area,List<Integer> order,List<Integer> chosen){
            area.removeAllViews();
            LinearLayout timeline=professionalPanel();
            professionalHeading(timeline,"Votre journal · "+chosen.size()+" / 4");
            if(chosen.isEmpty())timeline.addView(label("Touchez le premier message pour commencer.",15));
            for(int i=0;i<chosen.size();i++)timeline.addView(label((i+1)+". "+card.answers[chosen.get(i)],15));
            area.addView(timeline);
            if(!chosen.isEmpty())area.addView(button("Annuler le dernier ajout",()->{
                chosen.remove(chosen.size()-1);journal(card,area,order,chosen);
            }));
            for(int i:order)if(!chosen.contains(i))area.addView(button(card.answers[i],()->{
                chosen.add(i);journal(card,area,order,chosen);
            }));
            if(chosen.size()==4){
                Button validate=button("Valider le journal",()->{
                    StringBuilder sequence=new StringBuilder("Votre ordre");
                    for(int i:chosen)sequence.append("  ·  ").append(i+1);
                    finishCard(card,area,Workshops.chronological(chosen),sequence.toString());
                });
                styleHomeButton(validate,true,false);area.addView(validate);
            }
        }
        void finishCard(Workshops.Card card,LinearLayout area,boolean ok,String choice){
            if(answered||series==null)return;
            answered=true;
            if(ok)score++;
            prefs.edit().putBoolean(card.id,ok).apply();
            status.setText("Score "+score+" / "+(index+1)+"  ·  "+(ok?"Réussi":"À revoir"));
            area.removeAllViews();
            LinearLayout correction=professionalPanel();
            professionalHeading(correction,ok?"Exercice réussi":"À revoir ensemble");
            if(mode==Workshops.Mode.PC){
                correction.addView(label("Chronologie attendue",16));
                for(int i=0;i<4;i++)correction.addView(label((i+1)+". "+card.answers[i],15));
                if(!ok)correction.addView(label(choice,15));
            }else{
                if(!ok||mode==Workshops.Mode.TERRAIN)correction.addView(label(choice,15));
                correction.addView(label(card.answers[0],17));
            }
            correction.addView(label(card.why,16));
            area.addView(correction);
            Button next=button(index+1==series.size()?"Bilan de l’atelier":"Exercice suivant",()->{
                if(++index<series.size()){question();return;}
                clear();status.setText("Série terminée");
                professionalHeading(content,"Résultat de la série");
                content.addView(label(String.format(Locale.FRANCE,"%d / %d   ·   %.1f / 20",score,index,20.0*score/index),23));
                List<Workshops.Card> retry=new ArrayList<>();
                for(Workshops.Card c:series)if(!prefs.getBoolean(c.id,false))retry.add(c);
                if(!retry.isEmpty())content.addView(button("Rejouer les erreurs de cette série",()->start(retry)));
                content.addView(button("Choisir un autre exercice",this::home));
            });
            styleHomeButton(next,true,false);area.addView(next);
            sc.post(()->sc.smoothScrollTo(0,area.getTop()));
        }
    }

    private void openTerrainAcademy(){
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView heading=label("Terrain Academy",23);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(button("Fermer Terrain Academy",dialog::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        area.addView(label("160 cas illustrés · 80 SSIAP 1 + 80 SSIAP 2 · hors connexion",16));
        area.addView(workshopButton(Workshops.Mode.TERRAIN));
        TerrainAcademy.Progress stats=terrainProgress();
        LinearLayout card=professionalPanel();
        professionalHeading(card,"Ma progression · dernier essai par cas");
        terrainMeter(card,stats,1);terrainMeter(card,stats,2);
        card.addView(label(stats.remaining(0)+" cas à découvrir",14));
        area.addView(card);
        Map<String,?> entries=terrainStore().getAll();
        List<String> paused=new ArrayList<>();
        for(String key:entries.keySet())if(key.startsWith("series/")&&entries.get(key) instanceof String)paused.add(key);
        paused.sort((a,b)->Long.compare(terrainStore().getLong("time/"+b,0L),terrainStore().getLong("time/"+a,0L)));
        LinearLayout resumes=vertical();
        for(String key:paused){
            TerrainAcademy.Session saved=TerrainAcademy.Session.restore((String)entries.get(key));
            if(saved==null)continue;
            String name=key.substring("series/".length());
            String action=saved.finished()?"Voir le bilan":"Reprendre";
            resumes.addView(button(action+" · "+name+"\n"+saved.answeredCount()+" / "+saved.total()+" cas · "+saved.correct()+" réussis",()->{
                dialog.dismiss();showTerrainSession(saved,name);
            }));
        }
        if(resumes.getChildCount()>0){
            View latest=resumes.getChildAt(0);resumes.removeViewAt(0);area.addView(latest);
            if(resumes.getChildCount()>0){
                Button more=button("Autres séries en pause ("+resumes.getChildCount()+")",()->resumes.setVisibility(resumes.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
                area.addView(more);resumes.setVisibility(View.GONE);area.addView(resumes);
            }
        }
        Button practice=button("Révision ciblée · 10 cas",()->startTerrain(dialog,"Révision ciblée",stats.practice(new Random())));
        styleHomeButton(practice,true,false);area.addView(practice);
        area.addView(label("5 cas par niveau. D’abord vos erreurs, puis les cas inédits et enfin les acquis.",14));
        if(stats.missed(0)>0){
            LinearLayout retry=horizontal();
            for(int level=1;level<=2;level++)if(stats.missed(level)>0){
                final int selected=level;
                equal(retry,button("À revoir · SSIAP "+selected+" ("+stats.missed(selected)+")",
                    ()->startTerrain(dialog,"Erreurs SSIAP "+selected,stats.review(selected,new Random()))));
            }
            area.addView(retry);
        }
        professionalHeading(area,"Transmissions et relève");
        area.addView(label("10 nouvelles scènes · 20 décisions. Du message radio au compte rendu du chef d’équipe.",15));
        area.addView(button("Transmissions · 20 cas",()->startTerrain(dialog,"Transmissions",TerrainAcademy.pairedSeries(TerrainAcademy.TRANSMISSIONS,10,new Random()))));
        area.addView(button("Cas en duo — 30 situations",()->{dialog.dismiss();openTerrainDuos();}));
        professionalHeading(area,"Séries aléatoires");
        terrainSeriesButton(area,dialog,"SSIAP 1 — 10 cas",1,10);
        terrainSeriesButton(area,dialog,"SSIAP 2 — 10 cas",2,10);
        terrainSeriesButton(area,dialog,"Mixte — 20 cas",0,20);
        terrainSeriesButton(area,dialog,"Intensif SSIAP 1 — 80 cas",1,80);
        terrainSeriesButton(area,dialog,"Intensif SSIAP 2 — 80 cas",2,80);
        terrainSeriesButton(area,dialog,"Tous les 160 cas",0,160);
        area.addView(label("Une seule réponse par cas. Les illustrations IA donnent le contexte. Les faits de l’énoncé priment. Les réponses et les séries sont incluses dans Backup Pro.",14));
        area.addView(label(TerrainAcademy.NOTICE,14));
        finishCollectiveDialog(dialog,layout);
    }
    private void terrainSeriesButton(LinearLayout parent,android.app.Dialog dialog,String name,int level,int count){
        parent.addView(button(name,()->startTerrain(dialog,name,TerrainAcademy.series(level,count,new Random()))));
    }
    private void startTerrain(android.app.Dialog menu,String name,List<TerrainAcademy.Case> items){
        TerrainAcademy.Session saved=TerrainAcademy.Session.restore(terrainStore().getString("series/"+name,null));
        Runnable start=()->{menu.dismiss();showTerrainSession(new TerrainAcademy.Session(items),name);};
        if(saved==null){start.run();return;}
        new AlertDialog.Builder(this).setTitle(name)
            .setMessage(saved.answeredCount()+" / "+saved.total()+" cas traités. Une nouvelle série remplacera cette reprise dès votre première réponse.")
            .setPositiveButton(saved.finished()?"Voir le bilan":"Reprendre",(d,w)->{menu.dismiss();showTerrainSession(saved,name);})
            .setNeutralButton("Nouvelle série",(d,w)->start.run()).setNegativeButton("Annuler",null).show();
    }
    private void openTerrainDuos(){
        if(!roundAvailable())return;
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();
        layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        professionalHeading(layout,"Cas en duo · SSIAP 1 et 2");
        layout.addView(button("Retour Terrain Academy",dialog::cancel));
        ScrollView scroll=new ScrollView(this);
        layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout area=vertical();scroll.addView(area);
        area.addView(label("Une scène, deux décisions. Commencez comme agent puis passez au rôle du chef d’équipe.",16));
        area.addView(button("5 duos au hasard",()->startTerrain(dialog,"5 duos",TerrainAcademy.pairedSeries(TerrainAcademy.DUOS,5,new Random()))));
        area.addView(button("Les 30 duos · 60 cas",()->startTerrain(dialog,"Les 30 duos",TerrainAcademy.pairedSeries(null,new Random()))));
        TerrainAcademy.Progress stats=terrainProgress();
        professionalHeading(area,"Nouveau · Transmissions et relève");
        Set<TerrainAcademy.Duo> transmissions=new LinkedHashSet<>(Arrays.asList(TerrainAcademy.TRANSMISSIONS));
        for(TerrainAcademy.Duo duo:transmissions)terrainDuoButton(area,dialog,stats,duo);
        professionalHeading(area,"Les autres situations");
        for(TerrainAcademy.Duo duo:TerrainAcademy.DUOS)if(!transmissions.contains(duo))terrainDuoButton(area,dialog,stats,duo);
        dialog.setOnCancelListener(d->openTerrainAcademy());
        finishCollectiveDialog(dialog,layout);
    }
    private void terrainDuoButton(LinearLayout area,android.app.Dialog menu,TerrainAcademy.Progress stats,TerrainAcademy.Duo duo){
        area.addView(button(duo.title+"\n"+stats.status(duo),()->startTerrain(menu,duo.title,TerrainAcademy.pairedSeries(duo,new Random()))));
    }

    private void terrainIllustration(LinearLayout area,TerrainAcademy.Case item){
        Bitmap bitmap;
        try(InputStream input=getAssets().open(item.scene.asset)){
            bitmap=BitmapFactory.decodeStream(input);
        }catch(IOException e){Log.w("CalepinNative","Illustration Terrain indisponible",e);return;}
        if(bitmap==null)return;
        ImageView preview=new ImageView(this);
        preview.setAdjustViewBounds(true);preview.setMaxHeight(dp(206));
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);preview.setImageBitmap(bitmap);
        preview.setContentDescription("Agrandir la situation · "+item.scene.caption);
        preview.setOnClickListener(v->showIllustration(bitmap,item.scene.caption,item.title));
        area.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        TextView hint=label("Illustration IA · Toucher pour agrandir",13);
        hint.setGravity(Gravity.CENTER);hint.setTextColor(muted);area.addView(hint);
    }

    private void showTerrainSession(TerrainAcademy.Session session,String name){
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView progress=label("",19);progress.setTextColor(accent);layout.addView(progress);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(session.total());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(outline));
        layout.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
        layout.addView(button("Quitter Terrain Academy",()->{dialog.dismiss();openTerrainAcademy();}));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        final Runnable[] render={null};
        render[0]=()->{
            scroll.scrollTo(0,0);area.removeAllViews();bar.setProgress(session.answeredCount());
            if(session.finished()){
                terrainStore().edit().remove("series/"+name).remove("time/series/"+name).apply();
                progress.setText("Bilan Terrain Academy");
                professionalHeading(area,name);
                area.addView(label(String.format(Locale.FRANCE,"Résultat : %d/%d · %.1f/20",session.correct(),session.total(),session.grade()),23));
                area.addView(label("Résultat indicatif, non officiel.",14));
                for(int l=1;l<=2;l++)if(session.totalFor(l)>0)area.addView(label("SSIAP "+l+" : "+session.correctFor(l)+"/"+session.totalFor(l),17));
                area.addView(button("Choisir un autre duo",()->{dialog.dismiss();openTerrainDuos();}));
                List<TerrainAcademy.Case> errors=session.mistakes();
                area.addView(label(errors.size()+" erreur(s) à revoir",16));
                if(!errors.isEmpty()){
                    area.addView(button("Rejouer les erreurs — "+errors.size()+" cas",()->{
                        startTerrain(dialog,"Reprise des erreurs",errors);
                    }));
                    for(TerrainAcademy.Case wrong:errors){
                        LinearLayout recap=professionalPanel();professionalHeading(recap,wrong.title);recap.addView(label("Votre réponse · "+wrong.choices[session.choiceFor(wrong)],15));recap.addView(label("Réponse attendue · "+wrong.choices[wrong.correct],15));recap.addView(label(wrong.explanation,14));area.addView(recap);
                    }
                }
                area.addView(button("Recommencer la série",()->{startTerrain(dialog,name,session.cases);}));
                area.addView(button("Retour Terrain Academy",()->{dialog.dismiss();openTerrainAcademy();}));
                return;
            }
            progress.setText("Cas "+(session.position()+1)+"/"+session.total()+" · Score "+session.correct()+"/"+session.answeredCount());
            TerrainAcademy.Case c=session.current();
            LinearLayout role=horizontal();
            equal(role,label("SSIAP "+c.level,14));
            TextView mission=label(c.level==1?"Agent":"Chef d’équipe",14);
            mission.setTextColor(accent);mission.setGravity(Gravity.END);equal(role,mission);area.addView(role);
            area.addView(label(c.title,21));
            terrainIllustration(area,c);
            area.addView(label(c.prompt,17));
            LinearLayout answers=vertical();area.addView(answers);TextView feedback=label("",16);area.addView(feedback);
            Button next=button(session.position()+1==session.total()?"Voir le bilan":"Cas suivant",()->{if(session.finished()||session.current()!=c||!session.answered())return;session.next();render[0].run();});next.setEnabled(false);
            for(int choice:TerrainAcademy.answerOrder(c,new Random())){
                answers.addView(button(c.choices[choice],()->{
                    if(session.finished()||session.current()!=c||session.answered())return;
                    boolean ok=session.answer(choice);
                    terrainStore().edit().putBoolean(c.title,ok).putString("series/"+name,session.snapshot())
                        .putLong("time/series/"+name,System.currentTimeMillis()).apply();
                    for(int j=0;j<answers.getChildCount();j++)answers.getChildAt(j).setEnabled(false);
                    feedback.setBackground(panel(dark?(ok?0xFF14352E:0xFF41252A):(ok?0xFFE0F4E9:0xFFFCE5E5),outline,12));
                    feedback.setPadding(dp(12),dp(10),dp(12),dp(10));feedback.setTextColor(fg);
                    feedback.setText((ok?"Bonne réponse":"Réponse incorrecte")+"\n"+(ok?"":"Votre choix · "+c.choices[choice]+"\n")
                        +"Réponse attendue · "+c.choices[c.correct]+"\n"+c.explanation);
                    bar.setProgress(session.answeredCount());
                    progress.setText("Cas "+(session.position()+1)+"/"+session.total()+" · Score "+session.correct()+"/"+session.answeredCount());
                    next.setEnabled(true);
                    feedback.post(()->{if(feedback.isAttachedToWindow())scroll.smoothScrollTo(0,feedback.getTop());});
                }));
            }
            area.addView(next);area.addView(label(TerrainAcademy.NOTICE,13));scroll.post(()->scroll.scrollTo(0,0));
        };
        dialog.setOnCancelListener(d->openTerrainAcademy());
        render[0].run();finishCollectiveDialog(dialog,layout);
    }
    private void openPcSimulator(){
        if(locked||blocked){toast("Carnet indisponible");return;}
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView title=label("Simulateur PC sécurité incendie",23);title.setTextColor(accent);layout.addView(title);
        layout.addView(button("Fermer simulateur",dialog::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        area.addView(label("SSIAP 2 · 8 scénarios · 32 décisions · hors connexion",16));
        area.addView(workshopButton(Workshops.Mode.PC));
        LinearLayout briefing=professionalPanel();
        professionalHeading(briefing,"Votre mission au poste central");
        briefing.addView(label("Suivez les messages, prenez vos décisions et consultez le journal à tout moment. En entraînement, une erreur déclenche une relance radio écrite.",15));
        briefing.addView(label("Les images générées par IA illustrent le contexte. Fondez vos décisions sur les messages de l’exercice.",14));
        area.addView(briefing);
        area.addView(label(PcSimulator.NOTICE,13));
        CheckBox exam=new CheckBox(this);exam.setText("Mode examen blanc · 20 min · corrigé final");exam.setTextColor(fg);area.addView(exam);
        area.addView(button("Tirage aléatoire",()->{dialog.dismiss();runPcScenario(PcSimulator.choose(new Random()),exam.isChecked());}));
        area.addView(button("Historique du simulateur",this::showPcHistory));
        professionalHeading(area,"Choisir une situation");
        for(int i=0;i<PcSimulator.DATA.length;i++){final int id=i;PcSimulator.Scenario e=PcSimulator.DATA[i];area.addView(button(e.site+" — "+e.title,()->{dialog.dismiss();runPcScenario(id,exam.isChecked());}));}
        area.addView(button("Référentiel officiel SSIAP — Légifrance",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(PcSimulator.SOURCE)));}catch(Exception e){toast("Navigateur indisponible");}}));
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void showPcHistory(){
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-pc",MODE_PRIVATE);
        StringBuilder out=new StringBuilder();
        try{JSONArray history=new JSONArray(prefs.getString("history","[]"));for(int i=history.length()-1;i>=0;i--)out.append(history.optString(i)).append("\n\n");}catch(JSONException ignored){}
        new AlertDialog.Builder(this).setTitle("Historique du simulateur").setMessage(out.length()==0?"Aucun exercice terminé":out.toString()).setPositiveButton("Fermer",null).show();
    }
    private void runPcScenario(int id,boolean exam){
        if(roundAvailable())new PcExercise(id,exam,null).open();
    }

    private final class PcExercise {
        final int id;
        final PcSimulator.Scenario scenario;
        final PcTraining.Session session;
        final android.app.Dialog dialog;
        final LinearLayout layout=vertical(), area=vertical();
        final ScrollView scroll=new ScrollView(NativeCalepinActivity.this);
        final TextView progress=label("",15), clock=label("",15);
        final ProgressBar bar=new ProgressBar(NativeCalepinActivity.this,null,android.R.attr.progressBarStyleHorizontal);
        final Button quit=button("Quitter",this::confirmQuit);
        final Button journal=button("Journal du PC",this::showJournal);
        final Runnable timer=this::tick;
        EditText entry;
        android.app.Dialog overlay;

        PcExercise(int id,boolean exam,int[] subset){
            this.id=id;
            scenario=PcSimulator.DATA[id];
            session=new PcTraining.Session(scenario,exam,subset,now());
            dialog=new android.app.Dialog(NativeCalepinActivity.this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        }
        long now(){return android.os.SystemClock.elapsedRealtime();}
        String mode(){return session.review?"Reprise ciblée":session.exam?"Examen blanc":"Entraînement";}
        void open(){
            layout.setBackgroundColor(bg);
            layout.setPadding(dp(12),dp(6),dp(12),dp(6));
            LinearLayout status=horizontal();
            TextView badge=label("PC FICTIF · "+scenario.site,14);badge.setTextColor(accent);
            equal(status,badge);clock.setGravity(Gravity.END);equal(status,clock);layout.addView(status);
            layout.addView(progress);
            bar.setMax(session.total());
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
            layout.addView(bar);
            LinearLayout nav=horizontal();
            equal(nav,journal);equal(nav,quit);layout.addView(nav);
            scroll.addView(area);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
            dialog.setOnDismissListener(d->{handler.removeCallbacks(timer);closeOverlay();});
            dialog.setOnKeyListener((d,key,event)->{
                if(key!=android.view.KeyEvent.KEYCODE_BACK||session.finished)return false;
                if(event.getAction()==android.view.KeyEvent.ACTION_UP)confirmQuit();
                return true;
            });
            finishCollectiveDialog(dialog,layout);
            render();tick();
        }
        void closeOverlay(){if(overlay!=null){overlay.dismiss();overlay=null;}}
        void confirmQuit(){
            if(session.finished)return;
            overlay=new AlertDialog.Builder(NativeCalepinActivity.this).setTitle("Abandonner l’exercice ?")
                .setMessage("Le résultat incomplet ne sera pas enregistré.")
                .setNegativeButton("Continuer",null).setPositiveButton("Abandonner",(d,w)->{
                    dialog.dismiss();openPcSimulator();
                }).show();
        }
        void saveNote(){
            if(entry!=null)session.notes[session.index()]=entry.getText().toString();
        }
        void showJournal(){
            saveNote();
            String log=session.journal();
            if(log.isEmpty())log="Aucune décision enregistrée.";
            if(!session.finished){
                int i=session.index();
                if(session.choices[i]==null&&session.notes[i].trim().isEmpty())
                    log+="\n\nEn attente · "+scenario.steps[i].signal+"\n"+scenario.steps[i].event;
            }
            overlay=new AlertDialog.Builder(NativeCalepinActivity.this).setTitle("Journal fictif du PC")
                .setMessage(scenario.title+"\n"+scenario.context+"\n\n"+log).setPositiveButton("Fermer le journal",null).show();
            if(privacyEnabled()&&overlay.getWindow()!=null)overlay.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
        void tick(){
            if(session.finished||!dialog.isShowing())return;
            long time=now();
            long seconds=session.exam?Math.max(0,(session.start+PcSimulator.EXAM_SECONDS*1000L-time+999)/1000):(time-session.start)/1000;
            clock.setText(String.format(Locale.FRANCE,session.exam?"Reste %02d:%02d":"T+%02d:%02d",seconds/60,seconds%60));
            if(session.expired(time)){finish(true);return;}
            handler.postDelayed(timer,500);
        }
        void render(){
            final int i=session.index();
            PcSimulator.Step step=scenario.steps[i];
            PcTraining.Scene scene=session.scenes[i];
            area.removeAllViews();
            scroll.scrollTo(0,0);
            progress.setText(mode()+" · Incident "+(session.cursor+1)+"/"+session.total()+(session.exam?"":" · Score "+session.correct+"/"+session.answered()));
            bar.setProgress(session.answered());
            area.addView(label(scenario.title,18));
            area.addView(label(scenario.context,13));
            if(session.review&&i>0){
                LinearLayout context=professionalPanel();
                professionalHeading(context,"Avant cet incident");
                for(int n=0;n<i;n++)context.addView(label(scenario.steps[n].event,14));
                area.addView(context);
            }
            LinearLayout card=professionalPanel();
            TextView channel=label("MESSAGE · "+scene.source.toUpperCase(Locale.FRANCE),12);
            channel.setTextColor(muted);card.addView(channel);
            professionalHeading(card,step.signal);
            card.addView(label(step.event,17));
            addScene(card,scene,step.signal);
            area.addView(card);
            LinearLayout actions=vertical();
            area.addView(actions);
            professionalHeading(actions,"Quelle décision prenez-vous ?");
            for(String option:step.choices(new Random())){
                actions.addView(button(option,()->{
                    long time=now();
                    if(session.expired(time)){finish(true);return;}
                    if(!session.decide(i,option,time))return;
                    bar.setProgress(session.answered());
                    if(!session.exam)progress.setText(mode()+" · Incident "+(session.cursor+1)+"/"+session.total()+" · Score "+session.correct+"/"+session.answered());
                    actions.removeAllViews();
                    professionalHeading(actions,session.exam?"Décision enregistrée":step.accepts(option)?"Bonne décision":"Décision à revoir");
                    actions.addView(label("Votre choix · "+option,15));
                    if(!session.exam){
                        if(!step.accepts(option))actions.addView(label("Décision attendue · "+step.correct,16));
                        actions.addView(label(step.feedback,15));
                    }
                    if(session.needsRadio(i))radio(actions,i,scene);
                    else continuation(actions,i);
                    actions.post(()->scroll.scrollTo(0,actions.getTop()));
                }));
            }
            entry=field("Journal · faits, actions et transmissions (facultatif)","",true);
            entry.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(600)});
            entry.setMinLines(2);entry.setMaxLines(5);
            area.addView(entry);
        }
        void addScene(LinearLayout card,PcTraining.Scene scene,String signal){
            Bitmap bitmap;
            try(InputStream input=getAssets().open(scene.asset)){
                bitmap=BitmapFactory.decodeStream(input);
            }catch(IOException e){Log.w("CalepinNative","Illustration du PC indisponible",e);return;}
            if(bitmap==null)return;
            ImageView image=new ImageView(NativeCalepinActivity.this);
            image.setImageBitmap(bitmap);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setAdjustViewBounds(true);image.setMaxHeight(dp(190));
            image.setContentDescription("Agrandir la scène · "+scene.caption);
            image.setOnClickListener(v->overlay=showIllustration(bitmap,scene.caption,signal));
            card.addView(image,new LinearLayout.LayoutParams(-1,-2));
            TextView hint=label("Illustration IA · Toucher pour agrandir",12);
            hint.setGravity(Gravity.CENTER);hint.setTextColor(muted);card.addView(hint);
        }
        void radio(LinearLayout actions,int i,PcTraining.Scene scene){
            LinearLayout panel=professionalPanel();
            professionalHeading(panel,"Relance radio simulée");
            panel.addView(label(scene.question,17));
            panel.addView(label("Transmettez uniquement ce qui est établi. Le score initial est conservé.",14));
            TextView feedback=label("",15);
            java.util.List<String> replies=new ArrayList<>(Arrays.asList(scene.fact,scene.assumption));
            Collections.shuffle(replies);
            for(String reply:replies){
                Button send=button(reply,()->{
                    if(!session.needsRadio(i))return;
                    if(!session.transmit(i,reply)){
                        feedback.setText("Cette affirmation n’est pas établie. Relisez le journal et reformulez.");
                        return;
                    }
                    panel.removeAllViews();
                    professionalHeading(panel,"Transmission validée");
                    panel.addView(label(scene.fact,16));
                    continuation(actions,i);
                    actions.post(()->scroll.scrollTo(0,actions.getTop()));
                });
                panel.addView(send);
            }
            panel.addView(feedback,3);
            actions.addView(panel);
        }
        void continuation(LinearLayout actions,int i){
            boolean last=session.cursor+1==session.total();
            Button next=button(last?"Terminer l’exercice":"Incident suivant",()->{
                if(!session.canAdvance(i))return;
                if(session.expired(now())){finish(true);return;}
                saveNote();
                ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(entry.getWindowToken(),0);
                entry=null;
                if(last){finish(false);return;}
                session.cursor++;render();
            });
            styleHomeButton(next,true,false);
            actions.addView(next);
        }
        void finish(boolean timeout){
            if(session.finished)return;
            session.finished=true;saveNote();entry=null;
            handler.removeCallbacks(timer);closeOverlay();
            int total=session.total(),answered=session.answered();
            int[] missed=session.missed();
            String result=String.format(Locale.FRANCE,"%d/%d · %.1f/20",session.correct,total,PcSimulator.score(session.correct,total));
            String verdict=PcSimulator.verdict(session.critical,answered,total);
            String when=new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE).format(new Date());
            String report="MAIN COURANTE D’ENTRAÎNEMENT — FICTIVE\n"+scenario.site+" · "+scenario.title+"\n"+mode()+" · "+when+"\n"+(timeout?"Temps écoulé\n":"")+"Résultat indicatif : "+result+"\n"+verdict+" · "+session.critical+" erreur(s) critique(s)\n\n"+session.journal();
            if(!session.review){
                android.content.SharedPreferences prefs=getSharedPreferences("ssiap-pc",MODE_PRIVATE);
                JSONArray history=new JSONArray();
                try{JSONArray old=new JSONArray(prefs.getString("history","[]"));for(int i=Math.max(0,old.length()-49);i<old.length();i++)history.put(old.optString(i));}catch(JSONException ignored){}
                history.put(when+" · "+scenario.title+" · "+mode()+" · "+result+" · "+verdict+(timeout?" · temps écoulé":""));
                prefs.edit().putString("history",history.toString()).apply();
            }
            progress.setText(mode()+" · Bilan de l’exercice");
            clock.setText(timeout?"Temps écoulé":"Terminé");
            bar.setProgress(answered);area.removeAllViews();scroll.scrollTo(0,0);
            quit.setText("Retour au simulateur");quit.setOnClickListener(v->{dialog.dismiss();openPcSimulator();});
            area.addView(label("Résultat indicatif : "+result,22));
            area.addView(label(verdict+" · "+session.critical+" erreur(s) critique(s)",16));
            area.addView(label(session.review?"Cette reprise ne modifie pas l’historique.":"Ce bilan pédagogique ne vaut pas validation de l’épreuve.",14));
            if(missed.length>0){
                Button retry=button("Reprendre les incidents à revoir ("+missed.length+")",()->{
                    if(!roundAvailable())return;
                    dialog.dismiss();new PcExercise(id,false,missed).open();
                });
                styleHomeButton(retry,true,false);area.addView(retry);
            }
            area.addView(button("Rejouer le scénario complet",()->{dialog.dismiss();runPcScenario(id,session.exam);}));
            professionalHeading(area,"Correction détaillée");
            for(int i:session.order){
                PcSimulator.Step step=scenario.steps[i];
                String chosen=session.choices[i];
                LinearLayout correction=professionalPanel();
                professionalHeading(correction,(i+1)+". "+step.signal);
                correction.addView(label(chosen==null?"Sans réponse":step.accepts(chosen)?"Bonne décision":step.critical?"Erreur critique":"À revoir",16));
                if(chosen!=null)correction.addView(label("Votre décision · "+chosen,15));
                if(!step.accepts(chosen))correction.addView(label("Décision attendue · "+step.correct,16));
                correction.addView(label(step.feedback+"\n"+step.reference,15));
                if(session.clarified[i])correction.addView(label("Précision radio · "+session.scenes[i].fact,14));
                area.addView(correction);
            }
            professionalHeading(area,"Main courante simulée");
            TextView log=label(report,15);log.setTextIsSelectable(true);area.addView(log);
            area.addView(button("Copier la main courante fictive",()->{
                android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                if(cb!=null){cb.setPrimaryClip(android.content.ClipData.newPlainText("Exercice PCS fictif",report));toast("Main courante fictive copiée");}
            }));
            area.addView(button("Enregistrer dans mes notes de formation",()->{
                if(!roundAvailable())return;
                JSONObject n=blank();put(n,"title","Exercice PCS fictif — "+scenario.title);put(n,"category","Formation");
                put(n,"tags","simulation SSIAP 2 fictive");put(n,"content",report);dialog.dismiss();showEditor(n);
            }));
        }
    }

    private void openOralAcademy(){
        if(locked||blocked){toast("Carnet indisponible");return;}
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        layout.addView(label("SSIAP 2 — Oral Academy",23));
        layout.addView(label("60 sujets · 330 questions illustrées · Exam Trainer PRO · entraînement non officiel",14));
        layout.addView(label("Simulation pédagogique : 15 min de préparation + 15 min de présentation · annexe IX",13));
        layout.addView(button("Fermer Oral Academy",dialog::dismiss));
        layout.addView(button("QCM Oral Academy · 20 questions",()->{dialog.dismiss();openOralQuiz(-1,20,false);}));
        layout.addView(button("QCM Oral Academy · 40 questions",()->{dialog.dismiss();openOralQuiz(-1,40,false);}));
        layout.addView(button("Examen mixte · 40 questions",()->{dialog.dismiss();chooseOralExam();}));
        layout.addView(button("Réviser mes erreurs Oral Academy",()->{dialog.dismiss();runOralExam(-1,330,true,true,0);}));
        layout.addView(button("Statistiques et historique Oral Academy",()->showOralStats()));
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-oral",MODE_PRIVATE);
        TextView remaining=label("",15);layout.addView(remaining);
        Runnable refresh=()->remaining.setText((OralAcademy.DATA.length-prefs.getStringSet("used",java.util.Collections.emptySet()).size())+" sujets restant à tirer");
        layout.addView(button("Tirer un sujet sans doublon",()->{
            Set<String> used=new java.util.HashSet<>(prefs.getStringSet("used",java.util.Collections.emptySet()));
            int id=OralAcademy.draw(used,new java.util.Random());if(id<0){toast("Tous les sujets ont été tirés : réinitialisez la série.");return;}
            used.add(String.valueOf(id));if(!prefs.edit().putStringSet("used",used).commit()){toast("Tirage non sauvegardé");return;}
            dialog.dismiss();showOralSubject(id,true);
        }));
        layout.addView(button("Réinitialiser les tirages",()->new AlertDialog.Builder(this).setTitle("Réinitialiser la série ?").setNegativeButton("Annuler",null).setPositiveButton("Réinitialiser",(d,w)->{prefs.edit().remove("used").apply();refresh.run();}).show()));
        refresh.run();
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout entries=vertical();scroll.addView(entries);
        CheckBox onlyFav=new CheckBox(this);onlyFav.setText("Mes cours favoris");onlyFav.setTextColor(fg);layout.addView(onlyFav,layout.indexOfChild(scroll));
        Runnable listCourses=()->{entries.removeAllViews();Set<String> favorites=prefs.getStringSet("course-favorites",java.util.Collections.emptySet());for(int i=0;i<OralAcademy.DATA.length;i++){final int id=i;if(onlyFav.isChecked()&&!favorites.contains(""+i))continue;if(!onlyFav.isChecked()&&i%10==0)entries.addView(label(OralAcademy.GROUPS[i/10],19));entries.addView(button((favorites.contains(""+i)?"★ ":"")+(i+1)+". "+OralAcademy.title(i),()->{dialog.dismiss();showOralSubject(id,false);}));}if(entries.getChildCount()==0)entries.addView(label("Aucun cours favori",16));};
        onlyFav.setOnCheckedChangeListener((v,c)->listCourses.run());listCourses.run();
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }


    private void openOralQuiz(int subject,int limit,boolean review){runOralExam(subject,limit,review,review,0);}
    private void chooseOralExam(){
        new AlertDialog.Builder(this).setTitle("Examen mixte — 40 questions")
            .setItems(new String[]{"Sans chronomètre","30 secondes par question","60 secondes par question"},(d,i)->runOralExam(-1,40,false,true,i==0?0:i==1?30:60))
            .setNegativeButton("Retour",(d,w)->openOralAcademy()).setOnCancelListener(d->openOralAcademy()).show();
    }
    private void showOralStats(){
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-oral-qcm",MODE_PRIVATE);
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        layout.addView(label("Progression Oral Academy",23));layout.addView(button("Fermer statistiques",dialog::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        area.addView(label("Statistiques des tentatives depuis v0.5.8 · non officielles",14));
        area.addView(label("Dernier résultat : "+prefs.getString("last-result","Aucun"),17));
        area.addView(label("Erreurs à revoir : "+prefs.getStringSet("missed",java.util.Collections.emptySet()).size(),17));
        area.addView(label("Historique des 50 dernières séries terminées",19));
        try{JSONArray history=new JSONArray(prefs.getString("history","[]"));for(int i=history.length()-1;i>=0;i--)area.addView(label(history.optString(i),15));if(history.length()==0)area.addView(label("Aucune série enregistrée depuis v0.5.8",14));}catch(JSONException e){area.addView(label("Historique indisponible",14));}
        area.addView(label("Résultats par sujet (toutes tentatives)",19));
        for(int i=0;i<60;i++){int total=prefs.getInt("attempt-"+i,0),ok=prefs.getInt("correct-"+i,0);area.addView(label(OralAcademy.title(i)+" : "+(total==0?"non évalué":String.format(java.util.Locale.FRANCE,"%d/%d · %.0f %%",ok,total,100.0*ok/total)),15));}
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void addOralImage(LinearLayout area,OralExam.Item item,boolean timed,
                              java.util.function.Consumer<android.app.Dialog> onOpen){
        OralImage scene=OralImage.forItem(item);
        Bitmap bitmap=assetImage(scene.asset,1);
        if(bitmap==null)return; // La question reste utilisable si le fichier est illisible.
        LinearLayout row=horizontal();
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(dp(6),dp(4),dp(6),dp(4));
        row.setBackground(panel(surface,outline,12));
        ImageView preview=new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setImageBitmap(bitmap);
        preview.setContentDescription("Agrandir l’illustration · "+scene.description);
        String note=timed?"Le chronomètre continue.\n":"";
        Runnable zoom=()->onOpen.accept(showIllustration(bitmap,note+item.question,OralAcademy.title(item.subject)));
        preview.setOnClickListener(v->zoom.run());
        int height=getResources().getConfiguration().screenHeightDp<600?80:112;
        row.addView(preview,new LinearLayout.LayoutParams(0,dp(height),3));
        LinearLayout actions=vertical();
        TextView tag=label("Illustration IA",12);
        tag.setGravity(android.view.Gravity.CENTER);
        actions.addView(tag);
        actions.addView(button("Agrandir l’image",zoom));
        row.addView(actions,new LinearLayout.LayoutParams(0,-2,2));
        area.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }

    private void runOralExam(int subject,int limit,boolean review,boolean mixed,int seconds){
        if(locked||blocked)return;
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-oral-qcm",MODE_PRIVATE);
        Set<String> missed=new java.util.HashSet<>(prefs.getStringSet("missed",java.util.Collections.emptySet()));
        java.util.Random rng=new java.util.Random();
        List<Integer> ids=OralExam.series(subject,limit,review?missed:null,mixed,rng);
        if(ids.isEmpty()){toast("Aucune erreur à revoir");if(subject<0)openOralAcademy();return;}
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        layout.addView(label("Oral Academy — "+(mixed?"QCM mixte":"QCM"),23));
        layout.addView(label("Entraînement non officiel · correction immédiate · réponses multiples : toutes les bonnes réponses exigées",13));
        layout.addView(button("Quitter le QCM",()->new AlertDialog.Builder(this).setTitle("Quitter la série ?").setMessage("Les réponses déjà validées restent mémorisées. La série inachevée n'est pas notée.").setNegativeButton("Continuer",null).setPositiveButton("Quitter",(d,w)->{dialog.dismiss();if(subject<0)openOralAcademy();}).show()));
        TextView progress=label("",16);layout.addView(progress);TextView clock=label("",17);if(seconds>0)layout.addView(clock);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        final android.app.Dialog[] illustration={null};
        Runnable closeImage=()->{
            if(illustration[0]!=null)illustration[0].dismiss();
            illustration[0]=null;
        };
        final int[] cursor={0},correct={0};final Runnable[] show={null},tick={null};
        show[0]=()->{
            if(tick[0]!=null)handler.removeCallbacks(tick[0]);tick[0]=null;
            closeImage.run();
            area.removeAllViews();scroll.scrollTo(0,0);
            if(cursor[0]>=ids.size()){
                String result=String.format(java.util.Locale.FRANCE,"%d/%d · %.1f/20",correct[0],ids.size(),OralQuiz.score(correct[0],ids.size()));
                String when=new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",java.util.Locale.FRANCE).format(new java.util.Date());
                JSONArray history=new JSONArray();try{JSONArray old=new JSONArray(prefs.getString("history","[]"));for(int i=Math.max(0,old.length()-49);i<old.length();i++)history.put(old.optString(i));}catch(JSONException ignored){}
                history.put(when+" · "+(review?"Erreurs":mixed?"Mixte":"QCU")+" · "+result);
                prefs.edit().putString("last-result",result).putString("history",history.toString()).apply();progress.setText("Série terminée");clock.setText("");
                area.addView(label("Résultat : "+result,24));area.addView(label(missed.size()+" erreur(s) à revoir",16));
                area.addView(button("Statistiques",this::showOralStats));
                area.addView(button("Revoir les erreurs",()->{dialog.dismiss();if(!missed.isEmpty())runOralExam(-1,330,true,true,0);else openOralAcademy();}));
                area.addView(button("Terminer",()->{dialog.dismiss();if(subject<0)openOralAcademy();}));return;
            }
            OralExam.Item item=new OralExam.Item(ids.get(cursor[0]),rng);
            progress.setText("Question "+(cursor[0]+1)+"/"+ids.size()+" · "+correct[0]+" bonne(s) réponse(s)");
            area.addView(label(OralAcademy.title(item.subject),16));area.addView(label(item.multiple()?"Plusieurs bonnes réponses possibles":"Une seule bonne réponse",14));area.addView(label(item.question,21));
            addOralImage(area,item,seconds>0,opened->illustration[0]=opened);
            LinearLayout choices=vertical();area.addView(choices);
            Set<String> selected=new java.util.HashSet<>();List<android.widget.CompoundButton> controls=new java.util.ArrayList<>();
            for(String option:item.options){android.widget.CompoundButton cb=item.multiple()?new CheckBox(this):new RadioButton(this);cb.setText(option);cb.setTextColor(fg);cb.setPadding(dp(4),dp(10),dp(4),dp(10));controls.add(cb);choices.addView(cb);}
            TextView correction=label("",16);correction.setTextIsSelectable(true);correction.setVisibility(View.GONE);
            Button validate=button("Valider ma réponse",()->{});validate.setEnabled(false);area.addView(validate);area.addView(correction);
            Button next=button("Question suivante",()->{cursor[0]++;show[0].run();});next.setVisibility(View.GONE);area.addView(next);
            final boolean[] changing={false},answered={false};
            for(android.widget.CompoundButton cb:controls)cb.setOnCheckedChangeListener((v,c)->{
                if(changing[0]||answered[0])return;
                if(!item.multiple()&&c){changing[0]=true;selected.clear();for(android.widget.CompoundButton other:controls)if(other!=cb)other.setChecked(false);changing[0]=false;}
                if(c)selected.add(cb.getText().toString());else selected.remove(cb.getText().toString());
                validate.setEnabled(!selected.isEmpty());
            });
            java.util.function.Consumer<Boolean> finish=expired->{
                if(answered[0])return;answered[0]=true;if(tick[0]!=null)handler.removeCallbacks(tick[0]);tick[0]=null;validate.setEnabled(false);for(android.widget.CompoundButton cb:controls)cb.setEnabled(false);
                closeImage.run();
                boolean ok=!expired&&item.matches(selected);if(ok){correct[0]++;missed.remove(""+item.id);}else missed.add(""+item.id);
                int attempt=prefs.getInt("attempt-"+item.subject,0),good=prefs.getInt("correct-"+item.subject,0);
                if(!prefs.edit().putStringSet("missed",new java.util.HashSet<>(missed)).putInt("attempt-"+item.subject,attempt+1).putInt("correct-"+item.subject,good+(ok?1:0)).commit())toast("Progression non sauvegardée");
                correction.setText((expired?"Temps écoulé":ok?"Bonne réponse":"Réponse incorrecte")+"\nBonne(s) réponse(s) : "+android.text.TextUtils.join(" ; ",item.correct)+"\nExplication : "+item.explanation);correction.setVisibility(View.VISIBLE);
                progress.setText("Question "+(cursor[0]+1)+"/"+ids.size()+" · "+correct[0]+" bonne(s) réponse(s)");
                next.setText(cursor[0]+1==ids.size()?"Afficher le résultat":"Question suivante");next.setVisibility(View.VISIBLE);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
            };
            final long deadline=android.os.SystemClock.elapsedRealtime()+seconds*1000L;
            validate.setOnClickListener(v->{if(!selected.isEmpty())finish.accept(seconds>0&&android.os.SystemClock.elapsedRealtime()>=deadline);});
            if(seconds>0){tick[0]=new Runnable(){public void run(){if(!dialog.isShowing()||answered[0])return;long left=OralExam.secondsLeft(deadline,android.os.SystemClock.elapsedRealtime());clock.setText("Temps : "+left+" s");if(left==0)finish.accept(true);else handler.postDelayed(this,200);}};tick[0].run();}
        };
        dialog.setOnDismissListener(d->{closeImage.run();if(tick[0]!=null)handler.removeCallbacks(tick[0]);});dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
        show[0].run();
    }

    private void openVocalOral(int id){
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        layout.addView(label("Jury vocal — "+OralAcademy.title(id),21));layout.addView(label("Répondez à voix haute, puis comparez au corrigé. Pas d'enregistrement ni de notation automatique de la voix.",14));layout.addView(button("Fermer jury vocal",dialog::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        String[][] questions=OralAcademyPro.questions(id);int[] index={0};Runnable refresh=()->{area.removeAllViews();String[] pair=questions[index[0]];area.addView(label("Question "+(index[0]+1)+"/5",16));area.addView(label(pair[0],21));area.addView(button("Écouter la question",()->{oralSpeechDialog=dialog;speakTutor(pair[0]);}));TextView answer=label(pair[1],16);answer.setVisibility(View.GONE);area.addView(button("Afficher le corrigé après ma réponse orale",()->answer.setVisibility(View.VISIBLE)));area.addView(answer);area.addView(button("Question suivante",()->{if(tutorTts!=null)tutorTts.stop();if(index[0]<4){index[0]++;((Runnable)area.getTag()).run();}else dialog.dismiss();}));};
        area.setTag(refresh);dialog.setOnDismissListener(d->{if(oralSpeechDialog==dialog){oralSpeechDialog=null;if(tutorTts!=null)tutorTts.stop();}});dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}refresh.run();
    }
    private void showOralSubject(int id,boolean exam){
        if(locked||blocked)return;
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        layout.addView(label(OralAcademy.title(id),22));layout.addView(button("Retour Oral Academy",()->{dialog.dismiss();openOralAcademy();}));
        TextView clock=label(exam?"Préparation : 15:00":"Mode révision",24);layout.addView(clock);
        final long[] end={0};final int[] phase={0};final Runnable[] tick={null};
        tick[0]=()->{if(!dialog.isShowing()||end[0]==0)return;long left=Math.max(0,(end[0]-android.os.SystemClock.elapsedRealtime()+999)/1000);clock.setText((phase[0]==1?"Préparation : ":"Présentation : ")+String.format(java.util.Locale.FRANCE,"%02d:%02d",left/60,left%60));if(left>0)handler.postDelayed(tick[0],250);else{end[0]=0;clock.append(phase[0]==1?" · préparation terminée":" · présentation terminée");}};
        Runnable startPrep=()->{handler.removeCallbacks(tick[0]);phase[0]=1;end[0]=android.os.SystemClock.elapsedRealtime()+900000;tick[0].run();};
        Runnable startOral=()->{handler.removeCallbacks(tick[0]);phase[0]=2;end[0]=android.os.SystemClock.elapsedRealtime()+900000;tick[0].run();};
        if(exam){layout.addView(button("Démarrer les 15 min de préparation",startPrep));layout.addView(button("Démarrer les 15 min de présentation",startOral));layout.addView(button("Terminer la phase en cours",()->{handler.removeCallbacks(tick[0]);end[0]=0;clock.setText(phase[0]==1?"Préparation terminée":phase[0]==2?"Présentation terminée":"Phase non démarrée");}));}
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout content=vertical();scroll.addView(content);
        if(exam){EditText notes=field("Plan personnel (non sauvegardé)","",true);content.addView(notes);}
        LinearLayout course=vertical();content.addView(course);course.setVisibility(exam?View.GONE:View.VISIBLE);
        android.content.SharedPreferences favoritePrefs=getSharedPreferences("ssiap-oral",MODE_PRIVATE);CheckBox favorite=new CheckBox(this);favorite.setText("Cours favori");favorite.setTextColor(fg);favorite.setChecked(favoritePrefs.getStringSet("course-favorites",java.util.Collections.emptySet()).contains(""+id));course.addView(favorite);favorite.setOnCheckedChangeListener((v,c)->{Set<String> f=new java.util.HashSet<>(favoritePrefs.getStringSet("course-favorites",java.util.Collections.emptySet()));if(c)f.add(""+id);else f.remove(""+id);favoritePrefs.edit().putStringSet("course-favorites",f).apply();});
        if(exam)content.addView(button("Afficher le corrigé (fin d'entraînement)",()->new AlertDialog.Builder(this).setTitle("Afficher le cours corrigé ?").setNegativeButton("Continuer l'examen",null).setPositiveButton("Afficher",(d,w)->course.setVisibility(View.VISIBLE)).show()));
        TextView text=label(OralAcademy.course(id),16);text.setTextIsSelectable(true);course.addView(text);
        course.addView(label("Texte d'appui à présenter et approfondir",20));
        String script=OralAcademyPro.script(id);
        TextView spoken=label(script,16);spoken.setTextIsSelectable(true);course.addView(spoken);
        LinearLayout voice=horizontal();equal(voice,button("Lire le cours (voix locale)",()->{oralSpeechDialog=dialog;speakTutor(script);}));equal(voice,button("Arrêter la lecture",()->{if(tutorTts!=null)tutorTts.stop();oralSpeechDialog=null;}));course.addView(voice);
        String diagram=OralAcademyPro.diagram(id);
        if(!diagram.isEmpty()){course.addView(label("Schéma de principe — non contractuel",19));TextView visual=label(diagram,14);visual.setTypeface(android.graphics.Typeface.MONOSPACE);visual.setTextIsSelectable(true);course.addView(visual);}
        if(OralVisual.supports(id))course.addView(new OralVisual(this,id,dark),new LinearLayout.LayoutParams(-1,dp(210)));
        course.addView(button("QCM de ce sujet · 5 questions",()->openOralQuiz(id,5,false)));
        course.addView(button("Jury vocal · écouter les questions du cours",()->openVocalOral(id)));
        course.addView(label("Questions du jury — 5 questions d'entraînement",20));
        int questionNumber=0;
        for(String[] pair:OralAcademyPro.questions(id)){
            course.addView(label((++questionNumber)+". "+pair[0],16));
            TextView answer=label(pair[1],15);answer.setVisibility(View.GONE);
            Button reveal=button("Afficher la réponse",()->{});reveal.setOnClickListener(v->{boolean open=answer.getVisibility()==View.VISIBLE;answer.setVisibility(open?View.GONE:View.VISIBLE);reveal.setText(open?"Afficher la réponse":"Masquer la réponse");});
            course.addView(reveal);course.addView(answer);
        }
        course.addView(button("Référence technique complémentaire",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(OralAcademyPro.source(id))));}catch(Exception e){toast("Navigateur indisponible");}}));
        course.addView(button("Jury IA locale — questions et retour indicatif",()->{
            dialog.dismiss();openTutor("Agis comme jury d'entraînement SSIAP 2. Pose une question technique sur "+OralAcademy.title(id)+" puis commente ma réponse, sans inventer de règle. Ne prononce pas d'aptitude officielle.",OralAcademy.DATA[id][1]+" "+OralAcademy.DATA[id][3]+" "+OralAcademy.DATA[id][4]);}));
        course.addView(button("Ajouter le cours à mes notes / export PDF",()->{if(blocked||locked)return;JSONObject n=blank();put(n,"title","Oral SSIAP 2 : "+OralAcademy.title(id));put(n,"category","Formation");put(n,"tags","oral SSIAP 2");put(n,"content",OralAcademyPro.export(id));dialog.dismiss();showEditor(n);}));
        course.addView(button("Consulter le référentiel",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(OralAcademy.URL)));}catch(Exception e){toast("Navigateur indisponible");}}));
        course.addView(label("Auto-évaluation (non officielle)",18));
        android.content.SharedPreferences oralPrefs=getSharedPreferences("ssiap-oral",MODE_PRIVATE);
        final int[] mask={oralPrefs.getInt("eval-"+id,0)&31};TextView score=label("Critères cochés : "+Integer.bitCount(mask[0])+"/5 · indicatif",16);course.addView(score);
        int criterionIndex=0;
        for(String criterion:new String[]{"Pertinence et exactitude techniques (critère principal)","Objectif et plan clairs","Exemple adapté","Questions et corrigé","Respect du temps et des limites de sécurité"}){
            final int bit=1<<criterionIndex++;CheckBox cb=new CheckBox(this);cb.setText(criterion);cb.setTextColor(fg);cb.setChecked((mask[0]&bit)!=0);course.addView(cb);
            cb.setOnCheckedChangeListener((v,checked)->{if(checked)mask[0]|=bit;else mask[0]&=~bit;oralPrefs.edit().putInt("eval-"+id,mask[0]).apply();score.setText("Critères cochés : "+Integer.bitCount(mask[0])+"/5 · indicatif");});
        }
        dialog.setOnDismissListener(d->{handler.removeCallbacks(tick[0]);if(oralSpeechDialog==dialog){oralSpeechDialog=null;if(tutorTts!=null)tutorTts.stop();}});dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private Bitmap atlasImage(LibraryAtlas.Scene scene,int sample){
        return scene==null?null:assetImage(scene.asset,sample);
    }

    Bitmap assetImage(String asset,int sample){
        BitmapFactory.Options options=new BitmapFactory.Options();
        options.inSampleSize=sample;
        try(InputStream in=getAssets().open(asset)){
            return BitmapFactory.decodeStream(in,null,options);
        }catch(IOException e){
            Log.w("CalepinNative","Illustration indisponible "+asset,e);
            return null;
        }
    }

    private void addAtlasImage(LinearLayout page,Bitmap image,String title,String caption){
        ImageView view=new ImageView(this);
        view.setAdjustViewBounds(true);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setMaxHeight(dp(245));
        view.setImageBitmap(image);
        view.setContentDescription("Agrandir l’illustration · "+title);
        Runnable zoom=()->showIllustration(image,caption,title);
        view.setOnClickListener(v->zoom.run());
        page.addView(view,new LinearLayout.LayoutParams(-1,-2));
        page.addView(button("Agrandir l’image",zoom));
    }

    private void atlasObservation(LinearLayout page,SsiapLibrary.Sheet sheet){
        LibraryAtlas.Scene scene=LibraryAtlas.forId(sheet.id);
        Bitmap image=atlasImage(scene,1);
        if(image==null)return;
        LinearLayout card=professionalPanel();
        professionalHeading(card,"Observer la scène · Illustration IA");
        addAtlasImage(card,image,sheet.title,scene.question);
        card.addView(label(scene.question,16));
        TextView answer=label(scene.explanation,16);
        answer.setTextIsSelectable(true);
        answer.setVisibility(View.GONE);
        Button reveal=button("Voir le corrigé visuel",()->{});
        reveal.setOnClickListener(v->{
            boolean open=answer.getVisibility()!=View.VISIBLE;
            answer.setVisibility(open?View.VISIBLE:View.GONE);
            reveal.setText(open?"Masquer le corrigé visuel":"Voir le corrigé visuel");
            if(open)answer.post(()->answer.requestRectangleOnScreen(new android.graphics.Rect(0,0,answer.getWidth(),answer.getHeight())));
        });
        card.addView(reveal);
        card.addView(answer);
        page.addView(card);
    }

    private void atlasQuiz(List<LibraryAtlas.Scene> questions){
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();
        layout.setBackgroundColor(bg);
        layout.setPadding(dp(12),dp(8),dp(12),dp(6));
        LinearLayout nav=horizontal();
        TextView progress=label("",15);progress.setTextColor(accent);
        equal(nav,progress);equal(nav,button("Fermer le quiz",d::dismiss));layout.addView(nav);
        ScrollView scroll=new ScrollView(this);
        LinearLayout body=vertical();scroll.addView(body);
        layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        List<LibraryAtlas.Scene> retry=new ArrayList<>();
        Runnable[] render=new Runnable[1];
        int[] step={0};
        render[0]=()->{
            body.removeAllViews();
            scroll.scrollTo(0,0);
            int i=step[0],n=questions.size();
            int score=i-retry.size();
            if(i==n){
                progress.setText("Bilan · "+score+" / "+n);
                professionalHeading(body,"Reconnaître les types d’ERP");
                body.addView(label(score+" bonne(s) réponse(s) sur "+n,18));
                if(!retry.isEmpty()){
                    body.addView(button("Reprendre mes erreurs",()->{d.dismiss();atlasQuiz(retry);}));
                    for(LibraryAtlas.Scene s:retry)body.addView(label("Type "+s.code+" · "+s.place,15));
                }
                body.addView(button("Nouvelle série de 16",()->{d.dismiss();atlasQuiz(LibraryAtlas.quiz());}));
                return;
            }
            LibraryAtlas.Scene s=questions.get(i);
            progress.setText("Photo "+(i+1)+" / "+n+"   ·   "+score+" pt");
            professionalHeading(body,"Quel type d’ERP correspond au scénario ?");
            Bitmap image=atlasImage(s,1);
            if(image!=null)addAtlasImage(body,image,"Exercice ERP",s.place);
            body.addView(label("Scène fictive · "+s.place,16));
            LinearLayout options=vertical();body.addView(options);
            for(LibraryAtlas.Scene choice:LibraryAtlas.choices(s)){
                options.addView(button("Type "+choice.code,()->{
                    if(step[0]!=i)return;
                    step[0]++;
                    boolean correct=s==choice;
                    if(!correct)retry.add(s);
                    progress.setText("Photo "+(i+1)+" / "+n+"   ·   "+(step[0]-retry.size())+" pt");
                    options.removeAllViews();
                    professionalHeading(options,correct?"Bonne réponse":"À revoir · Votre choix était "+choice.code);
                    options.addView(label("Type "+s.code+" · "+s.place,18));
                    options.addView(label(s.explanation,16));
                    if(!correct)options.addView(label("Dans ce quiz, le type "+choice.code+" correspond à « "+choice.place+" ».",15));
                    options.addView(button(i+1==n?"Voir le bilan":"Image suivante",render[0]));
                    options.post(()->scroll.smoothScrollTo(0,options.getTop()));
                }));
            }
            body.addView(label("Illustration IA. La photo seule ne détermine pas le classement réel. Exercice de mémorisation, sans valeur officielle.",13));
            body.addView(button("Source · Article GN 1",()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(LibraryAtlas.GN1)));}
                catch(Exception e){toast("Navigateur indisponible");}
            }));
        };
        render[0].run();
        finishCollectiveDialog(d,layout);
    }

    private void openLibrary(){showLibrary("",0,false,0);}
    private void showLibrary(String query,int selectedTheme,boolean onlyFavorites,int selectedLevel){
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(6),dp(12),dp(6));layout.setBackgroundColor(bg);
        LinearLayout nav=horizontal();
        TextView heading=label("Encyclopédie SSIAP",18);heading.setTextColor(accent);
        equal(nav,heading);equal(nav,button("Fermer encyclopédie",dialog::dismiss));layout.addView(nav);
        EditText search=field("Rechercher une fiche",query,false);layout.addView(search);
        TextView count=label("",13);layout.addView(count);
        ListView list=new ListView(this);list.setDividerHeight(dp(4));
        layout.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout tools=vertical();list.addHeaderView(tools,null,false);
        tools.addView(label(SsiapLibrary.SHEETS.length+" fiches illustrées · hors connexion",15));
        LinearLayout libraryNav=horizontal();
        equal(libraryNav,button("Quiz ERP en images",()->atlasQuiz(LibraryAtlas.quiz())));
        equal(libraryNav,button("50 schémas SSIAP",this::showSsiapDiagrams));
        tools.addView(libraryNav);
        tools.addView(button("Réglementation Expert",this::showSsiapRegulations));
        LinearLayout filters=horizontal();Spinner theme=spinner(SsiapLibrary.THEMES,selectedTheme,"Thème encyclopédie");equal(filters,theme);
        Spinner level=spinner(new String[]{"Tous niveaux","SSIAP 1","SSIAP 2"},selectedLevel,"Niveau encyclopédie");equal(filters,level);tools.addView(filters);
        CheckBox favorites=new CheckBox(this);favorites.setText("Mes fiches favorites");favorites.setTextColor(fg);favorites.setChecked(onlyFavorites);tools.addView(favorites);
        CheckBox newOnly=new CheckBox(this);newOnly.setText("250 nouvelles fiches Knowledge / Atlas / Ultra Expert");newOnly.setTextColor(fg);tools.addView(newOnly);
        List<SsiapLibrary.Sheet> matches=new ArrayList<>();
        Set<String> saved=libraryFavorites();
        android.util.LruCache<String,Bitmap> thumbs=new android.util.LruCache<>(24);
        BaseAdapter adapter=new BaseAdapter(){
            public int getCount(){return matches.size();}
            public Object getItem(int position){return matches.get(position);}
            public long getItemId(int position){return position;}
            public View getView(int position,View recycled,android.view.ViewGroup parent){
                SsiapLibrary.Sheet sheet=matches.get(position);
                Button row=recycled instanceof Button?(Button)recycled:button("",()->{});
                row.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
                row.setTextSize(15);
                row.setCompoundDrawablePadding(dp(12));
                row.setText(sheet.title+"\n"+sheet.level+(saved.contains(sheet.id)?" · Favori":""));
                LibraryAtlas.Scene scene=LibraryAtlas.forId(sheet.id);
                android.graphics.drawable.BitmapDrawable thumb=null;
                if(scene!=null){
                    Bitmap small=thumbs.get(scene.asset);
                    if(small==null){small=atlasImage(scene,4);if(small!=null)thumbs.put(scene.asset,small);}
                    if(small!=null){
                        thumb=new android.graphics.drawable.BitmapDrawable(getResources(),small);
                        thumb.setBounds(0,0,dp(78),dp(78)*small.getHeight()/small.getWidth());
                    }
                }
                row.setCompoundDrawablesRelative(thumb,null,null,null);
                row.setOnClickListener(v->{
                    hideKeyboard();
                    showLibrarySheet(sheet,dialog,()->{
                        saved.clear();saved.addAll(libraryFavorites());
                        if(favorites.isChecked()&&!saved.contains(sheet.id))matches.remove(sheet);
                        count.setText(matches.size()+" fiche(s)");
                        notifyDataSetChanged();
                    });
                });
                return row;
            }
        };
        list.setAdapter(adapter);
        Runnable refresh=()->{
            matches.clear();
            String text=search.getText().toString();
            for(int index=0;index<SsiapLibrary.SHEETS.length;index++){
                SsiapLibrary.Sheet sheet=SsiapLibrary.SHEETS[index];
                if(newOnly.isChecked()&&index<KnowledgeExpert.BASE_COUNT)continue;
                if(SsiapLibrary.matchesLevel(sheet,level.getSelectedItemPosition())&&
                    SsiapLibrary.matches(sheet,text,SsiapLibrary.THEMES[Math.max(0,theme.getSelectedItemPosition())],favorites.isChecked(),saved))matches.add(sheet);
            }
            count.setText(matches.isEmpty()?"Aucune fiche correspondante.":matches.size()+" fiche(s)");
            adapter.notifyDataSetChanged();
            list.setSelection(text.isEmpty()||matches.isEmpty()?0:1);
        };
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});
        selection(theme,refresh);selection(level,refresh);favorites.setOnCheckedChangeListener((v,c)->refresh.run());newOnly.setOnCheckedChangeListener((v,c)->refresh.run());refresh.run();
        finishCollectiveDialog(dialog,layout);
    }
    private void appendSsiapDiagram(LinearLayout content,int kind){
        TextView title=label(SsiapDiagrams.TITLES[kind],20);title.setTextColor(accent);content.addView(title);
        SsiapDiagrams diagram=new SsiapDiagrams(this,kind,fg,accent);
        content.addView(diagram,new LinearLayout.LayoutParams(-1,dp(195)));
        content.addView(button("Agrandir — "+SsiapDiagrams.TITLES[kind],()->showDiagramViewer(kind)));
        content.addView(label(SsiapDiagrams.DESCRIPTIONS[kind],15));
        content.addView(label("Références pédagogiques d’approfondissement · schéma de principe non dimensionné",13));
        for(int i=0;i<SsiapDiagrams.REFERENCES[kind].length;i++){
            final String url=SsiapDiagrams.URLS[kind][i];
            content.addView(button(SsiapDiagrams.REFERENCES[kind][i],()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("Navigateur indisponible");}
            }));
        }
    }
    private void showSsiapRegulations(){
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView heading=label("Réglementation Pro",23);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(label(SsiapRegulations.CHECKED,13));
        layout.addView(button("Fermer réglementation",dialog::dismiss));
        EditText search=field("Rechercher un article (MS 53, DF 1…)", "",false);layout.addView(search);
        Spinner theme=spinner(SsiapRegulations.THEMES,0,"Thème réglementation");layout.addView(theme);
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-regulation",MODE_PRIVATE);
        TextView progress=label("",13);layout.addView(progress);
        CheckBox wrongOnly=new CheckBox(this);wrongOnly.setText("Réviser mes erreurs");wrongOnly.setTextColor(fg);layout.addView(wrongOnly);
        CheckBox favoriteOnly=new CheckBox(this);favoriteOnly.setText("Mes références favorites");favoriteOnly.setTextColor(fg);layout.addView(favoriteOnly);
        TextView count=label("",13);layout.addView(count);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout entries=vertical();scroll.addView(entries);
        final Runnable[] refreshRegulation={null};
        Runnable refresh=()->{
            entries.removeAllViews();int found=0,done=0,correct=0;
            if(search.getText().toString().trim().isEmpty()){
                entries.addView(button("Série réglementaire · 20 QCU",()->showRegulationQuiz(Math.max(0,theme.getSelectedItemPosition()),wrongOnly.isChecked(),refreshRegulation[0])));
                entries.addView(button("Historique réglementaire",this::showRegulationHistory));
            }
            for(SsiapRegulations.Entry entry:SsiapRegulations.ENTRIES){
                int state=prefs.getInt("answer-"+entry.code,0);if(state!=0)done++;if(state==1)correct++;
                if(wrongOnly.isChecked()&&state!=-1)continue;
                if(favoriteOnly.isChecked()&&!prefs.getBoolean("favorite-"+entry.code,false))continue;
                if(!SsiapRegulations.matches(entry,search.getText().toString(),Math.max(0,theme.getSelectedItemPosition())))continue;
                found++;entries.addView(button(entry.code+" — "+entry.title,()->showSsiapRegulationEntry(entry,refreshRegulation[0])));
            }
            progress.setText("Progression : "+done+"/"+SsiapRegulations.ENTRIES.length+" · Bonnes réponses : "+correct+"/"+done);
            count.setText(found+" référence(s)");if(found==0)entries.addView(label("Aucune référence correspondante",15));
        };
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});
        refreshRegulation[0]=refresh;selection(theme,refresh);wrongOnly.setOnCheckedChangeListener((v,c)->refresh.run());favoriteOnly.setOnCheckedChangeListener((v,c)->refresh.run());refresh.run();
        layout.setFocusableInTouchMode(true);layout.requestFocus();dialog.setContentView(layout);dialog.show();
        if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void showRegulationQuiz(int selectedTheme,boolean onlyWrong,Runnable onReturn){
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-regulation",MODE_PRIVATE);
        ArrayList<SsiapRegulations.Entry> list=new ArrayList<>();
        for(SsiapRegulations.Entry e:SsiapRegulations.ENTRIES)if(SsiapRegulations.matches(e,"",selectedTheme)&&(!onlyWrong||prefs.getInt("answer-"+e.code,0)==-1))list.add(e);
        if(list.isEmpty()){toast("Aucune question disponible");return;}
        Collections.shuffle(list);final List<SsiapRegulations.Entry> series=new ArrayList<>(list.subList(0,Math.min(20,list.size())));
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        layout.addView(label("Entraînement réglementaire",23));layout.addView(button("Quitter la série",dialog::dismiss));
        TextView progress=label("",16);layout.addView(progress);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=vertical();scroll.addView(area);
        final int[] cursor={0},score={0};final Runnable[] render={null};
        render[0]=()->{
            area.removeAllViews();scroll.scrollTo(0,0);
            if(cursor[0]>=series.size()){
                String result=String.format(Locale.FRANCE,"%d/%d · %.1f/20",score[0],series.size(),20.0*score[0]/series.size());
                String when=new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE).format(new Date());
                JSONArray history=new JSONArray();try{JSONArray old=new JSONArray(prefs.getString("history","[]"));for(int i=Math.max(0,old.length()-49);i<old.length();i++)history.put(old.optString(i));}catch(JSONException ignored){}
                history.put(when+" · "+SsiapRegulations.THEMES[selectedTheme]+" · "+result);
                prefs.edit().putString("history",history.toString()).apply();
                progress.setText("Série terminée");area.addView(label("Résultat : "+result,24));area.addView(button("Terminer",dialog::dismiss));return;
            }
            SsiapRegulations.Entry e=series.get(cursor[0]);progress.setText("Question "+(cursor[0]+1)+"/"+series.size()+" · "+score[0]+" bonne(s) réponse(s)");
            area.addView(label(e.code+" · "+e.theme,14));area.addView(label(e.question,20));
            LinearLayout answers=vertical();area.addView(answers);TextView correction=label("",16);
            Button next=button("Question suivante",()->{cursor[0]++;render[0].run();});next.setEnabled(false);
            ArrayList<String> options=new ArrayList<>(Arrays.asList(e.correct,e.wrong1,e.wrong2));Collections.shuffle(options);
            for(String option:options)answers.addView(button(option,()->{
                if(next.isEnabled())return;boolean ok=e.correct.equals(option);if(ok)score[0]++;
                prefs.edit().putInt("answer-"+e.code,ok?1:-1).apply();
                for(int i=0;i<answers.getChildCount();i++)answers.getChildAt(i).setEnabled(false);
                correction.setText((ok?"Bonne réponse":"Réponse incorrecte")+" — "+e.correct+"\n"+e.summary+"\nRéférence : "+e.code);next.setEnabled(true);
            }));
            area.addView(correction);area.addView(next);
        };
        dialog.setOnDismissListener(d->{if(onReturn!=null)onReturn.run();});
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}render[0].run();
    }
    private void showRegulationHistory(){
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-regulation",MODE_PRIVATE);
        StringBuilder report=new StringBuilder();
        try{JSONArray history=new JSONArray(prefs.getString("history","[]"));for(int i=history.length()-1;i>=0;i--)report.append(history.optString(i)).append("\n");}catch(JSONException ignored){}
        new AlertDialog.Builder(this).setTitle("Historique réglementaire").setMessage(report.length()==0?"Aucune série terminée":report.toString()).setPositiveButton("Fermer",null).show();
    }
    private void showSsiapRegulationEntry(SsiapRegulations.Entry entry,Runnable onReturn){
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView title=label(entry.code+" — "+entry.title,22);title.setTextColor(accent);layout.addView(title);
        layout.addView(button("Retour aux références",dialog::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content=vertical();scroll.addView(content);
        content.addView(label(entry.theme+" · "+SsiapRegulations.source(entry),14));
        android.content.SharedPreferences prefs=getSharedPreferences("ssiap-regulation",MODE_PRIVATE);
        CheckBox favorite=new CheckBox(this);favorite.setText("Référence favorite");favorite.setTextColor(fg);favorite.setChecked(prefs.getBoolean("favorite-"+entry.code,false));content.addView(favorite);
        favorite.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("favorite-"+entry.code,c).apply());
        content.addView(label("Résumé pédagogique (pas le texte officiel)",15));content.addView(label(entry.summary,17));
        content.addView(label(SsiapRegulations.CHECKED,13));
        content.addView(button("Consulter le texte officiel — Légifrance",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(entry.url)));}catch(Exception e){toast("Navigateur indisponible");}}));
        content.addView(label("QCU réglementaire",20));content.addView(label(entry.question,17));
        TextView result=label("",16);LinearLayout answers=vertical();
        ArrayList<String> options=new ArrayList<>(Arrays.asList(entry.correct,entry.wrong1,entry.wrong2));Collections.shuffle(options);
        for(String option:options){answers.addView(button(option,()->{
            boolean ok=entry.correct.equals(option);prefs.edit().putInt("answer-"+entry.code,ok?1:-1).apply();result.setText((ok?"Bonne réponse":"Réponse incorrecte")+" — "+entry.correct+"\nJustification : "+entry.summary+"\nRéférence : "+entry.code);
            for(int i=0;i<answers.getChildCount();i++)answers.getChildAt(i).setEnabled(false);
        }));}
        content.addView(answers);content.addView(result);content.addView(button("Recommencer la question",()->{result.setText("");for(int i=0;i<answers.getChildCount();i++)answers.getChildAt(i).setEnabled(true);}));
        content.addView(label(SsiapLibrary.NOTICE,13));
        dialog.setOnDismissListener(d->{if(onReturn!=null)onReturn.run();});
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void showDiagramViewer(int kind){
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(10),dp(8),dp(10),dp(8));layout.setBackgroundColor(bg);
        TextView title=label(SsiapDiagrams.TITLES[kind],20);title.setTextColor(accent);layout.addView(title);
        layout.addView(button("Fermer le schéma",dialog::dismiss));
        SsiapDiagrams diagram=new SsiapDiagrams(this,kind,fg,accent);diagram.enableInteraction();diagram.setBackground(panel(surface,outline,12));
        TextView zoom=label("Zoom : 100 %",15);zoom.setTextColor(accent);layout.addView(zoom);
        LinearLayout controls=horizontal();
        Runnable refresh=()->zoom.setText("Zoom : "+Math.round(diagram.diagramZoom()*100)+" %");
        equal(controls,button("Zoom −",()->{diagram.setDiagramZoom(diagram.diagramZoom()-0.5f);refresh.run();}));
        equal(controls,button("Zoom +",()->{diagram.setDiagramZoom(diagram.diagramZoom()+0.5f);refresh.run();}));
        equal(controls,button("100 %",()->{diagram.setDiagramZoom(1f);refresh.run();}));layout.addView(controls);
        layout.addView(diagram,new LinearLayout.LayoutParams(-1,0,1));
        layout.addView(label("Glissez le dessin agrandi pour le déplacer. Schéma pédagogique.",13));
        ScrollView legend=new ScrollView(this);legend.addView(label(SsiapDiagrams.DESCRIPTIONS[kind],14));layout.addView(legend,new LinearLayout.LayoutParams(-1,dp(70)));
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void showSsiapDiagrams(){
        hideKeyboard();
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setPadding(dp(12),dp(10),dp(12),dp(10));layout.setBackgroundColor(bg);
        TextView title=label("Schémas de mémorisation SSIAP",22);title.setTextColor(accent);layout.addView(title);
        layout.addView(button("Retour aux fiches",dialog::dismiss));
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content=vertical();scroll.addView(content);
        EditText filter=field("Rechercher un schéma","",false);
        layout.addView(filter,2);TextView count=label("",14);layout.addView(count,3);
        Runnable render=()->{
            content.removeAllViews();int matches=0;String query=ProfessionalSearch.normalize(filter.getText().toString());
            for(int i=0;i<SsiapDiagrams.TITLES.length;i++){
                String haystack=ProfessionalSearch.normalize(SsiapDiagrams.TITLES[i]+" "+SsiapDiagrams.DESCRIPTIONS[i]);
                if(!haystack.contains(query))continue;
                appendSsiapDiagram(content,i);matches++;
            }
            count.setText(matches+" schéma(s) sur "+SsiapDiagrams.TITLES.length);
            if(matches==0)content.addView(label("Aucun schéma correspondant.",15));
            content.addView(label(SsiapLibrary.NOTICE,13));scroll.scrollTo(0,0);
        };
        filter.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int f){}public void onTextChanged(CharSequence s,int st,int b,int c){render.run();}public void afterTextChanged(Editable e){}});
        layout.setFocusableInTouchMode(true);layout.requestFocus();render.run();
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);if(privacyEnabled())dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
    }
    private void showLibrarySheet(SsiapLibrary.Sheet sheet,android.app.Dialog parent,Runnable after){
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(12),dp(10),dp(12),dp(10));
        TextView heading=label(sheet.title,22);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(button("Retour encyclopédie",()->{dialog.dismiss();if(parent==null)openLibrary();}));
        if(after!=null)dialog.setOnDismissListener(ignored->after.run());
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout content=vertical();scroll.addView(content);
        content.addView(label(sheet.level+" · "+sheet.theme,13));
        CheckBox favorite=new CheckBox(this);favorite.setText("Fiche favorite");favorite.setTextColor(fg);favorite.setChecked(libraryFavorites().contains(sheet.id));content.addView(favorite);
        favorite.setOnCheckedChangeListener((v,c)->{Set<String> saved=libraryFavorites();if(c)saved.add(sheet.id);else saved.remove(sheet.id);if(!getSharedPreferences("ssiap-library",MODE_PRIVATE).edit().putStringSet("favorites",saved).commit())toast("Favori non sauvegardé");});
        atlasObservation(content,sheet);
        TextView description=label(sheet.summary,17);description.setTextIsSelectable(true);content.addView(description);
        TextView retain=label("À retenir",19);retain.setTextColor(accent);content.addView(retain);content.addView(label(sheet.tip,16));
        int diagramKind=SsiapDiagrams.forSheet(sheet.id);if(diagramKind>=0)appendSsiapDiagram(content,diagramKind);
        TextView recallTitle=label("Question de mémorisation",19);recallTitle.setTextColor(accent);content.addView(recallTitle);
        content.addView(label(sheet.question,16));TextView response=label(sheet.answer,16);response.setTextIsSelectable(true);response.setVisibility(View.GONE);
        Button reveal=button("Afficher la réponse",()->{});reveal.setOnClickListener(v->{boolean visible=response.getVisibility()==View.VISIBLE;response.setVisibility(visible?View.GONE:View.VISIBLE);reveal.setText(visible?"Afficher la réponse":"Masquer la réponse");});content.addView(reveal);content.addView(response);
        content.addView(label(SsiapLibrary.NOTICE+" Les liens sont des références d’approfondissement, pas une validation réglementaire article par article.",13));
        TextView source=label("Pour approfondir : "+sheet.reference+"\n"+SsiapLibrary.CHECKED,14);source.setTextIsSelectable(true);content.addView(source);
        content.addView(button("Consulter la référence",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(sheet.url)));}catch(Exception e){toast("Navigateur indisponible");}}));
        KnowledgeExpert.Entry knowledge=KnowledgeExpert.find(sheet.id);
        if(knowledge!=null){
            int courseLevel=sheet.level.equals("SSIAP 2")?2:1;
            for(SsiapOneProgram.Lesson lesson:programLessons(courseLevel))if(lesson.id().equals(knowledge.sequence)){
                content.addView(button("Cours associé — SSIAP "+courseLevel+" · "+lesson.id(),()->showProgramLesson(courseLevel,lesson,()->{})));break;
            }
            content.addView(label("Ajout Knowledge / Atlas / Ultra Expert · références d’approfondissement, à vérifier selon le site. Les règles techniques détaillées et leur applicabilité restent à vérifier.",13));
        }
        content.addView(button("Copier la fiche",()->{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText(sheet.title,sheet.asText()));toast("Fiche copiée");}}));
        content.addView(button("Ajouter à mes notes",()->{
            if(blocked||locked){toast("Carnet indisponible");return;}
            JSONObject n=blank();put(n,"title",sheet.title);put(n,"category","Formation");put(n,"tags","encyclopédie SSIAP");put(n,"content",sheet.asText());dialog.setOnDismissListener(null);dialog.dismiss();if(parent!=null)parent.dismiss();showEditor(n);
        }));
        dialog.setContentView(layout);dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    private void openAps(){
        if(!roundAvailable())return;
        hideKeyboard();
        new ApsUi().open();
    }

    /** Les résultats APS restent distincts des séries et préférences SSIAP. */
    private abstract class TrainingDialog {
        abstract void home();
        final android.app.Dialog dialog=new android.app.Dialog(NativeCalepinActivity.this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        final LinearLayout content=vertical();
        final ScrollView sc=new ScrollView(NativeCalepinActivity.this);
        final TextView heading=label("",18);
        final Button back=button("",()->{});
        Runnable up;
        void open(){
            LinearLayout layout=vertical();layout.setBackgroundColor(bg);
            layout.setPadding(dp(12),dp(8),dp(12),dp(8));
            if(android.os.Build.VERSION.SDK_INT>=30){
                layout.setOnApplyWindowInsetsListener((v,insets)->{
                    android.graphics.Insets edges=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                    v.setPadding(dp(12)+edges.left,dp(6)+edges.top,dp(12)+edges.right,dp(6)+edges.bottom);
                    return insets;
                });
            }
            LinearLayout nav=horizontal();nav.setGravity(Gravity.CENTER_VERTICAL);
            heading.setTextColor(accent);heading.setTypeface(null,android.graphics.Typeface.BOLD);
            nav.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
            nav.addView(back,new LinearLayout.LayoutParams(-2,-2));
            back.setOnClickListener(v->up.run());
            dialog.setOnKeyListener((d,key,event)->{
                if(key!=android.view.KeyEvent.KEYCODE_BACK)return false;
                if(event.getAction()==android.view.KeyEvent.ACTION_UP&&!event.isCanceled())up.run();
                return true;
            });
            layout.addView(nav);sc.addView(content);layout.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
            home();finishCollectiveDialog(dialog,layout);
        }
        void page(String name,String backText,Runnable action){
            heading.setText(name);back.setText(backText);up=action;
            content.removeAllViews();sc.scrollTo(0,0);
        }
        void text(String value,int size){content.addView(label(value,size));}
        void link(String title,Runnable go){
            content.addView(button(title,()->{if(roundAvailable())go.run();}));
        }
        String number(int n){return String.format(Locale.FRANCE,"%02d",n);}
    }

    private void openSst(){
        if(!roundAvailable())return;
        hideKeyboard();
        new SstUi().open();
    }

    private final class SstUi extends TrainingDialog {
        final android.content.SharedPreferences results=getSharedPreferences("formation-sst-v1",MODE_PRIVATE);
        final List<Integer> deck=new ArrayList<>();
        int position,score;
        int scene=-1,plsScene=-1;
        void scenarios(){
            page("SST Academy","Sommaire",this::home);
            text("20 interventions · 4 décisions par cas",20);
            text("Commencez par orienter les secours sur un plan fictif. Ensuite, chaque décision est corrigée avant de poursuivre. Le guidage est un exercice séparé, hors note.",15);
            for(int i=0;i<SstTraining.SCENES.length;i++){
                final int index=i;
                link((results.getBoolean("done."+i,false)?"✓ ":"")+SstTraining.SCENES[i],()->plan(index,false));
            }
        }
        void plan(int index,boolean missed){
            page("Plan du site","Cas",this::scenarios);
            text(SstTraining.SCENES[index],20);
            text("Exercice de guidage · Le PC doit indiquer une entrée aux secours avant leur arrivée. Restez au point d’accueil.",15);
            int blocked=new int[]{1,0,0,1,1,0,1,0,1,0,0,1,0,1,0,1,1,0,0,1}[index];
            int target=index%3;
            Bitmap bitmap=Bitmap.createBitmap(840,460,Bitmap.Config.ARGB_8888);
            android.graphics.Canvas c=new android.graphics.Canvas(bitmap);
            android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setTextAlign(android.graphics.Paint.Align.CENTER);
            p.setTextSize(32);
            p.setFakeBoldText(true);
            c.drawColor(0xff102335);
            for(int i=0;i<3;i++){
                int x=150+270*i;
                p.setColor(i==target?0xff88ede2:0xff344f66);
                c.drawRoundRect(x-121,22,x+121,158,14,14,p);
                p.setColor(i==target?0xff102335:0xffe8f6ff);
                c.drawText("Zone "+(i+1),x,81,p);
                if(i==target)c.drawText("VICTIME",x,128,p);
            }
            p.setColor(0xffc5d9eb);
            p.setStrokeWidth(12);
            c.drawLine(150+270*target,158,150+270*target,224,p);
            c.drawLine(144,224,696,224,p);
            for(int i=0;i<2;i++){
                int x=150+540*i;
                p.setColor(0xffc5d9eb);
                c.drawLine(x,224,x,359,p);
                if(i==blocked){
                    p.setColor(0xffffa08a);
                    c.drawLine(x-30,260,x+30,320,p);
                    c.drawLine(x-30,320,x+30,260,p);
                }
                c.drawRoundRect(x-120,354,x+120,433,16,16,p);
                p.setColor(0xff102335);
                c.drawText(i==0?"Entrée A":"Entrée B",x,404,p);
            }
            ImageView map=new ImageView(NativeCalepinActivity.this);
            map.setImageBitmap(bitmap);
            map.setAdjustViewBounds(true);
            map.setContentDescription("Victime en zone "+(target+1)+". Passage barré depuis "+(blocked==0?"A":"B"));
            content.addView(map,new LinearLayout.LayoutParams(-1,-2));
            text(missed?"Ce passage est fermé. Suivez le trajet sans croix.":"La croix indique une voie fermée. Quelle entrée donner ?",16);
            for(int i=0;i<2;i++){
                final int choice=i;
                link(i==0?"Entrée A":"Entrée B",()->{
                    if(choice==blocked){plan(index,true);return;}
                    scene=index;plsScene=-1;
                    deck.clear();
                    for(int step=0;step<SstTraining.STEPS;step++)
                        deck.add(SstTraining.FIRST_CASE+index*SstTraining.STEPS+step);
                    position=score=0;
                    question();
                });
            }
        }

        void home(){
            page("SST Academy","Fermer SST",dialog::dismiss);
            text("Sauveteur secouriste du travail",21);
            text("16 fiches illustrées · Observez la scène et vérifiez votre réponse.",15);
            text("Révision hors ligne. Ne remplace ni la pratique encadrée ni la certification. En urgence, alertez sans attendre le 15, le 18 ou le 112.",15);
            int read=0,errors=0;
            for(int i=0;i<SstTraining.LESSONS.length;i++)if(results.getBoolean("read."+i,false))read++;
            for(int i=0;i<SstTraining.QUESTIONS.length;i++)if(results.getBoolean("error."+i,false))errors++;
            boolean[] certState=criteriaState();
            int acquiredComp=0;
            for(int i=0;i<SstTraining.COMPETENCES.length;i++)if(SstTraining.isCompetenceAcquired(i,certState))acquiredComp++;
            SstTraining.MacStatus mac=SstTraining.evaluateMac(results.getString("path.date",""),java.time.LocalDate.now());
            text(read+" / "+SstTraining.LESSONS.length+" fiches lues · Dernière série "+results.getString("last","—"),15);
            text("Compétences auto-évaluées : "+acquiredComp+" / "+SstTraining.COMPETENCES.length+" · Suivi MAC : "+mac.label+(mac.dueDateFr.isEmpty()?"":" ("+mac.dueDateFr+")"),14);
            link("Programme officiel INRS · Compétences & auto-évaluation",this::programHub);
            link("Parcours initial (14 h) & suivi MAC (24 mois)",this::pathTracker);
            link("Simulateur · 20 interventions",this::scenarios);
            link("Formation PLS · Procédure INRS & situations",this::plsHub);
            link("QCM visuel · "+SstQuestionImage.VISUAL_COUNT+" questions sur images",this::startVisualQuiz);
            link("Série express · 20 questions",()->start(false,20));
            link("QCM SST · "+SstTraining.QUESTIONS.length+" situations",()->start(false));
            if(errors>0)link("Revoir mes erreurs · "+errors,()->start(true));
            String group="";
            for(int i=0;i<SstTraining.LESSONS.length;i++){
                final int index=i;
                SstTraining.Lesson l=SstTraining.LESSONS[i];
                if(!l.group.equals(group)){group=l.group;text(group,19);}
                link((results.getBoolean("read."+i,false)?"✓ ":"")+number(i+1)+" · "+l.title,()->lesson(index,this::home));
            }
            references();
            text("Backup Pro conserve les lectures, la progression PLS, l’auto-évaluation des compétences, le suivi MAC, les cas terminés, les erreurs et le dernier résultat.",14);
        }
        void visual(int index,SstTraining.Lesson l){
            SstTraining.Visual v=SstTraining.VISUALS[index];
            try(InputStream in=getAssets().open("sst/"+index+".webp")){
                Bitmap picture=BitmapFactory.decodeStream(in);
                if(picture!=null){
                    ImageView preview=new ImageView(NativeCalepinActivity.this);
                    preview.setAdjustViewBounds(true);
                    preview.setImageBitmap(picture);
                    preview.setContentDescription(v.caption);
                    Runnable enlarge=()->showIllustration(picture,v.caption,l.title);
                    preview.setOnClickListener(view->enlarge.run());
                    content.addView(preview,new LinearLayout.LayoutParams(-1,-2));
                    text(v.caption+" · Illustration IA",14);
                    link("Agrandir l’image",enlarge);
                }
            }catch(IOException e){Log.w("CalepinNative","Image SST "+index,e);}
            text(v.prompt,18);
            TextView correction=label(v.explanation,16);
            correction.setVisibility(View.GONE);
            content.addView(correction);
            Button reveal=button("Voir la réponse",()->{});
            reveal.setOnClickListener(view->{
                boolean hidden=correction.getVisibility()!=View.VISIBLE;
                correction.setVisibility(hidden?View.VISIBLE:View.GONE);
                reveal.setText(hidden?"Masquer la réponse":"Voir la réponse");
                if(hidden)correction.announceForAccessibility(v.explanation);
            });
            content.addView(reveal);
        }
        void references(){
            text("Programme INRS · Document de référence SST V9, décembre 2026. Pour les gestes, synthèse de l’aide-mémoire ED 4085 révisé en mars 2026. L’édition de décembre 2026 est annoncée par l’INRS mais son contenu intégral n’a pas été vérifié ici.",14);
            text("Ces scènes servent à observer une situation. Apprenez les gestes avec un formateur SST et suivez les consignes des secours en cas d’urgence.",14);
            link("Consulter ED 4085 sur inrs.fr ↗",()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.inrs.fr/media.html?refINRS=ED+4085")));}
                catch(Exception ex){toast("Navigateur indisponible");}
            });
        }
        void lesson(int index,Runnable previous){
            SstTraining.Lesson l=SstTraining.LESSONS[index];
            page("SST · "+number(index+1),"Retour",previous);
            text(l.group,15);
            text(l.title,21);
            visual(index,l);
            text("Points clés",19);
            for(String p:l.paragraphs)text(p,17);
            text("Sources · INRS V9 (12/2026) et ED 4085 (03/2026). Détails au sommaire SST.",13);
            link("Marquer comme lue et revenir",()->{
                results.edit().putBoolean("read."+index,true).apply();
                previous.run();
            });
            if(index+1<SstTraining.LESSONS.length)link("Lire la suite",()->{
                results.edit().putBoolean("read."+index,true).apply();
                lesson(index+1,previous);
            });
        }
        void plsHub(){
            page("Formation PLS · INRS","Sommaire",this::home);
            text("Position latérale de sécurité (PLS)",21);
            text("Procédure officielle INRS sur différentes situations. Support de révision hors ligne non certifiant : pratiquer les gestes avec un formateur SST. En urgence, alerter le 15, le 18 ou le 112.",14);
            int sitRead=0,done=0;
            for(int i=0;i<SstTraining.PLS_SITUATIONS.length;i++)if(results.getBoolean("pls.sit."+i,false))sitRead++;
            for(int i=0;i<SstTraining.PLS_SCENES.length;i++)if(results.getBoolean("pls.done."+i,false))done++;
            text(sitRead+" / "+SstTraining.PLS_SITUATIONS.length+" situations lues · "+done+" / "+SstTraining.PLS_SCENES.length+" mises en situation PLS",15);
            link((results.getBoolean("pls.step.read",false)?"✓ ":"")+"Fiche pas-à-pas · Mise en PLS (14 étapes INRS)",this::plsProcedure);
            link("QCM ciblé PLS · "+SstTraining.PLS_QUESTION_COUNT+" questions",this::startPlsQuiz);
            text("Situations particulières INRS ("+SstTraining.PLS_SITUATIONS.length+")",19);
            for(int i=0;i<SstTraining.PLS_SITUATIONS.length;i++){
                final int index=i;
                SstTraining.PlsSituation s=SstTraining.PLS_SITUATIONS[i];
                link((results.getBoolean("pls.sit."+i,false)?"✓ ":"")+number(i+1)+" · "+s.title,()->plsSituation(index));
            }
            text("Mises en situation guidées PLS ("+SstTraining.PLS_SCENES.length+")",19);
            for(int i=0;i<SstTraining.PLS_SCENES.length;i++){
                final int index=i;
                link((results.getBoolean("pls.done."+i,false)?"✓ ":"")+SstTraining.PLS_SCENES[i],()->startPlsScene(index));
            }
            text(SstTraining.PLS_SOURCE,13);
            link("Consulter ED 4085 sur inrs.fr ↗",()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.inrs.fr/media.html?refINRS=ED+4085")));}
                catch(Exception ex){toast("Navigateur indisponible");}
            });
            link("Guide technique SST sur inrs.fr ↗",()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.inrs.fr/dam/inrs/PDF/guide-technique-sst.pdf")));}
                catch(Exception ex){toast("Navigateur indisponible");}
            });
        }
        void plsProcedure(){
            page("Procédure PLS · INRS","Formation PLS",this::plsHub);
            text("Mise en PLS pas-à-pas (14 étapes)",21);
            text("Victime qui ne répond pas, ne réagit pas et respire normalement à la suite d’un évènement non traumatique.",15);
            String phase="";
            for(SstTraining.PlsStep step:SstTraining.PLS_STEPS){
                if(!step.phase.equals(phase)){phase=step.phase;text(phase,18);}
                text(step.order+". "+step.action,16);
                text("Pourquoi : "+step.rationale,14);
            }
            text(SstTraining.PLS_SOURCE,13);
            link("Marquer la procédure comme lue",()->{
                results.edit().putBoolean("pls.step.read",true).apply();
                plsHub();
            });
            link("Tester mes acquis PLS · QCM ciblé",this::startPlsQuiz);
        }
        void plsSituation(int index){
            SstTraining.PlsSituation s=SstTraining.PLS_SITUATIONS[index];
            page("PLS · Situation "+number(index+1),"Formation PLS",this::plsHub);
            text(s.title,21);
            text("Contexte",17);
            text(s.context,16);
            text("Conduite à tenir INRS",17);
            text(s.conduct,16);
            text("Point de vigilance",17);
            text(s.vigilance,15);
            text("Référence · "+s.sourceRef,13);
            link("Marquer comme lue et revenir",()->{
                results.edit().putBoolean("pls.sit."+index,true).apply();
                plsHub();
            });
            if(index+1<SstTraining.PLS_SITUATIONS.length)link("Situation suivante",()->{
                results.edit().putBoolean("pls.sit."+index,true).apply();
                plsSituation(index+1);
            });
        }
        void startPlsScene(int index){
            scene=-1;plsScene=index;
            deck.clear();
            for(int step=0;step<SstTraining.PLS_STEPS_PER_SCENE;step++)
                deck.add(SstTraining.PLS_FIRST_CASE+index*SstTraining.PLS_STEPS_PER_SCENE+step);
            position=score=0;
            question();
        }
        boolean[] criteriaState(){
            boolean[] state=new boolean[SstTraining.CRITERIA.length];
            for(int i=0;i<SstTraining.CRITERIA.length;i++)state[i]=results.getBoolean("cert."+i,false);
            return state;
        }
        void programHub(){
            page("Programme officiel SST · INRS","Sommaire",this::home);
            text("Référentiel officiel INRS (V9 · 12/2026)",21);
            text("2 domaines (Prévention puis Secours), 6 compétences officielles V9 (avec correspondance V8 C1–C8), formation initiale 14 h minimum, MAC 7 h tous les 24 mois.",14);
            boolean[] state=criteriaState();
            int acquired=0,checked=0;
            for(boolean b:state)if(b)checked++;
            for(int i=0;i<SstTraining.COMPETENCES.length;i++)if(SstTraining.isCompetenceAcquired(i,state))acquired++;
            text(acquired+" / "+SstTraining.COMPETENCES.length+" compétences auto-évaluées acquises · "+checked+" / "+SstTraining.CRITERIA.length+" indicateurs cochés",15);
            String domain="";
            for(int i=0;i<SstTraining.COMPETENCES.length;i++){
                final int index=i;
                SstTraining.Competence c=SstTraining.COMPETENCES[i];
                if(!c.domain.equals(domain)){domain=c.domain;text(domain,19);}
                int lRead=0;
                for(int l:c.lessonIndices)if(results.getBoolean("read."+l,false))lRead++;
                int cChecked=0,cTotal=0;
                for(int k=0;k<SstTraining.CRITERIA.length;k++)if(SstTraining.CRITERIA[k].competence==i){cTotal++;if(state[k])cChecked++;}
                boolean ok=SstTraining.isCompetenceAcquired(i,state);
                String badge=ok?"✓ Acquis":(cChecked>0?"En cours":"À évaluer");
                link(c.code+" · "+c.shortTitle+" · "+badge+" ("+lRead+"/"+c.lessonIndices.length+" fiches · "+cChecked+"/"+cTotal+" critères)",()->competenceDetail(index));
            }
            text("Épreuves certificatives (formation initiale) : Épreuve 1 (7 min · secours C3–C6 sur accident simulé) et Épreuve 2 (5 min · prévention C1–C2).",14);
            text(SstTraining.OFFICIAL_PROGRAM_SOURCE,13);
            link("Document de référence SST V9 sur inrs.fr ↗",()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.inrs.fr/dam/jcr:19c32df0-7404-4608-8bb9-f5bb3557b6cb/document-reference-sst.pdf")));}
                catch(Exception ex){toast("Navigateur indisponible");}
            });
        }
        void competenceDetail(int index){
            SstTraining.Competence c=SstTraining.COMPETENCES[index];
            page("SST · "+c.code+" "+c.shortTitle,"Programme",this::programHub);
            text(c.domain+" · "+c.v8Mapping,14);
            text(c.code+" · "+c.title,20);
            text(c.exam,14);
            text("Objectifs opérationnels",17);
            text(c.objective,15);
            boolean[] state=criteriaState();
            boolean ok=SstTraining.isCompetenceAcquired(index,state);
            int lRead=0;
            for(int l:c.lessonIndices)if(results.getBoolean("read."+l,false))lRead++;
            int sDone=0;
            for(int s:c.sceneIndices)if(results.getBoolean("done."+s,false))sDone++;
            int[] qs=SstTraining.questionsForCompetence(index);
            int qErr=0;
            for(int q:qs)if(results.getBoolean("error."+q,false))qErr++;
            text("Avancement : "+lRead+" / "+c.lessonIndices.length+" fiches · "+sDone+" / "+c.sceneIndices.length+" interventions · "+qs.length+" QCM ("+qErr+" à revoir)",15);
            link("QCM ciblé "+c.code+" · "+qs.length+" questions",()->startCompetenceQuiz(index));
            text("Grille d’auto-évaluation (modèle certification INRS)",18);
            text("Auto-évaluation "+c.code+" : "+(ok?"Acquis (tous les incontournables validés)":"Non acquis (validez les indicateurs incontournables)"),15);
            for(int k=0;k<SstTraining.CRITERIA.length;k++){
                SstTraining.Criterion cr=SstTraining.CRITERIA[k];
                if(cr.competence!=index)continue;
                final int critIndex=k;
                boolean checked=state[k];
                String prefix=checked?"✓ Acquis · ":"☐ Non acquis · ";
                String tag=cr.essential?" [Incontournable]":"";
                link(prefix+cr.label+tag,()->{
                    results.edit().putBoolean("cert."+critIndex,!checked).apply();
                    competenceDetail(index);
                });
            }
            text("Fiches associées ("+c.lessonIndices.length+")",18);
            for(int l:c.lessonIndices){
                final int lIdx=l;
                SstTraining.Lesson lesson=SstTraining.LESSONS[lIdx];
                link((results.getBoolean("read."+lIdx,false)?"✓ ":"")+number(lIdx+1)+" · "+lesson.title,()->lesson(lIdx,()->competenceDetail(index)));
            }
            if(c.includesPls)link("Ouvrir la formation PLS · 14 étapes et 10 situations INRS",this::plsHub);
            text("Mises en situation associées ("+c.sceneIndices.length+")",18);
            for(int s:c.sceneIndices){
                final int sIdx=s;
                link((results.getBoolean("done."+sIdx,false)?"✓ ":"")+SstTraining.SCENES[sIdx],()->plan(sIdx,false));
            }
        }
        void startCompetenceQuiz(int index){
            scene=-1;plsScene=-1;
            deck.clear();
            for(int q:SstTraining.questionsForCompetence(index))deck.add(q);
            java.util.Collections.shuffle(deck);
            position=score=0;
            question();
        }
        void pathTracker(){
            page("Parcours SST & MAC","Sommaire",this::home);
            text("Formation initiale (14 h) & recyclage MAC (24 mois)",21);
            text("Règles officielles INRS V9 (12/2026) : formation initiale de 14 heures minimum en présentiel (4 à 10 participants, entité habilitée niveau 1), puis recyclage MAC de 7 heures minimum tous les 24 mois.",15);
            boolean initDone=results.getBoolean("path.init.done",false);
            String type=results.getString("path.type","");
            String iso=results.getString("path.date","");
            SstTraining.MacStatus mac=SstTraining.evaluateMac(iso,java.time.LocalDate.now());
            text("Statut MAC : "+mac.label,19);
            text(mac.detail,15);
            link((initDone?"✓ ":"☐ ")+"Formation initiale SST (14 h) réalisée",()->{
                results.edit().putBoolean("path.init.done",!initDone).apply();
                pathTracker();
            });
            text("Dernier événement enregistré : "+(type.equals("mac")?"Recyclage MAC (7 h)":type.equals("initial")?"Formation initiale (14 h)":"Non précisé"),15);
            link((type.equals("initial")?"✓ ":"")+"Définir comme Formation initiale (14 h)",()->{
                results.edit().putString("path.type","initial").putBoolean("path.init.done",true).apply();
                pathTracker();
            });
            link((type.equals("mac")?"✓ ":"")+"Définir comme Recyclage MAC (7 h)",()->{
                results.edit().putString("path.type","mac").putBoolean("path.init.done",true).apply();
                pathTracker();
            });
            String displayDate=iso.isEmpty()?"":SstTraining.formatFrenchDate(java.time.LocalDate.parse(iso));
            text("Date du dernier certificat SST ou MAC (JJ/MM/AAAA)",16);
            EditText dateInput=field("Ex. 15/06/2025 ou 2025-06-15",displayDate,false);
            dateInput.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(10)});
            content.addView(dateInput);
            link("Enregistrer la date",()->{
                hideKeyboard();
                String parsed=SstTraining.parseUserDate(dateInput.getText().toString());
                if(parsed.isEmpty()){
                    toast("Date invalide · format JJ/MM/AAAA ou AAAA-MM-JJ");
                    return;
                }
                android.content.SharedPreferences.Editor ed=results.edit().putString("path.date",parsed).putBoolean("path.init.done",true);
                if(results.getString("path.type","").isEmpty())ed.putString("path.type","initial");
                ed.apply();
                toast("Date MAC enregistrée");
                pathTracker();
            });
            if(!iso.isEmpty()){
                link("Effacer la date enregistrée",()->{
                    hideKeyboard();
                    results.edit().remove("path.date").apply();
                    toast("Date effacée");
                    pathTracker();
                });
            }
            text("Équivalence PSC : le certificat SST vaut Premiers Secours Citoyen (PSC) par équivalence, y compris après expiration de la validité SST (INRS V9 §4.1.7).",14);
            text("Suivi local dans l’application (sans notification système), sauvegardé par Backup Pro.",13);
        }
        void startPlsQuiz(){
            scene=-1;plsScene=-1;
            deck.clear();
            for(int i=SstTraining.PLS_FIRST_CASE;i<SstTraining.PLS_FIRST_CASE+SstTraining.PLS_QUESTION_COUNT;i++)deck.add(i);
            java.util.Collections.shuffle(deck);
            position=score=0;
            question();
        }
        void startVisualQuiz(){
            scene=-1;plsScene=-1;
            deck.clear();
            for(int i=SstQuestionImage.VISUAL_FIRST_INDEX;i<SstQuestionImage.VISUAL_FIRST_INDEX+SstQuestionImage.VISUAL_COUNT;i++)deck.add(i);
            position=score=0;
            question();
        }
        void questionIllustration(int id,SstTraining.Question q){
            SstQuestionImage img=SstQuestionImage.forQuestion(id,q);
            if(img==null)return;
            try(InputStream in=getAssets().open(img.asset)){
                Bitmap picture=BitmapFactory.decodeStream(in);
                if(picture!=null){
                    ImageView preview=new ImageView(NativeCalepinActivity.this);
                    preview.setAdjustViewBounds(true);
                    preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    preview.setMaxHeight(dp(190));
                    preview.setImageBitmap(picture);
                    preview.setContentDescription(img.caption);
                    Runnable enlarge=()->showIllustration(picture,img.caption,"SST · Question "+(position+1));
                    preview.setOnClickListener(view->enlarge.run());
                    content.addView(preview,new LinearLayout.LayoutParams(-1,-2));
                    text(img.caption,13);
                    link("Agrandir l’image",enlarge);
                }
            }catch(IOException e){Log.w("CalepinNative","Image QCM SST "+id,e);}
        }
        void start(boolean errorsOnly){start(errorsOnly,SstTraining.QUESTIONS.length);}
        void start(boolean errorsOnly,int limit){
            scene=-1;plsScene=-1;
            deck.clear();
            for(int i=0;i<SstTraining.QUESTIONS.length;i++)
                if(!errorsOnly||results.getBoolean("error."+i,false))deck.add(i);
            java.util.Collections.shuffle(deck);
            if(deck.size()>limit)deck.subList(limit,deck.size()).clear();
            position=score=0;
            question();
        }
        void question(){
            if(position==deck.size()){
                String grade=score+" / "+deck.size();
                results.edit().putString("last",grade).apply();
                page("Bilan SST","Sommaire",this::home);
                if(scene>=0){
                    results.edit().putBoolean("done."+scene,true).apply();
                    text(SstTraining.SCENES[scene],18);
                    link("Autre intervention",this::scenarios);
                }
                if(plsScene>=0){
                    results.edit().putBoolean("pls.done."+plsScene,true).apply();
                    text(SstTraining.PLS_SCENES[plsScene],18);
                    link("Autre situation PLS",this::plsHub);
                }
                text("Score · "+grade,22);
                text("Note indicative · "+Math.round(20f*score/deck.size())+" / 20",18);
                if(score<deck.size())link("Revoir mes erreurs",()->start(true));
                link("Nouvelle série complète",()->start(false));
                return;
            }
            int id=deck.get(position);
            SstTraining.Question q=SstTraining.QUESTIONS[id];
            page("SST · "+(position+1)+" / "+deck.size(),"Sommaire",this::home);
            if(scene>=0)text(SstTraining.SCENES[scene]+" · Accès confirmé",16);
            if(plsScene>=0)text(SstTraining.PLS_SCENES[plsScene]+" · Procédure INRS",16);
            text("Bonnes réponses · "+score,15);
            questionIllustration(id,q);
            text(q.prompt,19);
            List<String> choices=new ArrayList<>(java.util.Arrays.asList(q.answers));
            java.util.Collections.shuffle(choices);
            for(String answer:choices)link(answer,()->{
                boolean ok=answer.equals(q.correct);
                if(ok)score++;
                results.edit().putBoolean("error."+id,!ok).apply();
                feedback(q,answer);
            });
        }
        void feedback(SstTraining.Question q,String answer){
            page("Correction SST","Sommaire",this::home);
            text(q.prompt,17);
            text(answer.equals(q.correct)?"Bonne réponse":"À revoir",21);
            if(!answer.equals(q.correct))text("Votre choix · "+answer,15);
            text(q.correct,18);
            text(q.reason,16);
            link(position+1==deck.size()?"Voir le bilan":"Question suivante",()->{position++;question();});
            link("Consulter la fiche",()->lesson(q.lesson,()->feedback(q,answer)));
        }
    }

    private final class ApsUi extends TrainingDialog {
        final android.content.SharedPreferences prefs=getSharedPreferences("formation-aps",MODE_PRIVATE);
        Bitmap picture(ApsTraining.Lesson l,int scale){
            BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=scale;
            try(InputStream in=getAssets().open(l.asset())){return BitmapFactory.decodeStream(in,null,options);}
            catch(IOException e){Log.w("CalepinNative","Illustration APS "+l.id,e);return null;}
        }
        void photo(ApsTraining.Lesson l,boolean explain){
            Bitmap image=picture(l,1);
            if(image==null)return;
            ImageView preview=new ImageView(NativeCalepinActivity.this);
            preview.setAdjustViewBounds(true);preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            preview.setMaxHeight(dp(explain?242:170));preview.setImageBitmap(image);
            preview.setContentDescription("Agrandir la scène · "+l.title);
            preview.setOnClickListener(v->showIllustration(image,l.caption,l.title));
            content.addView(preview,new LinearLayout.LayoutParams(-1,-2));
            TextView caption=label(explain?l.caption+"  ·  Illustration IA, toucher pour agrandir":"Illustration IA · Toucher pour agrandir",13);
            caption.setTextColor(muted);content.addView(caption);
        }
        void path(String title,String body){
            LinearLayout card=professionalPanel();professionalHeading(card,title);card.addView(label(body,16));content.addView(card);
        }
        void progress(int count,int max){
            ProgressBar bar=new ProgressBar(NativeCalepinActivity.this,null,android.R.attr.progressBarStyleHorizontal);
            bar.setMax(max);bar.setProgress(count);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
            content.addView(bar,new LinearLayout.LayoutParams(-1,dp(10)));
        }
        boolean advanced;
        String slot(ApsTraining.Mode mode){return "session."+mode.name();}
        void save(android.content.SharedPreferences.Editor edit,ApsTraining.Session session){
            if(session.mode==null)return;
            String key=slot(session.mode);
            if(session.answered==session.items.size())edit.remove(key);
            else edit.putString(key,session.snapshot());
        }
        Button modeButton(ApsTraining.Mode mode){
            ApsTraining.Session saved=mode.restore(prefs.getString(slot(mode),null));
            String title=saved==null?mode.label:"Reprendre · "+mode.label+"\n"+saved.answered+" / "+saved.items.size();
            return button(title,()->{
                if(!roundAvailable())return;
                ApsTraining.Session next=saved;
                if(next==null){
                    next=new ApsTraining.Session(mode.draw(),mode);
                    android.content.SharedPreferences.Editor edit=prefs.edit();
                    save(edit,next);edit.apply();
                }
                question(next,this::home);
            });
        }
        void restart(){
            page("Recommencer","Retour APS",this::home);
            text("Choisis la série à effacer. Les cours révisés, les erreurs à revoir et le dernier bilan sont conservés.",16);
            for(ApsTraining.Mode mode:ApsTraining.Mode.values()){
                if(!prefs.contains(slot(mode)))continue;
                link(mode.label,()->new android.app.AlertDialog.Builder(NativeCalepinActivity.this)
                    .setTitle(mode.label).setMessage("Effacer cette série en cours ?")
                    .setNegativeButton("Annuler",null)
                    .setPositiveButton("Effacer",(d,i)->{prefs.edit().remove(slot(mode)).apply();home();}).show());
            }
        }
        void home(){
            page("Formation sûreté","Fermer APS",dialog::dismiss);
            List<ApsTraining.Item> errors=new ArrayList<>();
            for(boolean practical:new boolean[]{true,false})
                for(ApsTraining.Item item:ApsTraining.series(null,practical))
                    if(prefs.getBoolean("miss."+item.key,false))errors.add(item);
            int read=0;
            for(ApsTraining.Lesson l:ApsTraining.LESSONS)if(prefs.getBoolean("read."+l.id,false))read++;
            professionalHeading(content,"AGENT DE PRÉVENTION ET DE SÉCURITÉ");
            text("24 cours illustrés · 24 cas pratiques · 72 QCM",16);
            text("Entraînement hors ligne en France · Non certifiant",13);
            progress(read,ApsTraining.LESSONS.length);
            text(read+" / 24 cours révisés  ·  "+errors.size()+" erreur(s) à revoir",15);
            if(prefs.contains("last"))text("Dernier bilan · "+prefs.getString("last",""),14);
            LinearLayout modes=horizontal();
            equal(modes,modeButton(ApsTraining.Mode.CASES));
            equal(modes,modeButton(ApsTraining.Mode.QUIZ));
            content.addView(modes);
            content.addView(modeButton(ApsTraining.Mode.EXPRESS));
            if(!errors.isEmpty())link("Reprendre mes erreurs · "+errors.size(),()->start(errors,this::home));
            content.addView(workshopButton(Workshops.Mode.APS));
            professionalHeading(content,advanced?"Situations professionnelles":"Fondamentaux");
            LinearLayout groups=horizontal();
            Button first=button("Cours 01 à 12",()->{advanced=false;home();});
            Button second=button("Cours 13 à 24",()->{advanced=true;home();});
            first.setEnabled(advanced);second.setEnabled(!advanced);
            equal(groups,first);equal(groups,second);content.addView(groups);
            int n=advanced?12:0;
            while(n<(advanced?ApsTraining.LESSONS.length:12)){
                ApsTraining.Lesson l=ApsTraining.LESSONS[n];
                String state=prefs.getBoolean("read."+l.id,false)?"Révisé":"Cours";
                Button tile=button(number(++n)+" · "+l.title+"\n"+state+"   /   Cas + 3 questions",()->lesson(l,this::home,false));
                tile.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);tile.setTextSize(15);
                Bitmap image=picture(l,4);
                if(image!=null){
                    android.graphics.drawable.BitmapDrawable icon=new android.graphics.drawable.BitmapDrawable(getResources(),image);
                    icon.setBounds(0,0,dp(90),dp(60));tile.setCompoundDrawablesRelative(icon,null,null,null);tile.setCompoundDrawablePadding(dp(12));
                }
                content.addView(tile);
            }
            link(advanced?"Voir les fondamentaux":"Voir les situations professionnelles",()->{advanced=!advanced;home();});
            for(ApsTraining.Mode mode:ApsTraining.Mode.values())if(prefs.contains(slot(mode))){
                link("Effacer une série en cours",this::restart);break;
            }
            link("Aide-mémoire juridique",NativeCalepinActivity.this::legalGuide);
            text(ApsTraining.NOTICE+" Progression et erreurs incluses dans Backup Pro. Les liens externes nécessitent Internet.",13);
        }
        void lesson(ApsTraining.Lesson l,Runnable previous,boolean review){
            page("Cours APS",review?"Retour au bilan":"Retour APS",previous);
            professionalHeading(content,l.title);
            photo(l,true);
            if(!review){
                LinearLayout buttons=horizontal();
                equal(buttons,button("Cas pratique",()->start(ApsTraining.series(l,true),()->lesson(l,this::home,false))));
                equal(buttons,button("QCM · 3 questions",()->start(ApsTraining.series(l,false),()->lesson(l,this::home,false))));
                content.addView(buttons);
            }
            text(l.course,17);path("En situation",l.example);path("À retenir",l.memo);
            CheckBox read=new CheckBox(NativeCalepinActivity.this);
            read.setText("Cours révisé");read.setTextColor(fg);read.setChecked(prefs.getBoolean("read."+l.id,false));
            read.setOnCheckedChangeListener((b,value)->prefs.edit().putBoolean("read."+l.id,value).apply());
            content.addView(read);
            link("Ajouter ce cours à mes notes",()->{
                if(!roundAvailable())return;
                JSONObject n=blank();put(n,"title","APS · "+l.title);put(n,"category","Formation");
                put(n,"tags","sûreté APS");put(n,"content",l.asText());dialog.dismiss();showEditor(n);
            });
            professionalHeading(content,"Références · Internet");
            for(ApsTraining.Source source:l.sources)link(source.label,()->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(source.url)));}
                catch(Exception ex){toast("Navigateur indisponible");}
            });
            text(ApsTraining.NOTICE,13);
        }
        void start(List<ApsTraining.Item> items,Runnable previous){
            if(!roundAvailable()||items.isEmpty())return;
            question(new ApsTraining.Session(items),previous);
        }
        void question(ApsTraining.Session session,Runnable previous){
            int index=session.answered,total=session.items.size();
            ApsTraining.Item item=session.items.get(index);
            ApsTraining.Question q=item.question;
            page(item.practical?"Cas pratique APS":"QCM sûreté","Quitter la série",previous);
            progress(index,total);
            text("Question "+(index+1)+" / "+total+"   ·   Score "+session.score()+" / "+index,15);
            if(session.mode!=null)text("Reprise automatique à la prochaine question sans réponse",13);
            if(item.practical)photo(item.lesson,false);
            professionalHeading(content,q.prompt);
            for(String choice:q.choices())link(choice,()->{
                if(!session.submit(item,choice))return;
                boolean correct=q.correct.equals(choice);
                android.content.SharedPreferences.Editor change=prefs.edit();
                if(correct)change.remove("miss."+item.key);else change.putBoolean("miss."+item.key,true);
                if(session.answered==total)change.putString("last",grade(session));
                save(change,session);change.apply();
                page("Correction APS","Quitter la série",previous);
                progress(session.answered,total);
                professionalHeading(content,correct?"Bonne réponse":"Réponse à revoir");
                text(q.prompt,16);
                if(!correct)text("Ton choix · "+choice,15);
                path("Réponse attendue",q.correct);
                text(q.why,16);
                text("Score "+session.score()+" / "+session.answered,15);
                link(session.answered==total?"Voir le bilan":"Question suivante",()->{
                    if(session.answered==total)summary(session,previous);else question(session,previous);
                });
            });
        }
        String grade(ApsTraining.Session session){
            return session.score()+" / "+session.answered+"   ·   "+String.format(Locale.FRANCE,"%.1f / 20",session.grade());
        }
        void summary(ApsTraining.Session session,Runnable previous){
            page("Bilan APS","Retour APS",this::home);
            text(grade(session),23);
            progress(session.score(),session.answered);
            if(session.errors.isEmpty()){
                text("Toutes les réponses de cette série sont correctes.",16);
            }else{
                link("Reprendre les erreurs",()->start(session.errors,previous));
                professionalHeading(content,"Cours à revoir");
                Set<String> seen=new HashSet<>();
                for(ApsTraining.Item item:session.errors)if(seen.add(item.lesson.id))
                    link(item.lesson.title,()->lesson(item.lesson,()->summary(session,previous),true));
            }
            link("Retour au parcours",previous);
        }
    }

    private android.content.SharedPreferences legalBookmarks(){
        return getSharedPreferences("legal-favorites",MODE_PRIVATE);
    }
    private void legalGuide(){
        hideKeyboard();
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=collectivePage(), header=horizontal();
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView name=label("Aide-mémoire juridique",18);name.setTextColor(accent);
        header.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(button("Fermer les fiches",d::dismiss),new LinearLayout.LayoutParams(0,-2,.8f));
        layout.addView(header);
        EditText search=field("Rechercher un article","",false);
        search.setHint("Article ou mots-clés");
        search.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(160)});
        layout.addView(search);
        LinearLayout options=horizontal();
        Spinner theme=spinner(LegalGuide.THEMES,0,"Thème juridique");
        options.addView(theme,new LinearLayout.LayoutParams(0,-2,1));
        CheckBox fav=new CheckBox(this),models=new CheckBox(this);
        fav.setText("Favoris");models.setText("Modèles");
        for(CheckBox box:new CheckBox[]{fav,models}){
            box.setTextColor(fg);box.setMinHeight(dp(48));options.addView(box,new LinearLayout.LayoutParams(-2,-2));
        }
        layout.addView(options);
        TextView count=label("",14);layout.addView(count);
        ScrollView sc=new ScrollView(this);layout.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout entries=vertical();sc.addView(entries);
        Runnable reset=()->{theme.setSelection(0);fav.setChecked(false);models.setChecked(false);search.setText("");};
        Runnable[] refresh=new Runnable[1];
        refresh[0]=()->{
            String query=search.getText().toString().trim();
            java.util.Set<String> stars=legalBookmarks().getAll().keySet();
            int group=theme.getSelectedItemPosition();
            java.util.List<LegalGuide.Card> list=LegalGuide.search(query,group,stars,fav.isChecked(),models.isChecked());
            entries.removeAllViews();
            count.setText(list.size()+(list.size()==1?" fiche sur ":" fiches sur ")+LegalGuide.CARDS.length+" · hors connexion");
            if(query.isEmpty() && group<=0 && !fav.isChecked() && !models.isChecked()){
                professionalHeading(entries,"Accès rapide");
                LinearLayout shortcuts=horizontal();
                equal(shortcuts,button("Alcoolémie",()->search.setText("alcoolémie")));
                equal(shortcuts,button("Carte pro",()->search.setText("CNAPS")));
                equal(shortcuts,button("Secours",()->search.setText("223-6")));
                entries.addView(shortcuts);
                entries.addView(label("8 modèles de courrier à copier · France",14));
            }else entries.addView(button("Effacer les filtres",reset));
            if(list.isEmpty())entries.addView(label(fav.isChecked() && stars.isEmpty()?
                "Cochez « Favori juridique » dans une fiche pour la retrouver ici.":
                "Aucune fiche trouvée. Essayez un mot comme salaire ou un article comme CPP 73.",16));
            for(LegalGuide.Card card:list){
                entries.addView(button(card.title,()->{
                    ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);
                    legalSheet(card,()->{if(fav.isChecked())refresh[0].run();});
                }));
            }
            entries.addView(label(LegalGuide.NOTICE,13));
            sc.scrollTo(0,0);
        };
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int c,int f){}
            public void onTextChanged(CharSequence s,int a,int b,int c){refresh[0].run();}
            public void afterTextChanged(Editable e){}
        });
        selection(theme,refresh[0]);fav.setOnCheckedChangeListener((v,on)->refresh[0].run());
        models.setOnCheckedChangeListener((v,on)->refresh[0].run());
        refresh[0].run();finishCollectiveDialog(d,layout);
    }
    private void legalCopy(String title,String text){
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText(title,text));toast("Texte copié");}
    }
    private void legalSheet(LegalGuide.Card card,Runnable changed){
        android.app.Dialog d=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=collectivePage(),header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);
        equal(header,button("Retour aux fiches",d::dismiss));
        CheckBox star=new CheckBox(this);star.setText("Favori juridique");star.setTextColor(fg);
        star.setChecked(legalBookmarks().getBoolean(card.key,false));
        star.setOnCheckedChangeListener((v,on)->{
            android.content.SharedPreferences.Editor edit=legalBookmarks().edit();
            if(on)edit.putBoolean(card.key,true);else edit.remove(card.key);
            edit.apply();changed.run();
        });
        equal(header,star);layout.addView(header);
        ScrollView sc=new ScrollView(this);layout.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content=vertical();sc.addView(content);
        TextView title=label(card.title,21);title.setTextColor(accent);content.addView(title);
        LinearLayout example=professionalPanel();professionalHeading(example,"Cas pratique · "+card.topic);
        example.addView(label(card.example,16));content.addView(example);
        for(String[] section:card.sections){
            professionalHeading(content,section[0]);
            TextView text=label(section[1],16);text.setTextIsSelectable(true);text.setLineSpacing(dp(3),1);content.addView(text);
        }
        if(!card.model.isEmpty()){
            LinearLayout box=professionalPanel();professionalHeading(box,"Modèle à adapter");
            box.addView(label("Remplacez les passages entre crochets après la copie. Aucun envoi automatique.",14));
            TextView model=label(card.model,16);model.setTextIsSelectable(true);box.addView(model);
            box.addView(button("Copier le modèle",()->legalCopy(card.title,card.model)));
            content.addView(box);
        }
        content.addView(button("Copier la fiche",()->legalCopy(card.title,card.asText())));
        professionalHeading(content,"Sources officielles");
        content.addView(label(LegalGuide.NOTICE,13));
        int index=0;
        for(String url:card.urls){
            String source=url.contains("legifrance.")?"Légifrance":url.contains("cnil.")?"CNIL":
                url.contains("cnaps.")?"CNAPS":url.contains("eur-lex.")?"EUR-Lex":"Service Public";
            content.addView(button((++index)+" · "+source,()->collectiveSource(url)));
            TextView link=label(url,13);link.setTextIsSelectable(true);content.addView(link);
        }
        finishCollectiveDialog(d,layout);
    }
    private void showLocked(){
        shell();body.addView(label("Carnet verrouillé",26));
        body.addView(label("Utilisez l’authentification sécurisée de votre téléphone.",15));
        body.addView(button("Déverrouiller le carnet",this::requestUnlock));
        body.addView(button("Quitter",this::finish));
    }
    private android.app.KeyguardManager keyguard(){return (android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE);}
    private void requestUnlock(){
        if(!locked||authPending)return;
        android.app.KeyguardManager km=keyguard();
        if(km==null||!km.isDeviceSecure()){toast("Configurez le verrouillage sécurisé du téléphone dans Android.");return;}
        authPending=true;
        if(android.os.Build.VERSION.SDK_INT>=30){
            try{
                android.hardware.biometrics.BiometricPrompt prompt=new android.hardware.biometrics.BiometricPrompt.Builder(this)
                    .setTitle("Déverrouiller le carnet").setSubtitle("Authentification Android")
                    .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG|android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL).build();
                prompt.authenticate(new android.os.CancellationSignal(),getMainExecutor(),new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback(){
                    @Override public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult r){authPending=false;if(!isFinishing()&&!isDestroyed())initializeNotebook();}
                    @Override public void onAuthenticationError(int code,CharSequence error){authPending=false;toast("Authentification interrompue");}
                });return;
            }catch(Exception e){authPending=false;}
        }
        try{Intent i=km.createConfirmDeviceCredentialIntent("Déverrouiller le carnet","Confirmez votre code ou schéma Android");if(i==null)throw new IllegalStateException();authPending=true;startActivityForResult(i,AUTH);}
        catch(Exception e){authPending=false;toast("Authentification Android indisponible");}
    }
    private boolean privacyEnabled(){return getPreferences(0).getBoolean("privacyScreen",false);}
    private void applyPrivacy(){
        if(privacyEnabled())getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        if(android.os.Build.VERSION.SDK_INT>=33)setRecentsScreenshotEnabled(!privacyEnabled());
    }
    private int lockDelay(){int value=getPreferences(0).getInt("idleMinutes",0);return value==1||value==5||value==15?value:0;}
    private void scheduleIdle(){handler.removeCallbacks(idleCheck);if(!locked&&getPreferences(0).getBoolean("appLock",false)&&lockDelay()>0)handler.postDelayed(idleCheck,1000);}
    @Override public void onUserInteraction(){super.onUserInteraction();lastInteraction=android.os.SystemClock.elapsedRealtime();if(!autoLockRequested)scheduleIdle();}
    private void checkIdle(){
        if(locked||isFinishing()||isDestroyed()||!getPreferences(0).getBoolean("appLock",false)||lockDelay()==0)return;
        long now=android.os.SystemClock.elapsedRealtime();
        if(autoLockRequested||now-lastInteraction>=lockDelay()*60000L){
            // Do not discard a recording, unsaved media, external picker, modal dialog or backup.
            if(hasWindowFocus()&&!securityBusy&&!aiBusy&&!ocrBusy&&!transcriptionBusy&&recorder==null&&pendingClip==null&&cameraFile==null&&pickerNoteId==null){
                if(!editing||!dirty||saveCurrent(false)){
                    autoLockRequested=false;securityEvent("Verrouillage automatique");recreate();return;
                }
            }
        }
        handler.postDelayed(idleCheck,1000);
    }
    private void securityEvent(String action){
        android.content.SharedPreferences pref=getPreferences(0);
        try{
            JSONArray old=new JSONArray(pref.getString("securityLog","[]"));JSONArray log=new JSONArray();
            JSONObject event=new JSONObject();put(event,"at",System.currentTimeMillis());put(event,"action",action);log.put(event);
            for(int i=0;i<old.length()&&log.length()<50;i++){JSONObject item=old.optJSONObject(i);if(item!=null)log.put(item);}
            pref.edit().putString("securityLog",log.toString()).apply();
        }catch(Exception ignored){}
    }
    private void securityLog(){
        StringBuilder text=new StringBuilder("Historique local indicatif · 50 opérations maximum, modifiable via les données de l’appareil.\n\n");
        try{JSONArray a=new JSONArray(getPreferences(0).getString("securityLog","[]"));for(int i=0;i<a.length();i++){JSONObject n=a.optJSONObject(i);if(n!=null)text.append(date(n.optLong("at"))).append(" · ").append(n.optString("action")).append("\n");}if(a.length()==0)text.append("Aucune opération enregistrée.");}catch(Exception e){text.append("Historique indisponible.");}
        new AlertDialog.Builder(this).setTitle("Journal de sécurité").setMessage(text.toString()).setNegativeButton("Fermer",null).setNeutralButton("Effacer le journal",(x,y)->new AlertDialog.Builder(this).setTitle("Effacer l’historique local ?").setNegativeButton("Annuler",null).setPositiveButton("Effacer",(a,b)->getPreferences(0).edit().remove("securityLog").apply()).show()).show();
    }
    private void securitySettings(){
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(8));
        form.addView(label("Verrouillage automatique après inactivité (authentification au démarrage requise). Différé pendant une boîte de dialogue, une opération active ou une sauvegarde non terminée.",14));
        int[] delays={0,1,5,15};int selected=0;for(int i=0;i<delays.length;i++)if(delays[i]==lockDelay())selected=i;
        Spinner delay=spinner(new String[]{"Désactivé","1 minute","5 minutes","15 minutes"},selected,"Délai de verrouillage");form.addView(delay);
        CheckBox privacy=new CheckBox(this);privacy.setText("Masquer le carnet dans les applications récentes");privacy.setChecked(privacyEnabled());form.addView(privacy);
        CheckBox reminder=new CheckBox(this);reminder.setText("Rappel de sauvegarde après 7 jours (dans l’accueil)");reminder.setChecked(getPreferences(0).getBoolean("backupReminder",false));form.addView(reminder);
        new AlertDialog.Builder(this).setTitle("Paramètres Security Pro").setView(form).setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",(x,y)->{
            int minutes=delays[delay.getSelectedItemPosition()];
            if(minutes>0&&!getPreferences(0).getBoolean("appLock",false)){toast("Activez d’abord le verrouillage au démarrage");return;}
            if(getPreferences(0).edit().putInt("idleMinutes",minutes).putBoolean("privacyScreen",privacy.isChecked()).putBoolean("backupReminder",reminder.isChecked()).commit()){
                applyPrivacy();lastInteraction=android.os.SystemClock.elapsedRealtime();autoLockRequested=false;scheduleIdle();securityEvent("Réglages de sécurité modifiés");showHome();
            }else toast("Paramètres non enregistrés");
        }).show();
    }
    private JSONObject readPortableState(JSONObject root,int version)throws Exception{
        int schema=BackupPolicy.portableSchema(version);
        if(schema==0)return null;
        JSONObject state=root.getJSONObject("portable");
        if(state.optInt("schema")!=schema)throw new IOException("Version de sauvegarde incohérente");
        PortableBackup.validate(state);
        return state;
    }
    private void securityMenu(){
        if(locked)return;
        boolean lock=getPreferences(0).getBoolean("appLock",false);
        String[] choices={encrypted?"Stockage chiffré : actif":"Activer le chiffrement local",lock?"Désactiver le verrouillage":"Activer le verrouillage au démarrage","Verrouiller maintenant","Backup Pro","Paramètres Security Pro","Journal de sécurité","Corbeille"};
        new AlertDialog.Builder(this).setTitle("Sécurité du carnet").setItems(choices,(dialog,i)->{
            if(i==0){if(encrypted)toast("AES-GCM · Android Keystore");else enableEncryption();}
            else if(i==1){
                if(lock){new AlertDialog.Builder(this).setTitle("Désactiver le verrouillage ?").setMessage("Le chiffrement local reste actif s’il a été activé.").setNegativeButton("Annuler",null).setPositiveButton("Désactiver",(x,y)->getPreferences(0).edit().putBoolean("appLock",false).putInt("idleMinutes",0).commit()).show();}
                else if(keyguard()==null||!keyguard().isDeviceSecure())toast("Configurez d’abord un code, schéma ou mot de passe Android.");
                else{if(getPreferences(0).edit().putBoolean("appLock",true).commit())recreate();else toast("Réglage non enregistré");}
            }
            else if(i==2){if(lock){securityEvent("Verrouillage manuel");recreate();}else toast("Activez d’abord le verrouillage");}
            else if(i==3)backupPro();else if(i==4)securitySettings();else if(i==5)securityLog();else if(i==6)openTrash();
        }).setNegativeButton("Fermer",null).show();
    }
    private void enableEncryption(){
        if(blocked||encrypted)return;
        new AlertDialog.Builder(this).setTitle("Chiffrer le carnet ?").setMessage("Créez d’abord une sauvegarde portable dans un dossier privé. La clé locale appartient à cette installation : une désinstallation ou une perte de clé peut rendre le carnet irrécupérable. La migration conserve les notes existantes. Il n’y a pas de retour au stockage non chiffré depuis cette version.").setNegativeButton("Annuler",null).setPositiveButton("Chiffrer",(dialog,i)->{
            encrypted=true;
            if(persist()){getPreferences(0).edit().putBoolean("encrypted",true).commit();securityEvent("Chiffrement local activé");toast("Carnet chiffré");showHome();}
            else{encrypted=false;toast("Migration non effectuée ; données conservées");}
        }).show();
    }
    private JSONObject backupObject(){
        JSONObject b=new JSONObject();put(b,"type","calepin_full_backup");put(b,"version",11);put(b,"data",array());put(b,"count",notes.size()+trash.size());return b;
    }
    private JSONObject portableObject()throws Exception{
        JSONObject b=backupObject();put(b,"version",BackupPolicy.CSP_VERSION);JSONObject state=PortableBackup.capture(this,getPreferences(0));put(state.getJSONObject("profile"),"themeMode",themeMode);put(state.getJSONObject("profile"),"profile",profile);PortableBackup.validate(state);put(b,"portable",state);put(b,"exportedAt",System.currentTimeMillis());return b;
    }
    private void backupPro(){
        if(blocked||locked){toast("Carnet indisponible");return;}
        long last=getPreferences(0).getLong("lastPlainBackup",0);
        LinearLayout actions=vertical();actions.setPadding(dp(20),dp(6),dp(20),dp(10));
        actions.addView(label("Backup Pro · JSON non chiffré\nNotes et pièces jointes, QCM, réglages des illustrations, mémos, APS, SST, Terrain Academy, ateliers et favoris.\nExclus de l’export • verrouillage, clés de l’appareil, journal de sécurité, modèle IA et cache.\n\nDernière écriture confirmée : "+(last>0?date(last):"Aucune"),14));
        ScrollView scroller=new ScrollView(this);scroller.addView(actions);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Backup Pro").setView(scroller).setNegativeButton("Fermer",null).create();
        actions.addView(button("Créer une sauvegarde",()->{dialog.dismiss();confirmPlainExport(false);}));
        actions.addView(button("Exporter vers Google Drive",()->{dialog.dismiss();confirmPlainExport(true);}));
        actions.addView(button("Restaurer une sauvegarde",()->{dialog.dismiss();pick(PICK_PLAIN_BACKUP,"*/*");}));
        dialog.show();
    }
    private void confirmPlainExport(boolean drive){
        if(blocked||locked)return;
        String destination=drive?"Choisissez Drive dans Fichiers s’il est proposé. Sinon, enregistrez dans Téléchargements puis importez le fichier depuis Drive.":"Choisissez un emplacement privé, sur le téléphone ou dans Drive.";
        new AlertDialog.Builder(this).setTitle("Sauvegarde sans code")
            .setMessage("Le fichier JSON n’est pas chiffré : toute personne qui y a accès peut lire vos notes, photos et données de révision. "+destination)
            .setPositiveButton("Exporter sans code",(d,i)->preparePlainBackup())
            .setNegativeButton("Annuler",null).show();
    }
    private void preparePlainBackup(){
        if(blocked||locked)return;
        try{
            byte[] bytes=portableObject().toString().getBytes(StandardCharsets.UTF_8);
            if(bytes.length>notebookQuota()+BackupPolicy.EXTRA_LIMIT+32000){Arrays.fill(bytes,(byte)0);throw new IOException("Taille");}
            if(pendingPlainBackup!=null)Arrays.fill(pendingPlainBackup,(byte)0);
            pendingPlainBackup=bytes;
            createFile(SAVE_PLAIN_BACKUP,"application/json","calepin-sans-code-"+new SimpleDateFormat("yyyy-MM-dd_HHmmss",Locale.ROOT).format(new Date())+".json");
        }catch(Exception|OutOfMemoryError e){toast("Export JSON impossible : données, mémoire ou taille.");}
    }
    private void openAcademy(){
        if(locked)return;
        hideKeyboard();
        if(academy!=null)academy.close();
        academy=new QcmAcademy(this,dark,()->pick(PICK_QCM,"*/*"));
        academy.open();
    }
    private void menu(){
        String[] choices={"Sauvegarder toutes les notes JSON","Importer une sauvegarde JSON","Modifier le nom","Thème clair / sombre / auto","Ancien écran WebView (récupération)","À propos · Philou Cyberpunk","Gestion du stockage","Backup Pro","Corbeille","Calendrier / Agenda"};
        new AlertDialog.Builder(this).setTitle("Calepin SSIAP").setItems(choices,(d,i)->{
            switch(i){case 0:backup();break;case 1:pick(PICK_JSON,"*/*");break;case 2:EditText e=field("Nom",profile,false);new AlertDialog.Builder(this).setTitle("Profil").setView(e).setPositiveButton("Valider",(x,y)->{profile=e.getText().toString().trim();if(profile.isEmpty())profile="Moi";getPreferences(0).edit().putString("profile",profile).apply();showHome();}).setNegativeButton("Annuler",null).show();break;
            case 3:themePicker();break;
            case 4:if(encrypted||getPreferences(0).getBoolean("appLock",false)){toast("Ancien carnet désactivé en mode sécurisé");break;}new AlertDialog.Builder(this).setTitle("Ancien carnet").setMessage("L’ancien écran peut encore présenter le défaut WebView. Ses données sont séparées. Exportez son JSON, puis importez-le ici.").setNegativeButton("Annuler",null).setPositiveButton("Ouvrir",(x,y)->startActivity(new Intent(this,MainActivity.class))).show();break;
            case 5:about();break;case 6:storageDashboard();break;case 7:backupPro();break;case 8:openTrash();break;case 9:openAgenda();break;}
        }).show();
    }
    private void pick(int request,String mime){try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime),request);}catch(Exception e){toast("Sélecteur indisponible");}}
    private void createFile(int request,String mime,String name){try{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime);i.putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(i,request);}catch(Exception e){toast("Export indisponible");}}
    private void backup(){if(blocked)return;new AlertDialog.Builder(this).setTitle("Export JSON non chiffré").setMessage("Ce fichier sera lisible sans mot de passe. Conservez le fichier dans un dossier privé.").setNegativeButton("Annuler",null).setPositiveButton("Exporter",(x,y)->{pendingExport=backupObject().toString();createFile(SAVE_JSON,"application/json","calepin-sauvegarde.json");}).show();}
    private void importJson(Uri uri)throws Exception{
        JSONObject root=new JSONObject(new String(read(getContentResolver().openInputStream(uri)),StandardCharsets.UTF_8));importObject(root);
    }
    private void importObject(JSONObject root)throws Exception{importObject(root,false);}
    private void importObject(JSONObject root,boolean includeModules)throws Exception{
        if(blocked||locked)throw new IOException("Carnet indisponible");
        boolean full="calepin_full_backup".equals(root.optString("type"));
        int version=root.optInt("version");
        if(includeModules&&(!full||(version!=11&&BackupPolicy.portableSchema(version)==0)))throw new IOException("Format de sauvegarde non pris en charge");
        JSONObject portable=includeModules?readPortableState(root,version):null;
        JSONArray a=full?root.getJSONArray("data"):new JSONArray().put(root);
        ArrayList<JSONObject> incoming=new ArrayList<>();Set<String> ids=new HashSet<>();for(JSONObject n:notes)ids.add(n.optString("id"));for(JSONObject n:trash)ids.add(n.optString("id"));
        for(int i=0;i<a.length();i++){
            JSONObject raw=a.getJSONObject(i);if(!(raw.opt("title") instanceof String)&&!(raw.opt("content") instanceof String))throw new JSONException("Note invalide");
            JSONObject n=blank();for(String k:new String[]{"title","content","site","tags","author","category","followup"})if(raw.opt(k) instanceof String)put(n,k,raw.optString(k));
            for(String k:new String[]{"createdAt","updatedAt"})if(raw.opt(k) instanceof Number)put(n,k,raw.optLong(k));
            put(n,"pinned",raw.optBoolean("pinned"));put(n,"archived",raw.optBoolean("archived"));if(raw.optLong("deletedAt",0)>0)put(n,"deletedAt",raw.optLong("deletedAt"));
            String id=raw.optString("id",n.optString("id"));if(id.isEmpty())id=n.optString("id");if(!ids.add(id))continue;put(n,"id",id);
            JSONArray imgs=new JSONArray(),meta=new JSONArray(),src=raw.optJSONArray("images");
            if(src!=null){JSONArray rawMeta=raw.optJSONArray("photoMeta");for(int j=0;j<src.length()&&imgs.length()<12;j++){String p=src.optString(j);if(p.matches("^data:image/(jpeg|png|webp|gif);base64,[A-Za-z0-9+/=]+$")){imgs.put(p);JSONObject temp=new JSONObject();JSONArray one=new JSONArray();one.put(rawMeta==null?JSONObject.NULL:rawMeta.opt(j));put(temp,"photoMeta",one);meta.put(PhotoTools.metadata(temp,1).optJSONObject(0));}}}
            put(n,"images",imgs);put(n,"photoMeta",meta);put(n,"ink",InkPage.clean(raw.optJSONArray("ink")));copyAgenda(raw,n);copyPlanning(raw,n);FolderTools.copy(raw,n);put(n,"audio",AudioTools.importClips(raw));put(n,"pdfAttachments",PdfAttachments.importClips(raw));if(journalType(raw)>=0){put(n,"journalType",raw.optString("journalType"));long when=raw.optLong("journalAt",n.optLong("createdAt"));put(n,"journalAt",when>0?when:n.optLong("createdAt"));put(n,"journalSignature",InkPage.clean(raw.optJSONArray("journalSignature")));}incoming.add(n);
        }
        boolean fresh=portable!=null&&notes.isEmpty()&&trash.isEmpty()&&PortableBackup.emptyDestination(this,getPreferences(0));
        AlertDialog.Builder confirm=new AlertDialog.Builder(this).setTitle("Importer "+incoming.size()+" note(s) ?");
        String details="Les notes existantes ne seront pas écrasées.";
        if(portable!=null){
            details+="\n\nSauvegarde Backup Pro · "+(portable.has("personalBank")?"banque QCM personnelle incluse":"banque intégrée")+"\nScores, favoris, progression et paramètres inclus.";
            if(version<16)details+="\nAncienne sauvegarde sans SST Academy.";
            if(version<15)details+="\nAncien export sans les nouveaux modules de la RC31.";
            if(version<14)details+="\nAncienne sauvegarde : le réglage des sons QCM n’est pas inclus.";
            details+=fresh?"\nChoisissez les modules à transférer. Le chiffrement local et le verrouillage de cet appareil restent inchangés.":"\nCe carnet contient déjà des données : seules les notes inédites et les modules vides peuvent être importés ; la personnalisation peut être remplacée avec votre accord.";
        }
        confirm.setMessage(details).setNegativeButton("Annuler",null).setPositiveButton(fresh?"Notes uniquement":"Importer",(d,w)->{addImported(incoming);if(persist()){showHome();toast("Import des notes terminé");}else removeImported(incoming);});
        if(portable!=null)confirm.setNeutralButton("Choisir les modules",(d,w)->selectPortable(incoming,portable));
        confirm.show();
    }
    private void addImported(ArrayList<JSONObject> incoming){for(JSONObject n:incoming){if(n.optLong("deletedAt",0)>0)trash.add(n);else notes.add(n);}}
    private void removeImported(ArrayList<JSONObject> incoming){notes.removeAll(incoming);trash.removeAll(incoming);}
    private void selectPortable(ArrayList<JSONObject> incoming,JSONObject state){
        if(blocked||locked)return;
        String[] groups=PortableBackup.groups(state);
        String[] names=new String[groups.length+1];boolean[] checked=new boolean[names.length];boolean[] enabled=new boolean[names.length];
        names[0]="Notes inédites ("+incoming.size()+")";enabled[0]=!incoming.isEmpty();checked[0]=enabled[0];
        String[] labels={"Personnalisation (remplace les réglages sélectionnés)","Planning","Favoris encyclopédie et programmes SSIAP 1/2","QCM et banque personnelle","Réglementation Expert","Oral Academy — cours","Oral Academy — QCM","Simulateur PC","SSI Pro QCM et ancien historique SSI","Anciennes données de ronde (compatibilité)","Examen Expert",
            "Mémos techniques · favoris et résultats","Formation APS · cours, séries et bilan","Terrain Academy · cas et séries",
            "Convention collective · favoris","Guide juridique · favoris","Atelier APS","Atelier PC","Atelier Terrain","SST Academy · lectures, interventions et résultats"};
        for(int i=0;i<groups.length;i++){
            String group=groups[i];JSONObject data=state.optJSONObject(group);
            boolean present=data!=null&&data.length()>0||group.equals("qcm")&&state.has("personalBank");
            enabled[i+1]=present&&PortableBackup.emptyGroup(this,getPreferences(0),group);
            checked[i+1]=enabled[i+1]&&!group.equals("profile");
            names[i+1]=labels[Arrays.asList(PortableBackup.GROUPS).indexOf(group)]+(present?(enabled[i+1]?"":" — protégé : données locales"):" — vide");
        }
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle("Restauration sélective").setMultiChoiceItems(names,checked,(d,i,on)->{
            if(!enabled[i]){checked[i]=false;((AlertDialog)d).getListView().setItemChecked(i,false);toast("Module vide dans la sauvegarde ou protégé");}else checked[i]=on;
        }).setNegativeButton("Annuler",null).setPositiveButton("Vérifier la sélection",(d,w)->{
            Set<String> selected=new LinkedHashSet<>();for(int i=0;i<groups.length;i++)if(checked[i+1]&&enabled[i+1])selected.add(groups[i]);
            boolean importNotes=checked[0]&&enabled[0];
            if(selected.isEmpty()&&!importNotes){toast("Aucun élément sélectionné");return;}
            new AlertDialog.Builder(this).setTitle("Confirmer la restauration ?").setMessage((importNotes?incoming.size()+" note(s) inédites":"Aucune note")+" · "+selected.size()+" module(s). Les modules non sélectionnés restent inchangés. Les réglages de sécurité de l’appareil ne sont pas importés.").setNegativeButton("Annuler",null).setPositiveButton("Restaurer",(x,y)->restoreSelected(incoming,state,selected,importNotes)).show();
        }).create();dlg.show();
    }
    private void restoreSelected(ArrayList<JSONObject> incoming,JSONObject state,Set<String> selected,boolean importNotes){
        if(blocked||locked)return;
        for(String group:selected)if(!PortableBackup.emptyGroup(this,getPreferences(0),group)){toast("Module désormais renseigné : restauration annulée");return;}
        JSONObject previous=null;boolean added=false;
        try{
            previous=PortableBackup.capture(this,getPreferences(0));
            PortableBackup.applySelected(this,getPreferences(0),state,selected);
            if(importNotes){addImported(incoming);added=true;if(!persist())throw new IOException("Carnet non enregistré");}
            securityEvent("Restauration sélective effectuée");toast("Restauration terminée");recreate();
        }catch(Exception|OutOfMemoryError e){
            if(added)removeImported(incoming);
            if(previous!=null)try{PortableBackup.rollbackSelected(this,getPreferences(0),previous,selected);toast("Restauration annulée ; données précédentes conservées");}catch(Exception rollback){toast("Restauration interrompue : données partielles possibles. Conservez votre sauvegarde.");}
            else toast("Restauration impossible");
        }
    }
    private void restorePortable(ArrayList<JSONObject> incoming,JSONObject state){
        if(blocked||locked||!notes.isEmpty()||!trash.isEmpty()||!PortableBackup.emptyDestination(this,getPreferences(0))){toast("Restauration complète réservée à un carnet vide");return;}
        JSONObject previous=null;
        try{
            previous=PortableBackup.capture(this,getPreferences(0));
            PortableBackup.apply(this,getPreferences(0),state);
            addImported(incoming);
            if(!persist())throw new IOException("Carnet non enregistré");
            securityEvent("Restauration complète effectuée");toast("Restauration complète terminée");recreate();
        }catch(Exception|OutOfMemoryError e){
            removeImported(incoming);
            if(previous!=null)try{PortableBackup.rollbackEmpty(this,getPreferences(0),previous);toast("Restauration annulée : aucun carnet importé");}catch(Exception rollback){toast("Restauration interrompue : paramètres partiels possibles. Ne supprimez pas la sauvegarde.");}
            else toast("Restauration impossible");
        }
    }
    private void updatePhotos(){
        int n=current.optJSONArray("images").length();
        photoCount.setText(n+" photo(s) jointe(s) · 12 maximum");
        photoCount.setOnClickListener(v->showPhotos());
        photoGallery.setText("Photos du cours · "+n);
    }
    private void addDocumentShortcuts(){
        LinearLayout shortcuts=horizontal();
        equal(shortcuts,button("Scanner document",()->documentSource(PHOTO_SCAN)));
        equal(shortcuts,button("Reconnaissance OCR",()->documentSource(PHOTO_OCR)));
        body.addView(shortcuts);
    }
    private void documentSource(int mode){
        if(blocked||locked||ocrBusy){toast("Stockage ou traitement indisponible");return;}
        hideKeyboard();
        final boolean inNote=editing;
        final String id=inNote?current.optString("id"):"";
        ArrayList<String> options=new ArrayList<>(Arrays.asList("Prendre une photo","Importer un document"));
        if(inNote&&current.optJSONArray("images").length()>0)options.add("Utiliser une photo de la note");
        new AlertDialog.Builder(this)
            .setTitle(mode==PHOTO_SCAN?"Scanner document":"Reconnaissance OCR")
            .setItems(options.toArray(new String[0]),(dialog,choice)->{
                if(blocked||locked||editing!=inNote||(inNote&&!id.equals(current.optString("id"))))return;
                if(choice==2){chooseDocumentPhoto(mode);return;}
                int need=mode==PHOTO_SCAN?2:1;
                if(inNote&&current.optJSONArray("images").length()+need>12){
                    toast(mode==PHOTO_SCAN?"Le scan nécessite deux places (original et copie).":"12 photos maximum");return;
                }
                if(!inNote){
                    JSONObject draft=blank();
                    put(draft,"category","Formation");
                    showEditor(draft);
                }
                if(choice==0)camera(mode);else pickPhoto(mode);
            }).setNegativeButton("Annuler",null).show();
    }
    private void chooseDocumentPhoto(int mode){
        if(!editing||blocked||locked)return;
        JSONArray photos=current.optJSONArray("images");
        if(photos==null||photos.length()==0){toast("Aucune photo disponible");return;}
        if(mode==PHOTO_SCAN&&photos.length()>=12){toast("Libérez une place pour le scan ; l’original est conservé");return;}
        JSONArray meta=PhotoTools.metadata(current,photos.length());
        String[] labels=new String[photos.length()];
        for(int i=0;i<labels.length;i++){
            String caption=meta.optJSONObject(i).optString("caption");
            labels[i]="Photo "+(i+1)+(caption.isEmpty()?"":" · "+caption);
        }
        final String id=current.optString("id");
        new AlertDialog.Builder(this).setTitle(mode==PHOTO_SCAN?"Choisir une photo à scanner":"Choisir une photo pour l’OCR")
            .setItems(labels,(d,i)->{
                if(!editing||!id.equals(current.optString("id")))return;
                openDocumentTool(mode,i);
            }).setNegativeButton("Annuler",null).show();
    }
    private void openDocumentTool(int mode,int index){
        if(!editing||blocked||locked||index<0||index>=current.optJSONArray("images").length())return;
        if(mode==PHOTO_SCAN){
            if(current.optJSONArray("images").length()>=12){toast("12 photos maximum");return;}
            scanDocument(index);
        }else if(mode==PHOTO_OCR)openOcr(index);
    }
    private boolean preparePhoto(){
        if(!editing||blocked||locked)return false;
        if(cameraFile!=null||pickerNoteId!=null){toast("Un ajout de photo est déjà en cours");return false;}
        if(current.optJSONArray("images").length()>=12){toast("12 photos maximum");return false;}
        if(!saveCurrent(false))return false;
        if(notes.stream().noneMatch(n->n.optString("id").equals(current.optString("id")))){
            // Android can recreate the editor while the camera or picker is open.
            // Keep an exact snapshot so only this untouched, otherwise unsaved draft can be removed.
            JSONObject draft=copy(current);
            if(!replaceNote(draft))return false;
            provisionalPhotoDraft=draft.toString();
        }
        hideKeyboard();return true;
    }
    private void finishPhotoDraft(boolean attached){
        String snapshot=provisionalPhotoDraft;
        provisionalPhotoDraft=null;
        if(attached||blocked||locked||snapshot==null)return;
        final String id;
        try{id=new JSONObject(snapshot).getString("id");}catch(JSONException e){return;}
        for(int i=0;i<notes.size();i++){
            JSONObject note=notes.get(i);
            if(!id.equals(note.optString("id")))continue;
            if(!snapshot.equals(note.toString()))return;
            notes.remove(i);
            if(!persist())notes.add(i,note);
            else if(!editing&&list!=null&&list.isAttachedToWindow())renderList();
            return;
        }
    }
    private void pickPhoto(){pickPhoto(PHOTO_NORMAL);}
    private void pickPhoto(int mode){
        if(!preparePhoto())return;
        pickerNoteId=current.optString("id");pickerMode=mode;
        try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PICK_PHOTO);}
        catch(Exception e){pickerNoteId=null;pickerMode=PHOTO_NORMAL;finishPhotoDraft(false);toast("Sélecteur indisponible");}
    }
    private void camera(){camera(PHOTO_NORMAL);}
    private void camera(int mode){
        if(!preparePhoto())return;
        File dir=new File(getCacheDir(),"camera");
        try{
            if(!dir.exists()&&!dir.mkdirs())throw new IOException("Cache");
            File f=File.createTempFile("calepin-",".jpg",dir);
            cameraFile=f.getName();cameraNoteId=current.optString("id");cameraMode=mode;
            Uri uri=androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".camera",f);
            Intent intent=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,uri);
            intent.setClipData(android.content.ClipData.newRawUri("Photo du cours",uri));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            startActivityForResult(intent,CAMERA);
        }catch(Exception e){clearCamera();finishPhotoDraft(false);toast("Appareil photo indisponible");}
    }
    private File pendingCameraFile(){
        if(cameraFile==null||!cameraFile.matches("calepin-[A-Za-z0-9_-]+\\.jpg"))return null;
        return new File(new File(getCacheDir(),"camera"),cameraFile);
    }
    private void clearCamera(){
        File f=pendingCameraFile();
        if(f!=null){try{revokeUriPermission(androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".camera",f),Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(Exception ignored){} f.delete();}
        cameraFile=null;cameraNoteId=null;cameraMode=PHOTO_NORMAL;
    }
    private int addPhoto(Uri uri,int mode)throws Exception{
        if(!editing||blocked||locked)return -1;
        JSONArray old=current.optJSONArray("images");if(old.length()>=12){toast("12 photos maximum");return -1;}
        int addedIndex=old.length();
        String image=PhotoTools.encode(this,uri,mode==PHOTO_NORMAL&&getPreferences(0).getBoolean("compactPhotos",false));
        JSONObject before=copy(current);
        JSONArray meta=PhotoTools.metadata(current,old.length());
        JSONObject info=new JSONObject();put(info,"caption","");put(info,"addedAt",System.currentTimeMillis());meta.put(info);
        old.put(image);put(current,"photoMeta",meta);
        dirty=true;if(saveCurrent(false)){updatePhotos();toast("Photo ajoutée");return addedIndex;}else{current=before;dirty=true;updatePhotos();toast("Photo non enregistrée : stockage plein ou indisponible");return -1;}
    }
    private void showPhotos(){
        if(!editing||locked)return;
        hideKeyboard();
        JSONArray a=current.optJSONArray("images");
        if(a.length()==0){new AlertDialog.Builder(this).setTitle("Photos du cours").setMessage("Aucune photo pour cette note. Utilisez Appareil photo ou Importer photo.").setPositiveButton("Fermer",null).show();return;}
        final String noteId=current.optString("id");
        JSONArray meta=PhotoTools.metadata(current,a.length());
        final ArrayList<String> sources=new ArrayList<>();
        final ArrayList<ImageView> thumbnails=new ArrayList<>();
        final java.util.concurrent.atomic.AtomicBoolean closed=new java.util.concurrent.atomic.AtomicBoolean();
        ScrollView scroll=new ScrollView(this);
        LinearLayout gallery=vertical();gallery.setPadding(dp(16),dp(6),dp(16),dp(8));scroll.addView(gallery);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Photos du cours").setView(scroll).setNegativeButton("Fermer",null).create();
        for(int i=0;i<a.length();i++){
            final int index=i;
            String image=a.optString(i),caption=meta.optJSONObject(i).optString("caption");
            sources.add(image);
            String name="Photo "+(i+1)+(caption.isEmpty()?"":" · "+caption);
            Runnable open=()->{
                if(!editing||locked||!noteId.equals(current.optString("id"))||!image.equals(current.optJSONArray("images").optString(index)))return;
                dialog.dismiss();viewPhoto(index);
            };
            LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(4),0,dp(4));
            ImageView thumb=new ImageView(this);thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);thumb.setBackground(panel(surface,outline,8));
            thumb.setContentDescription("Aperçu photo "+(i+1));thumb.setOnClickListener(v->open.run());
            row.addView(thumb,new LinearLayout.LayoutParams(dp(78),dp(58)));thumbnails.add(thumb);
            equal(row,button(name,open));gallery.addView(row);
        }
        dialog.setOnDismissListener(d->{closed.set(true);for(ImageView thumb:thumbnails)thumb.setImageDrawable(null);});
        dialog.show();
        new Thread(()->{
            for(int i=0;i<sources.size()&&!closed.get();i++){
                Bitmap decoded;
                try{decoded=PhotoTools.decode(sources.get(i),160);}catch(Exception|OutOfMemoryError e){decoded=null;}
                if(decoded==null)continue;
                final Bitmap bitmap=decoded;final ImageView thumb=thumbnails.get(i);
                handler.post(()->{
                    if(closed.get()||locked||isFinishing()||isDestroyed()){bitmap.recycle();return;}
                    thumb.setImageBitmap(bitmap);
                });
            }
        },"calepin-photo-previews").start();
    }
    private void scanDocument(int index){
        if(!editing||blocked)return;
        Bitmap source;
        try{source=PhotoTools.decode(current.optJSONArray("images").getString(index),3200);if(source==null)throw new IOException("Image");}
        catch(Exception e){toast("Document illisible");return;}
        final String noteId=current.optString("id");
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(10),dp(8),dp(10),dp(8));
        TextView heading=label("Scanner de documents",22);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(label("Placez les quatre coins sur les bords du document.",14));
        DocumentScanner.CropView crop=new DocumentScanner.CropView(this,source);
        layout.addView(crop,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout options=horizontal();
        equal(options,button("Réinitialiser les coins",crop::reset));
        equal(options,button("Rotation 90°",crop::rotate));
        layout.addView(options);
        layout.addView(label("Mode de lecture",14));
        Spinner modes=new Spinner(this);
        String[] names={"Couleur naturelle","Couleur contrastée","Niveaux de gris","Noir et blanc"};
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);modes.setAdapter(adapter);modes.setContentDescription("Filtre du document");layout.addView(modes);
        LinearLayout actions=horizontal();
        equal(actions,button("Aperçu du scan",()->{
            try{Bitmap result=crop.render(modes.getSelectedItemPosition());previewScan(result,noteId,index,dialog);}
            catch(IllegalArgumentException e){toast("Déplacez les coins : le quadrilatère doit être convexe et assez grand.");}
            catch(Exception e){toast("Le document ne peut pas être redressé");}
        }));
        equal(actions,button("Annuler le scan",dialog::dismiss));layout.addView(actions);
        Button directSave=button("Enregistrer le scan",()->{
            Bitmap result=null;
            try{
                result=crop.render(modes.getSelectedItemPosition());
                if(saveScan(result,noteId,index))dialog.dismiss();
            }catch(IllegalArgumentException e){toast("Déplacez les quatre coins pour obtenir un document valide.");}
            catch(Exception e){toast("Impossible de préparer le scan");}
            finally{if(result!=null&&!result.isRecycled())result.recycle();}
        });layout.addView(directSave);
        layout.addView(label("L’original reste intact. Le scan est ajouté comme nouvelle photo.",12));
        dialog.setContentView(layout);dialog.setOnDismissListener(d->crop.release());dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    private void previewScan(Bitmap result,String noteId,int index,android.app.Dialog editor){
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(10),dp(8),dp(10),dp(8));
        TextView heading=label("Aperçu du document",22);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(label(result.getWidth()+" × "+result.getHeight()+" px · original conservé",13));
        PhotoTools.ZoomView zoom=new PhotoTools.ZoomView(this,result);layout.addView(zoom,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout actions=horizontal();
        equal(actions,button("Reprendre le cadrage",dialog::dismiss));
        equal(actions,button("Enregistrer le scan",()->{
            if(saveScan(result,noteId,index)){dialog.dismiss();editor.dismiss();}
        }));layout.addView(actions);
        dialog.setContentView(layout);dialog.setOnDismissListener(d->{zoom.release();if(!result.isRecycled())result.recycle();});dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
    }
    private boolean saveScan(Bitmap result,String noteId,int index){
        if(!editing||blocked||locked||current==null||!noteId.equals(current.optString("id"))){toast("Note indisponible");return false;}
        JSONArray images=current.optJSONArray("images");
        if(images==null||index<0||index>=images.length()){toast("Photo originale indisponible");return false;}
        if(images.length()>=12){toast("12 photos maximum");return false;}
        JSONObject before=copy(current);
        try{
            String encoded=DocumentScanner.encode(result);
            JSONArray meta=PhotoTools.metadata(current,images.length());
            JSONObject info=new JSONObject();String caption=meta.optJSONObject(index).optString("caption");
            caption=caption.isEmpty()?"Document numérisé":"Scan · "+caption;
            put(info,"caption",caption.substring(0,Math.min(300,caption.length())));put(info,"addedAt",System.currentTimeMillis());
            images.put(encoded);meta.put(info);put(current,"photoMeta",meta);dirty=true;
            if(saveCurrent(false)){updatePhotos();toast("Scan enregistré avec la photo originale");return true;}
        }catch(Exception e){toast("Impossible d’enregistrer le scan");}
        current=before;dirty=true;updatePhotos();toast("Scan non enregistré : original conservé");return false;
    }
    private boolean sameOcrPhoto(String noteId,int index,String image){
        if(!editing||blocked||locked||current==null||!noteId.equals(current.optString("id")))return false;
        JSONArray images=current.optJSONArray("images");return images!=null&&index>=0&&index<images.length()&&image.equals(images.optString(index));
    }
    private void openOcr(int index){
        if(!editing||blocked||locked||ocrBusy)return;
        JSONArray images=current.optJSONArray("images");
        if(index<0||index>=images.length())return;
        String image=images.optString(index),id=current.optString("id");
        String saved=PhotoTools.metadata(current,images.length()).optJSONObject(index).optString("ocrText");
        if(!saved.isEmpty())reviewOcr(id,index,image,saved);else recognizeOcr(id,index,image);
    }
    private void recognizeOcr(String id,int index,String image){
        if(ocrBusy||!sameOcrPhoto(id,index,image))return;
        ocrBusy=true;
        android.app.ProgressDialog progress=new android.app.ProgressDialog(this);
        progress.setTitle("Reconnaissance OCR");progress.setMessage("Lecture du document sur le téléphone…");progress.setCancelable(false);progress.show();
        OcrEngine.read(image,(text,error)->{
            ocrBusy=false;
            if(isFinishing()||isDestroyed())return;
            progress.dismiss();
            if(!sameOcrPhoto(id,index,image))return;
            if(error!=null){toast("Reconnaissance impossible. Essayez une image plus nette ou recadrée.");return;}
            reviewOcr(id,index,image,text);
        });
    }
    private void reviewOcr(String id,int index,String image,String extracted){
        if(!sameOcrPhoto(id,index,image))return;
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(12),dp(8),dp(12),dp(8));
        TextView heading=label("Texte reconnu",23);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(label(extracted.trim().isEmpty()?"Aucun texte détecté. Recadrez la photo ou saisissez le texte manuellement.":"Vérifiez le texte avant de l’enregistrer. L’OCR peut se tromper, notamment sur les numéros, les accents et l’écriture manuscrite.",14));
        EditText result=field("Texte OCR",PhotoTools.cleanOcr(extracted),true);
        result.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(PhotoTools.OCR_LIMIT)});
        result.setGravity(android.view.Gravity.TOP|android.view.Gravity.START);
        layout.addView(result,new LinearLayout.LayoutParams(-1,0,1));
        layout.addView(label("16 000 caractères maximum par photo. Le texte enregistré devient recherchable.",12));
        LinearLayout buttons=horizontal();
        equal(buttons,button("Enregistrer le texte",()->{if(saveOcr(id,index,image,result.getText().toString(),false))dialog.dismiss();}));
        equal(buttons,button("Ajouter à la note",()->{if(saveOcr(id,index,image,result.getText().toString(),true))dialog.dismiss();}));layout.addView(buttons);
        LinearLayout more=horizontal();
        equal(more,button("Relire la photo",()->new AlertDialog.Builder(this).setTitle("Relancer l’OCR ?").setMessage("Les modifications non enregistrées dans cette fenêtre seront perdues.").setNegativeButton("Annuler",null).setPositiveButton("Relire",(d,w)->{dialog.dismiss();recognizeOcr(id,index,image);}).show()));
        equal(more,button("Fermer OCR",dialog::dismiss));layout.addView(more);
        layout.addView(button("Copier le texte",()->{
            android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Texte OCR",result.getText().toString()));toast("Texte copié");}
        }));
        layout.setFocusableInTouchMode(true);layout.requestFocus();dialog.setContentView(layout);dialog.show();
        if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);}
    }
    private boolean saveOcr(String id,int index,String image,String text,boolean append){
        if(!sameOcrPhoto(id,index,image)){toast("Photo ou note indisponible");return false;}
        text=PhotoTools.cleanOcr(text).trim();
        if(append&&text.isEmpty()){toast("Aucun texte à ajouter");return false;}
        JSONObject before=copy(current);String previous=content.getText().toString();
        JSONArray meta=PhotoTools.metadata(current,current.optJSONArray("images").length());
        put(meta.optJSONObject(index),"ocrText",text);put(current,"photoMeta",meta);
        if(append)content.append((previous.isEmpty()?"":"\n\n")+"[OCR photo "+(index+1)+" – à vérifier]\n"+text);
        dirty=true;
        if(saveCurrent(false)){updatePhotos();toast(append?"Texte ajouté à la note":"Texte OCR enregistré");return true;}
        current=before;if(append)content.setText(previous);dirty=true;updatePhotos();toast("Texte non enregistré : stockage indisponible ou plein");return false;
    }
    private void viewPhoto(int i){
        Bitmap bitmap=null;
        try{
            JSONArray a=current.optJSONArray("images");String image=a.getString(i);
            bitmap=PhotoTools.decode(image,3200);if(bitmap==null)throw new IOException("Image");
            JSONArray meta=PhotoTools.metadata(current,a.length());JSONObject info=meta.optJSONObject(i);
            final Bitmap b=bitmap;
            android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
            LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(10),dp(10),dp(10),dp(10));
            layout.addView(label("Photo "+(i+1),22));
            PhotoTools.ZoomView zoom=new PhotoTools.ZoomView(this,b);layout.addView(zoom,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout controls=horizontal();equal(controls,button("− Zoom",()->zoom.changeZoom(.7f)));equal(controls,button("Réinitialiser",zoom::reset));equal(controls,button("+ Zoom",()->zoom.changeZoom(1.4f)));layout.addView(controls);
            LinearLayout documentTools=horizontal();equal(documentTools,button("Scanner le document",()->{
                if(blocked||!editing){toast("Stockage indisponible");return;}
                if(current.optJSONArray("images").length()>=12){toast("12 photos maximum : libérez une place avant de scanner");return;}
                dialog.dismiss();scanDocument(i);
            }));
            equal(documentTools,button("Lire le texte OCR",()->{
                if(blocked||!editing||ocrBusy){toast("OCR indisponible");return;}
                dialog.dismiss();openOcr(i);
            }));layout.addView(documentTools);
            EditText caption=field("Légende de la photo",info.optString("caption"),false);
            caption.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(300)});layout.addView(caption);
            if(info.optLong("addedAt")>0)layout.addView(label("Ajoutée : "+date(info.optLong("addedAt")),12));
            LinearLayout actions=horizontal();
            equal(actions,button("Enregistrer légende",()->{
                JSONObject before=copy(current);put(info,"caption",caption.getText().toString().trim());put(current,"photoMeta",meta);dirty=true;
                if(saveCurrent(false)){updatePhotos();dialog.dismiss();}else{current=before;dirty=true;}
            }));
            equal(actions,button("Fermer",dialog::dismiss));layout.addView(actions);
            layout.addView(button("Supprimer la photo",()->new AlertDialog.Builder(this).setTitle("Supprimer cette photo ?").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{
                JSONObject before=copy(current);current.optJSONArray("images").remove(i);meta.remove(i);put(current,"photoMeta",meta);dirty=true;
                if(saveCurrent(false)){updatePhotos();dialog.dismiss();}else{current=before;dirty=true;}
            }).show()));
            layout.setFocusableInTouchMode(true);layout.requestFocus();
            dialog.setContentView(layout);dialog.setOnDismissListener(d->{zoom.release();b.recycle();});dialog.show();
            if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);}
        }catch(Exception e){if(bitmap!=null&&!bitmap.isRecycled())bitmap.recycle();toast("Photo illisible");}
    }
    private void dictate(){new AlertDialog.Builder(this).setMessage("Le service vocal Android peut utiliser Internet. Ne dictez pas de données confidentielles.").setNegativeButton("Annuler",null).setPositiveButton("Continuer",(d,w)->{try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fr-FR");i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);startActivityForResult(i,DICTATE);}catch(Exception e){toast("Dictée indisponible");}}).show();}
    private String audioLabel(JSONObject n){return "Audio · "+AudioTools.count(n);}
    private void refreshAudio(){if(editing&&audioButton!=null)audioButton.setText(audioLabel(current));}
    private long audioDuration(){return recordedMillis+(recorder!=null&&!recordingPaused?android.os.SystemClock.elapsedRealtime()-recordingStarted:0);}
    private void audioMenu(){
        if(!editing||blocked||locked)return;
        hideKeyboard();
        if(recorder!=null){toast("Utilisez la barre REC pour mettre en pause ou terminer.");return;}
        ArrayList<String> labels=new ArrayList<>();labels.add("+ Enregistrer un audio");
        if(pendingClip!=null)labels.add("Récupérer l’enregistrement non sauvegardé");
        JSONArray clips=current.optJSONArray("audio");
        if(clips!=null)for(int i=0;i<clips.length();i++){JSONObject clip=clips.optJSONObject(i);labels.add(clip.optString("name")+" · "+AudioTools.duration(clip.optLong("durationMs")));}
        new AlertDialog.Builder(this).setTitle("Enregistrements audio").setItems(labels.toArray(new String[0]),(d,i)->{
            if(i==0){confirmRecording();return;}
            if(pendingClip!=null&&i==1){recoverAudio();return;}
            playClip(i-(pendingClip!=null?2:1));
        }).setNegativeButton("Fermer",null).show();
    }
    private long storageUsed(){
        File base=store.getBaseFile();
        long size=Math.max(base.length(),new File(base.getPath()+".bak").length());
        return size;
    }
    private int audioBudget(){
        return StorageBudget.audioBytes(storageUsed(),getFilesDir().getUsableSpace(),Runtime.getRuntime().maxMemory());
    }
    private String mib(long value){return String.format(Locale.FRANCE,"%.1f Mio",Math.max(0,value)/1048576.0);}
    private void storageDashboard(){
        if(locked)return;
        long used=storageUsed(),free=getFilesDir().getUsableSpace();
        int clips=0,photos=0,pdfs=0;long audioBytes=0,photoBytes=0,pdfBytes=0;
        ArrayList<JSONObject> allNotes=new ArrayList<>(notes);allNotes.addAll(trash);
        for(JSONObject note:allNotes){
            JSONArray images=note.optJSONArray("images");if(images!=null){photos+=images.length();for(int j=0;j<images.length();j++){String image=images.optString(j);photoBytes+=StorageBudget.estimatedDecodedBytes(Math.max(0,image.length()-image.indexOf(',')-1));}}
            JSONArray documents=note.optJSONArray("pdfAttachments");if(documents!=null)for(int j=0;j<documents.length();j++){JSONObject doc=documents.optJSONObject(j);if(doc!=null){pdfs++;pdfBytes+=StorageBudget.estimatedDecodedBytes(doc.optString("data").length());}}
            JSONArray audio=note.optJSONArray("audio");
            if(audio!=null)for(int j=0;j<audio.length();j++){JSONObject clip=audio.optJSONObject(j);if(clip!=null){clips++;audioBytes+=StorageBudget.estimatedDecodedBytes(clip.optString("data","").length());}}
        }
        int quota=notebookQuota();
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(10));
        form.addView(label("Carnet : "+mib(used)+" / "+mib(quota),18));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);bar.setProgress((int)Math.min(100,used*100/quota));form.addView(bar);
        form.addView(label("Espace disponible dans le carnet : "+mib(quota-used),14));
        form.addView(label(notes.size()+" note(s) · "+photos+" photo(s) · "+clips+" audio(s)",14));
        form.addView(label("Corbeille : "+trash.size()+" note(s) incluse(s) dans le quota.",12));
        form.addView(label("Audio brut : environ "+mib(audioBytes)+" (hors encodage JSON).",14));
        form.addView(label("Photos : environ "+mib(photoBytes)+" · "+pdfs+" PDF : "+mib(pdfBytes),14));
        form.addView(label("Plafond adaptatif 32 / 48 / 64 Mio · mémoire maximale du processus : "+mib(heapLimit()),12));
        if(used>=quota*8L/10)form.addView(label("Attention : carnet proche de sa limite. Exportez une sauvegarde avant de libérer de l’espace.",14));
        if(free<used+32L*StorageBudget.MIB)form.addView(label("Attention : espace disque faible pour la réécriture atomique.",14));
        form.addView(label("Espace libre du téléphone : "+mib(free),14));
        form.addView(label("Prochain extrait estimé : "+AudioTools.duration(StorageBudget.durationMillis(audioBudget()))+" maximum, selon la place disponible.",14));
        form.addView(label(encrypted?"Chiffrement du carnet : actif":"Chiffrement du carnet : inactif",14));
        form.addView(label("Les sauvegardes externes et le cache ne sont pas compris dans la taille du carnet. Les fichiers audio exportés sont en clair.",12));
        if(blocked)form.addView(label("Stockage inaccessible : chiffres potentiellement incomplets.",13));
        CheckBox compact=new CheckBox(this);compact.setText("Photos compactes (nouvelles photos ordinaires)");compact.setChecked(getPreferences(0).getBoolean("compactPhotos",false));compact.setOnCheckedChangeListener((v,checked)->getPreferences(0).edit().putBoolean("compactPhotos",checked).apply());form.addView(compact);
        form.addView(button("Nettoyer les fichiers temporaires anciens",()->new AlertDialog.Builder(this).setTitle("Nettoyer le cache temporaire ?").setMessage("Supprime uniquement les fichiers temporaires Calepin de plus de 24 h, hors capture et enregistrement actifs. Les notes, pièces jointes, sauvegardes et modèle vocal ne sont pas supprimés. Ce n’est pas un effacement forensic garanti.").setNegativeButton("Annuler",null).setPositiveButton("Nettoyer",(x,y)->{if(recorder!=null||ocrBusy||cameraFile!=null){toast("Traitement actif : nettoyage reporté");return;}long freed=PdfAttachments.cleanTemp(getCacheDir(),System.currentTimeMillis());toast("Cache libéré : "+mib(freed));}).show()));
        ScrollView scroll=new ScrollView(this);scroll.addView(form);new AlertDialog.Builder(this).setTitle("Gestion du stockage").setView(scroll).setPositiveButton("Fermer",null).show();
    }
    private void pdfAttachments(){
        if(!editing||locked||blocked||!saveCurrent(false))return;
        JSONArray docs=current.optJSONArray("pdfAttachments");
        ArrayList<String> items=new ArrayList<>();items.add("Importer un PDF (8 Mio maximum)");
        if(docs!=null)for(int i=0;i<docs.length();i++){JSONObject doc=docs.optJSONObject(i);items.add(doc==null?"PDF invalide":doc.optString("name")+" · "+mib(PdfAttachments.size(doc)));}
        new AlertDialog.Builder(this).setTitle("Documents PDF").setItems(items.toArray(new String[0]),(d,i)->{
            if(i==0){if(PdfAttachments.count(current)>=PdfAttachments.MAX_COUNT){toast("3 PDF maximum par note");return;}attachmentNoteId=current.optString("id");pick(PICK_PDF_ATTACHMENT,"application/pdf");return;}
            JSONObject doc=docs.optJSONObject(i-1);if(doc==null)return;
            new AlertDialog.Builder(this).setTitle(doc.optString("name")).setItems(new String[]{"Exporter le PDF","Supprimer le PDF"},(x,j)->{
                if(j==0)new AlertDialog.Builder(this).setTitle("Exporter un PDF non chiffré ?").setMessage("Le document sera lisible sans mot de passe. Ouvrez-le ensuite dans votre lecteur PDF.").setNegativeButton("Annuler",null).setPositiveButton("Exporter",(a,b)->{
                    try{pendingPdfAttachment=PdfAttachments.bytes(doc);createFile(SAVE_PDF_ATTACHMENT,"application/pdf",PdfAttachments.name(doc.optString("name")));}catch(Exception e){toast("PDF invalide");}
                }).show();
                else new AlertDialog.Builder(this).setTitle("Supprimer ce PDF ?").setMessage("La suppression est définitive dans cette note.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(a,b)->{
                    JSONObject before=copy(current);JSONArray list=current.optJSONArray("pdfAttachments");
                    if(list!=null)for(int k=0;k<list.length();k++)if(doc.optString("id").equals(list.optJSONObject(k).optString("id"))){list.remove(k);break;}
                    dirty=true;if(saveCurrent(false))showEditor(copy(current));else{current=before;dirty=true;}
                }).show();
            }).setNegativeButton("Fermer",null).show();
        }).setNegativeButton("Fermer",null).show();
    }
    private void attachPdf(Uri uri)throws Exception{
        if(!editing||locked||blocked||PdfAttachments.count(current)>=PdfAttachments.MAX_COUNT)throw new IOException("Note indisponible");
        int budget=StorageBudget.attachmentBytes(storageUsed(),getFilesDir().getUsableSpace(),heapLimit(),StorageBudget.MAX_PDF_BYTES);
        if(budget<=0)throw new IOException("Espace insuffisant");
        String name="Document.pdf";
        try(android.database.Cursor cursor=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){
            if(cursor!=null&&cursor.moveToFirst()&&!cursor.isNull(0))name=cursor.getString(0);
        }catch(Exception ignored){}
        JSONObject doc=PdfAttachments.fromStream(getContentResolver().openInputStream(uri),name,budget);
        JSONObject before=copy(current);JSONArray docs=current.optJSONArray("pdfAttachments");if(docs==null)docs=new JSONArray();
        docs.put(doc);put(current,"pdfAttachments",docs);dirty=true;
        if(saveCurrent(false)){showEditor(copy(current));toast("PDF joint à la note");}else{current=before;dirty=true;toast("PDF non enregistré : quota ou espace insuffisant");}
    }
    private void confirmRecording(){
        if(pendingClip!=null){recoverAudio();return;}
        if(AudioTools.count(current)>=AudioTools.MAX_CLIPS){toast("6 enregistrements maximum par note");return;}
        if(!saveCurrent(false))return;
        long allowed=StorageBudget.durationMillis(audioBudget());
        if(allowed<1000){toast("Espace insuffisant : exportez puis libérez des données du carnet");return;}
        new AlertDialog.Builder(this).setTitle("Autorisation d’enregistrer")
            .setMessage("Enregistrez uniquement avec l’accord des personnes concernées. Le micro reste actif tant que la barre REC est visible. Limite actuelle : "+AudioTools.duration(allowed)+" par extrait (30 minutes maximum, selon la mémoire et le stockage). L’enregistrement s’arrête en quittant l’application. "+(encrypted?"Les extraits sauvegardés seront chiffrés avec le carnet ; le fichier temporaire est en clair dans le cache privé.":"Le carnet n’est pas chiffré. Activez le chiffrement dans Sécurité du carnet pour protéger les extraits sauvegardés."))
            .setNegativeButton("Annuler",null).setPositiveButton("J’ai l’autorisation",(d,i)->requestMicrophone()).show();
    }
    private void requestMicrophone(){
        if(!editing||blocked||locked||recorder!=null||pendingClip!=null)return;
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            permissionNoteId=current.optString("id");
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},MIC_PERMISSION);
        }else startRecording();
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        super.onRequestPermissionsResult(request,permissions,results);
        if(request!=MIC_PERMISSION)return;
        String id=permissionNoteId;permissionNoteId=null;
        if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED&&editing&&!blocked&&!locked&&current.optString("id").equals(id))startRecording();
        else toast("Microphone non autorisé");
    }
    @SuppressWarnings("deprecation")
    private void startRecording(){
        if(!editing||blocked||locked||recorder!=null||pendingClip!=null||AudioTools.count(current)>=AudioTools.MAX_CLIPS)return;
        int budget=audioBudget();recordingLimit=StorageBudget.durationMillis(budget);
        if(recordingLimit<1000){toast("Espace insuffisant pour enregistrer");return;}
        releaseAudioPlayer();
        android.media.MediaRecorder created=null;
        try{
            audioTemp=File.createTempFile("calepin-audio-",".m4a",getCacheDir());
            created=android.os.Build.VERSION.SDK_INT>=31?new android.media.MediaRecorder(this):new android.media.MediaRecorder();
            created.setAudioSource(android.media.MediaRecorder.AudioSource.MIC);
            created.setOutputFormat(android.media.MediaRecorder.OutputFormat.MPEG_4);
            created.setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AAC);
            created.setAudioEncodingBitRate(StorageBudget.AUDIO_BITRATE);created.setAudioSamplingRate(22050);
            created.setAudioChannels(1);created.setOutputFile(audioTemp.getAbsolutePath());
            created.setMaxDuration((int)recordingLimit);created.setMaxFileSize(budget-16384);
            created.setOnInfoListener((mr,what,extra)->{if(mr==recorder&&(what==android.media.MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED||what==android.media.MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED))finishRecording();});
            created.setOnErrorListener((mr,what,extra)->{if(mr==recorder){abortRecording();toast("Enregistrement interrompu par Android");}});
            created.prepare();created.start();recorder=created;recordingNoteId=current.optString("id");recordedMillis=0;recordingPaused=false;recordingStarted=android.os.SystemClock.elapsedRealtime();
            recordingBar=vertical();recordingBar.setBackground(panel(surface,outline,8));recordingBar.setPadding(dp(6),dp(3),dp(6),dp(3));
            audioClock=label("REC · 00:00",14);audioClock.setTextColor(dark?0xFFFCA5A5:0xFFB91C1C);recordingBar.addView(audioClock);
            LinearLayout actions=horizontal();audioPause=button("Pause audio",this::toggleAudioPause);equal(actions,audioPause);equal(actions,button("Terminer audio",this::finishRecording));recordingBar.addView(actions);
            root.addView(recordingBar,1);handler.post(audioTick);toast("Enregistrement en cours");
        }catch(Exception e){
            if(created!=null)try{created.release();}catch(Exception ignored){}
            recorder=null;if(audioTemp!=null)audioTemp.delete();audioTemp=null;clearRecordingBar();toast("Microphone ou enregistreur indisponible");
        }
    }
    private void toggleAudioPause(){
        if(recorder==null)return;
        try{
            if(recordingPaused){recorder.resume();recordingStarted=android.os.SystemClock.elapsedRealtime();recordingPaused=false;audioPause.setText("Pause audio");}
            else{long elapsed=audioDuration();recorder.pause();recordedMillis=elapsed;recordingPaused=true;audioPause.setText("Reprendre audio");}
        }catch(Exception e){toast("Pause ou reprise impossible");}
    }
    private void clearRecordingBar(){
        handler.removeCallbacks(audioTick);
        if(recordingBar!=null&&recordingBar.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)recordingBar.getParent()).removeView(recordingBar);
        recordingBar=null;audioPause=null;audioClock=null;
    }
    private void abortRecording(){
        android.media.MediaRecorder mr=recorder;recorder=null;
        if(mr!=null)try{mr.release();}catch(Exception ignored){}
        if(audioTemp!=null)audioTemp.delete();audioTemp=null;recordingNoteId=null;clearRecordingBar();
    }
    private void finishRecording(){
        if(recorder==null)return;
        long duration=Math.min(recordingLimit,audioDuration());String id=recordingNoteId;
        android.media.MediaRecorder mr=recorder;recorder=null;File file=audioTemp;audioTemp=null;boolean finished=false;
        try{mr.stop();finished=true;}catch(Exception e){Log.w("CalepinNative","Audio stop failed",e);}
        finally{try{mr.release();}catch(Exception ignored){}clearRecordingBar();}
        try{
            if(!finished||file==null||duration<500||!editing||current==null||!current.optString("id").equals(id))throw new IOException("Audio incomplet");
            pendingClip=AudioTools.fromFile(file,duration);
            if(savePendingAudio())toast("Audio enregistré dans la note");else toast("Audio non sauvegardé : ouvrez Audio pour réessayer ou exporter");
        }catch(Exception e){recordingNoteId=null;toast("Enregistrement trop court, interrompu ou illisible");}
        finally{if(file!=null)file.delete();}
    }
    private boolean savePendingAudio(){
        if(pendingClip==null)return true;
        if(!editing||blocked||locked||!current.optString("id").equals(recordingNoteId)||AudioTools.count(current)>=AudioTools.MAX_CLIPS)return false;
        JSONObject before=copy(current);
        JSONArray clips=current.optJSONArray("audio");if(clips==null)clips=new JSONArray();
        clips.put(pendingClip);put(current,"audio",clips);dirty=true;
        if(saveCurrent(false)){pendingClip=null;recordingNoteId=null;refreshAudio();return true;}
        current=before;dirty=true;refreshAudio();return false;
    }
    private boolean settleAudio(){
        if(recorder!=null)finishRecording();
        if(pendingClip!=null&&!savePendingAudio()){recoverAudio();return false;}
        return true;
    }
    private void recoverAudio(){
        if(pendingClip==null)return;
        new AlertDialog.Builder(this).setTitle("Audio non sauvegardé")
            .setMessage("L’extrait reste en mémoire tant que l’application fonctionne. Réessayez, exportez-le en M4A ou abandonnez-le. Ne quittez pas l’application avant de l’avoir récupéré.")
            .setPositiveButton("Réessayer",(d,i)->{if(savePendingAudio())toast("Audio sauvegardé");else toast("Espace insuffisant ou stockage inaccessible");})
            .setNeutralButton("Exporter",(d,i)->exportAudio(pendingClip))
            .setNegativeButton("Abandonner",(d,i)->new AlertDialog.Builder(this).setTitle("Abandonner définitivement cet extrait ?").setNegativeButton("Annuler",null).setPositiveButton("Abandonner",(x,y)->{pendingClip=null;recordingNoteId=null;}).show()).show();
    }
    private void releaseAudioPlayer(){if(audioPlayer!=null){try{audioPlayer.release();}catch(Exception ignored){}audioPlayer=null;}}
    private void playClip(int index){
        if(!editing||blocked||locked)return;
        JSONArray clips=current.optJSONArray("audio");if(clips==null||index<0||index>=clips.length())return;
        JSONObject clip=clips.optJSONObject(index);if(clip==null)return;
        final String id=current.optString("id"),clipId=clip.optString("id");
        LinearLayout form=vertical();form.setPadding(dp(16),dp(8),dp(16),dp(8));
        EditText name=field("Nom de l’enregistrement",clip.optString("name"),false);
        name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(100)});form.addView(name);
        form.addView(label("Durée : "+AudioTools.duration(clip.optLong("durationMs")),14));
        Button play=button("Lecture audio",()->{});form.addView(play);
        play.setOnClickListener(v->{
            try{
                if(audioPlayer==null){
                    android.media.MediaPlayer player=new android.media.MediaPlayer();
                    audioPlayer=player;
                    player.setDataSource(new AudioTools.MemorySource(AudioTools.bytes(clip)));
                    player.setOnCompletionListener(mp->{if(mp==audioPlayer){releaseAudioPlayer();play.setText("Lecture audio");}});
                    player.setOnErrorListener((mp,what,extra)->{releaseAudioPlayer();play.setText("Lecture audio");toast("Audio illisible");return true;});
                    player.prepare();player.start();play.setText("Pause lecture");
                }else if(audioPlayer.isPlaying()){audioPlayer.pause();play.setText("Reprendre lecture");}
                else{audioPlayer.start();play.setText("Pause lecture");}
            }catch(Exception e){releaseAudioPlayer();play.setText("Lecture audio");toast("Lecture impossible");}
        });
        Button transcribe=button("Transcrire en français",()->{});form.addView(transcribe);
        form.addView(button("Exporter M4A",()->exportAudio(clip)));
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle("Enregistrement audio").setView(form)
            .setPositiveButton("Enregistrer le nom",(x,y)->changeAudio(id,clipId,name.getText().toString(),false))
            .setNegativeButton("Fermer",null).setNeutralButton("Supprimer",(x,y)->new AlertDialog.Builder(this).setTitle("Supprimer cet audio ?").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(a,b)->changeAudio(id,clipId,"",true)).show()).create();
        transcribe.setOnClickListener(v->{dlg.dismiss();openTranscript(id,clipId);});
        dlg.setOnDismissListener(x->releaseAudioPlayer());dlg.show();
    }
    private JSONObject findClip(String noteId,String clipId){
        if(!editing||blocked||locked||current==null||!noteId.equals(current.optString("id")))return null;
        JSONArray clips=current.optJSONArray("audio");if(clips==null)return null;
        for(int i=0;i<clips.length();i++){JSONObject clip=clips.optJSONObject(i);if(clip!=null&&clipId.equals(clip.optString("id")))return clip;}
        return null;
    }
    private void openTranscript(String noteId,String clipId){
        JSONObject clip=findClip(noteId,clipId);if(clip==null||transcriptionBusy||recorder!=null)return;
        String saved=clip.optString("transcript");
        if(!saved.isEmpty())reviewTranscript(noteId,clipId,saved);else runTranscript(noteId,clipId);
    }
    private void runTranscript(String noteId,String clipId){
        JSONObject clip=findClip(noteId,clipId);if(clip==null||transcriptionBusy||recorder!=null)return;
        byte[] raw;try{raw=AudioTools.bytes(clip);}catch(Exception e){toast("Audio illisible");return;}
        releaseAudioPlayer();transcriptionBusy=true;
        final java.util.concurrent.atomic.AtomicBoolean cancelled=new java.util.concurrent.atomic.AtomicBoolean(false);
        transcriptionCancel=cancelled;
        final android.app.ProgressDialog progress=new android.app.ProgressDialog(this);
        progress.setTitle("Transcription locale");progress.setMessage("Préparation du modèle français…");
        progress.setCancelable(false);progress.setButton(AlertDialog.BUTTON_NEGATIVE,"Annuler",(d,i)->cancelled.set(true));progress.show();
        new Thread(()->{
            String result=null;Throwable error=null;
            try{result=VoiceTranscriber.transcribe(getApplicationContext(),raw,cancelled,percent->runOnUiThread(()->{
                if(!isFinishing()&&!isDestroyed()&&progress.isShowing())progress.setMessage("Reconnaissance française hors connexion · "+percent+" %");
            }));}
            catch(Exception|LinkageError e){error=e;Log.w("CalepinNative","Transcription locale interrompue",e);}
            finally{java.util.Arrays.fill(raw,(byte)0);}
            final String recognized=result;final Throwable failure=error;
            runOnUiThread(()->{
                transcriptionBusy=false;transcriptionCancel=null;
                if(isFinishing()||isDestroyed())return;
                progress.dismiss();
                if(cancelled.get())return;
                if(findClip(noteId,clipId)==null)return;
                if(failure!=null){toast("Transcription indisponible : vérifiez l’espace libre et la compatibilité du téléphone.");return;}
                reviewTranscript(noteId,clipId,recognized==null?"":recognized);
            });
        },"calepin-vosk").start();
    }
    private void reviewTranscript(String noteId,String clipId,String text){
        if(findClip(noteId,clipId)==null)return;
        android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(12),dp(8),dp(12),dp(8));
        TextView heading=label("Transcription audio",23);heading.setTextColor(accent);layout.addView(heading);
        layout.addView(label(text.trim().isEmpty()?"Aucune parole reconnue. Vous pouvez saisir le texte manuellement ou relancer la reconnaissance.":"Vérifiez le texte : le moteur peut se tromper sur les mots techniques, les chiffres et les voix superposées.",14));
        EditText result=field("Texte transcrit",AudioTools.cleanTranscript(text),true);
        result.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(AudioTools.TRANSCRIPT_LIMIT)});
        result.setGravity(android.view.Gravity.TOP|android.view.Gravity.START);layout.addView(result,new LinearLayout.LayoutParams(-1,0,1));
        layout.addView(label("24 000 caractères maximum par extrait · recherche dans le carnet.",12));
        LinearLayout actions=horizontal();equal(actions,button("Enregistrer transcription",()->{if(saveTranscript(noteId,clipId,result.getText().toString(),false))dialog.dismiss();}));
        equal(actions,button("Ajouter à la note",()->{if(saveTranscript(noteId,clipId,result.getText().toString(),true))dialog.dismiss();}));layout.addView(actions);
        LinearLayout more=horizontal();equal(more,button("Relancer transcription",()->new AlertDialog.Builder(this).setTitle("Relancer la reconnaissance ?").setMessage("Les modifications non enregistrées seront perdues.").setNegativeButton("Annuler",null).setPositiveButton("Relancer",(x,y)->{dialog.dismiss();runTranscript(noteId,clipId);}).show()));
        equal(more,button("Fermer transcription",dialog::dismiss));layout.addView(more);
        layout.addView(button("Copier la transcription",()->{android.content.ClipboardManager manager=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(manager!=null){manager.setPrimaryClip(android.content.ClipData.newPlainText("Transcription",result.getText().toString()));toast("Texte copié");}}));
        layout.setFocusableInTouchMode(true);layout.requestFocus();dialog.setContentView(layout);dialog.show();
        if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);}
    }
    private boolean saveTranscript(String noteId,String clipId,String text,boolean append){
        JSONObject clip=findClip(noteId,clipId);if(clip==null)return false;
        text=AudioTools.cleanTranscript(text).trim();
        if(append&&text.isEmpty()){toast("Aucun texte à ajouter");return false;}
        JSONObject before=copy(current);String previous=content.getText().toString();
        put(clip,"transcript",text);
        if(append)content.append((previous.isEmpty()?"":"\n\n")+"[Transcription audio – à vérifier : "+clip.optString("name")+"]\n"+text);
        dirty=true;
        if(saveCurrent(false)){refreshAudio();toast(append?"Transcription ajoutée à la note":"Transcription enregistrée");return true;}
        current=before;if(append)content.setText(previous);dirty=true;toast("Transcription non enregistrée : stockage indisponible");return false;
    }
    private void changeAudio(String noteId,String clipId,String name,boolean remove){
        if(!editing||blocked||!current.optString("id").equals(noteId))return;
        JSONArray clips=current.optJSONArray("audio");if(clips==null)return;
        JSONObject before=copy(current);
        for(int i=0;i<clips.length();i++){
            JSONObject clip=clips.optJSONObject(i);
            if(clip==null||!clipId.equals(clip.optString("id")))continue;
            if(remove)clips.remove(i);else put(clip,"name",AudioTools.cleanName(name));
            dirty=true;
            if(saveCurrent(false)){refreshAudio();toast(remove?"Audio supprimé":"Nom enregistré");}
            else{current=before;dirty=true;refreshAudio();}
            return;
        }
    }
    private void exportAudio(JSONObject clip){
        if(clip==null)return;
        new AlertDialog.Builder(this).setTitle("Exporter un audio non chiffré ?")
            .setMessage("Le fichier M4A sera lisible sans mot de passe. Respectez l’autorisation d’enregistrement et les règles de confidentialité.")
            .setNegativeButton("Annuler",null).setPositiveButton("Exporter",(d,i)->{
                try{pendingAudioExport=AudioTools.bytes(clip);createFile(SAVE_AUDIO,"audio/mp4",PdfPages.filename(clip.optString("name"))+".m4a");}
                catch(Exception e){pendingAudioExport=null;toast("Audio illisible");}
            }).show();
    }
    private void multipage(){
        if(!editing||blocked||locked)return;
        if(!saveCurrent(false))return;
        JSONArray images=current.optJSONArray("images");
        if(images==null||images.length()==0){toast("Ajoutez d’abord des photos ou scans à la note.");return;}
        hideKeyboard();
        JSONObject snapshot=copy(current);
        JSONArray meta=PhotoTools.metadata(snapshot,images.length());
        ArrayList<Integer> order=new ArrayList<>();
        for(int i=0;i<images.length();i++)order.add(i);
        final android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(12),dp(8),dp(12),dp(8));
        TextView heading=label("PDF multipage",23);heading.setTextColor(accent);layout.addView(heading);
        EditText name=field("Nom du document PDF",snapshot.optString("title","Document"),false);name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(100)});layout.addView(name);
        CheckBox captions=new CheckBox(this);captions.setText("Afficher les légendes et numéros de page");captions.setTextColor(fg);captions.setChecked(true);layout.addView(captions);
        TextView count=label("",14);layout.addView(count);
        LinearLayout select=horizontal();layout.addView(select);
        ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout pages=vertical();scroll.addView(pages);
        final Runnable[] refresh=new Runnable[1];
        refresh[0]=()->{
            pages.removeAllViews();count.setText(order.size()+" page(s) sélectionnée(s) sur "+images.length());
            ArrayList<Integer> display=new ArrayList<>(order);
            for(int i=0;i<images.length();i++)if(!order.contains(i))display.add(i);
            for(int index:display){
                int pos=order.indexOf(index);
                String caption=meta.optJSONObject(index).optString("caption");
                LinearLayout tile=vertical();sectionStyle(tile);tile.setPadding(dp(8),dp(4),dp(8),dp(4));
                CheckBox check=new CheckBox(this);check.setTextColor(fg);check.setChecked(pos>=0);
                check.setText((pos>=0?"Page "+(pos+1)+" · ":"Exclue · ")+"Photo "+(index+1)+(caption.isEmpty()?"":" · "+caption));
                check.setContentDescription("Inclure photo "+(index+1));tile.addView(check);
                check.setOnCheckedChangeListener((v,checked)->{if(checked&&!order.contains(index))order.add(index);else if(!checked)order.remove(Integer.valueOf(index));refresh[0].run();});
                LinearLayout actions=horizontal();
                Button up=button("Monter",()->{int p=order.indexOf(index);if(p>0){Collections.swap(order,p,p-1);refresh[0].run();}});up.setContentDescription("Monter photo "+(index+1));up.setEnabled(pos>0);equal(actions,up);
                Button down=button("Descendre",()->{int p=order.indexOf(index);if(p>=0&&p<order.size()-1){Collections.swap(order,p,p+1);refresh[0].run();}});down.setContentDescription("Descendre photo "+(index+1));down.setEnabled(pos>=0&&pos<order.size()-1);equal(actions,down);
                Button preview=button("Aperçu",()->previewPdfPhoto(snapshot,index));preview.setContentDescription("Aperçu photo "+(index+1));equal(actions,preview);tile.addView(actions);pages.addView(tile);
            }
        };
        equal(select,button("Tout sélectionner",()->{order.clear();for(int i=0;i<images.length();i++)order.add(i);refresh[0].run();}));
        equal(select,button("Tout désélectionner",()->{order.clear();refresh[0].run();}));
        refresh[0].run();
        LinearLayout actions=horizontal();
        equal(actions,button("Fermer PDF",dialog::dismiss));
        equal(actions,button("Exporter le PDF",()->{
            if(order.isEmpty()){toast("Sélectionnez au moins une page");return;}
            String filename=PdfPages.filename(name.getText().toString());
            new AlertDialog.Builder(this).setTitle("Exporter un PDF non chiffré ?").setMessage("Le fichier sera lisible sans mot de passe. Les photos originales ne seront pas modifiées.").setNegativeButton("Annuler",null).setPositiveButton("Exporter",(x,y)->{
                pendingPagesNote=snapshot;pendingPageOrder=new int[order.size()];for(int i=0;i<order.size();i++)pendingPageOrder[i]=order.get(i);
                pendingPagesTitle=filename;pendingPagesCaptions=captions.isChecked();dialog.dismiss();
                createFile(SAVE_MULTIPAGE,"application/pdf",filename+".pdf");
            }).show();
        }));layout.addView(actions);
        layout.setFocusableInTouchMode(true);layout.requestFocus();dialog.setContentView(layout);dialog.show();
        if(dialog.getWindow()!=null){dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);}
    }
    private void previewPdfPhoto(JSONObject snapshot,int index){
        Bitmap bitmap=null;
        try{
            bitmap=PhotoTools.decode(snapshot.optJSONArray("images").getString(index),2400);
            if(bitmap==null)throw new IOException("Image");
            final Bitmap b=bitmap;
            android.app.Dialog dialog=new android.app.Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
            LinearLayout layout=vertical();layout.setBackgroundColor(bg);layout.setPadding(dp(10),dp(8),dp(10),dp(8));
            layout.addView(label("Aperçu photo "+(index+1),22));
            PhotoTools.ZoomView zoom=new PhotoTools.ZoomView(this,b);layout.addView(zoom,new LinearLayout.LayoutParams(-1,0,1));
            layout.addView(button("Retour aux pages",dialog::dismiss));
            dialog.setContentView(layout);dialog.setOnDismissListener(x->{zoom.release();b.recycle();});dialog.show();
            if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
        }catch(Exception e){if(bitmap!=null&&!bitmap.isRecycled())bitmap.recycle();toast("Photo illisible");}
    }
    private void pdf(){if(!saveCurrent(false))return;new AlertDialog.Builder(this).setTitle("PDF non chiffré").setMessage("Le document exporté sera lisible sans mot de passe. Ne pas partager de données confidentielles.").setNegativeButton("Annuler",null).setPositiveButton("Exporter",(x,y)->{pendingPdf=copy(current);createFile(SAVE_PDF,"application/pdf","calepin-note.pdf");}).show();}
    private void writePdf(Uri uri,JSONObject n)throws Exception{
        PdfDocument doc=new PdfDocument();
        try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
            if(out==null)throw new IOException("Fichier");
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(Color.BLACK);p.setTextSize(12);
            String all=n.optString("title")+"\n"+(plan(n)!=null?planningSummary(n)+"\n":"")+(agendaDate(n)!=null?agendaText(n)+"\n":"")+n.optString("category")+" · "+n.optString("site")+"\n"+(journalType(n)>=0?"Événement : "+n.optString("journalType")+" · "+date(n.optLong("journalAt",n.optLong("createdAt")))+"\nDernière modification : "+date(n.optLong("updatedAt"))+"\n":"")+"Auteur : "+n.optString("author")+" | "+date(n.optLong("createdAt"))+"\n\n"+n.optString("content")+"\n\nNote personnelle – ne remplace pas la main courante officielle.";
            ArrayList<String> lines=new ArrayList<>();for(String line:all.split("\n",-1)){if(line.isEmpty()){lines.add("");continue;}while(!line.isEmpty()){int count=p.breakText(line,true,510,null);count=Math.max(1,count);lines.add(line.substring(0,count));line=line.substring(count);}}
            int pageNo=1;
            for(int i=0;i<lines.size();){PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pageNo++).create());Canvas c=page.getCanvas();int y=45;while(i<lines.size()&&y<800){c.drawText(lines.get(i++),40,y,p);y+=17;}doc.finishPage(page);}
            JSONArray imgs=n.optJSONArray("images");
            if(imgs!=null){
                JSONArray meta=PhotoTools.metadata(n,imgs.length());
                for(int i=0;i<imgs.length();i++){
                    Bitmap b=null;try{
                        b=PhotoTools.decode(imgs.getString(i),3200);if(b==null)continue;
                        PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pageNo++).create());
                        Canvas canvas=page.getCanvas();canvas.drawText("Photo "+(i+1),40,35,p);
                        String caption=meta.optJSONObject(i).optString("caption");int y=54;
                        while(!caption.isEmpty()){int count=Math.max(1,p.breakText(caption,true,510,null));canvas.drawText(caption.substring(0,count),40,y,p);caption=caption.substring(count);y+=16;}
                        float scale=Math.min(515f/b.getWidth(),(790f-y)/b.getHeight());canvas.drawBitmap(b,null,new android.graphics.RectF(40,y,40+b.getWidth()*scale,y+b.getHeight()*scale),null);
                        doc.finishPage(page);
                    }finally{if(b!=null)b.recycle();}
                }
            }
            JSONArray ink=InkPage.clean(n.optJSONArray("ink"));
            if(ink.length()>0){
                PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pageNo++).create());
                Canvas canvas=page.getCanvas();canvas.drawText("Page manuscrite",40,35,p);
                InkPage.drawPage(canvas,new android.graphics.RectF(40,50,555,778),ink,false);
                doc.finishPage(page);
            }
            JSONArray sig=InkPage.clean(n.optJSONArray("journalSignature"));
            if(journalType(n)>=0&&sig.length()>0){PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pageNo++).create());Canvas canvas=page.getCanvas();canvas.drawText("Signature manuscrite personnelle (non certifiée)",40,35,p);InkPage.drawPage(canvas,new android.graphics.RectF(40,50,555,778),sig,false);doc.finishPage(page);}
            doc.writeTo(out);
        }finally{doc.close();}
    }
    private void writeBackupDocument(Uri uri,byte[] bytes){
        securityBusy=true;
        android.app.ProgressDialog progress=new android.app.ProgressDialog(this);
        progress.setMessage("Enregistrement de la sauvegarde…");progress.setCancelable(false);progress.show();
        new Thread(()->{
            boolean written=false;
            try{
                try(OutputStream out=getContentResolver().openOutputStream(uri,"w")){
                    if(out==null)throw new IOException("Destination indisponible");
                    out.write(bytes);out.flush();
                }
                written=true;
            }catch(Exception|OutOfMemoryError ignored){}
            finally{Arrays.fill(bytes,(byte)0);}
            final boolean ok=written;
            runOnUiThread(()->{securityBusy=false;if(isFinishing()||isDestroyed())return;progress.dismiss();
                if(ok){
                    getPreferences(0).edit().putLong("lastPlainBackup",System.currentTimeMillis()).apply();
                    securityEvent("Sauvegarde JSON sans code écrite");
                    toast("Sauvegarde sans code écrite. Sur Drive, vérifiez la fin de l’envoi.");
                }else toast("Échec d’écriture : vérifiez l’espace, le compte ou la connexion, puis réessayez.");
            });
        },"calepin-json-write").start();
    }
    private void readPlainBackup(Uri uri){
        securityBusy=true;
        android.app.ProgressDialog progress=new android.app.ProgressDialog(this);
        progress.setMessage("Lecture de la sauvegarde…");progress.setCancelable(false);progress.show();
        new Thread(()->{
            JSONObject parsed=null;boolean isCsp=false;byte[] bytes=null;
            try{
                bytes=readBounded(getContentResolver().openInputStream(uri),notebookQuota()+BackupPolicy.EXTRA_LIMIT+65536);
                isCsp=SecureCodec.startsWith(bytes,SecureCodec.BACKUP_MAGIC);
                if(!isCsp)parsed=new JSONObject(new String(bytes,StandardCharsets.UTF_8));
            }catch(Exception|OutOfMemoryError ignored){}
            finally{if(bytes!=null)Arrays.fill(bytes,(byte)0);}
            final JSONObject backup=parsed;final boolean encryptedFile=isCsp;
            runOnUiThread(()->{securityBusy=false;if(isFinishing()||isDestroyed())return;progress.dismiss();
                if(locked)return;
                if(encryptedFile){toast("Ancien fichier CSP chiffré. Il ne s’ouvre que dans une version compatible avec son code d’origine.");return;}
                try{if(backup==null)throw new IOException("JSON");importObject(backup,true);}
                catch(Exception|OutOfMemoryError e){toast("Sauvegarde JSON invalide ou illisible. Vérifiez le fichier sélectionné.");}
            });
        },"calepin-json-read").start();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);
        if(request==PICK_AI_MODEL){if(result==RESULT_OK&&data!=null&&data.getData()!=null)importAiModel(data.getData());return;}
        if(request==AUTH){authPending=false;if(locked&&result==RESULT_OK)initializeNotebook();return;}
        if(request==PICK_QCM){
            if(!locked&&result==RESULT_OK&&data!=null&&data.getData()!=null){
                try{QcmAcademy.importBank(this,getContentResolver().openInputStream(data.getData()));toast("Banque QCM importée");openAcademy();}
                catch(Exception e){Log.w("CalepinNative","Import QCM invalide",e);toast("Banque QCM invalide : aucune ancienne banque remplacée");}
            }return;
        }
        if(request==PICK_PDF_ATTACHMENT){
            String id=attachmentNoteId;attachmentNoteId=null;
            if(result==RESULT_OK&&data!=null&&data.getData()!=null&&editing&&!locked&&current.optString("id").equals(id)){
                try{attachPdf(data.getData());}catch(Exception|OutOfMemoryError e){toast("PDF non importé : format, taille ou espace insuffisant");}
            }return;
        }
        if(request==SAVE_PDF_ATTACHMENT){
            byte[] bytes=pendingPdfAttachment;pendingPdfAttachment=null;
            try{if(result==RESULT_OK&&data!=null&&data.getData()!=null&&!locked&&bytes!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException();out.write(bytes);toast("PDF exporté");}}}
            catch(Exception e){toast("Échec de l’export PDF");}finally{if(bytes!=null)Arrays.fill(bytes,(byte)0);}return;
        }
        if(request==SAVE_AUDIO){
            byte[] bytes=pendingAudioExport;pendingAudioExport=null;
            if(result!=RESULT_OK||data==null||data.getData()==null)return;
            if(locked||bytes==null){toast("Export interrompu");return;}
            try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                if(out==null)throw new IOException("Destination");out.write(bytes);toast("Audio exporté");
            }catch(Exception e){toast("Échec de l’export audio");}
            finally{java.util.Arrays.fill(bytes,(byte)0);}
            return;
        }
        if(request==SAVE_MULTIPAGE){
            JSONObject note=pendingPagesNote;int[] order=pendingPageOrder;String heading=pendingPagesTitle;boolean captions=pendingPagesCaptions;
            pendingPagesNote=null;pendingPageOrder=null;pendingPagesTitle=null;
            if(result!=RESULT_OK||data==null||data.getData()==null)return;
            if(locked||note==null||order==null){toast("Export interrompu : recommencez depuis la note");return;}
            try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                if(out==null)throw new IOException("Destination");
                PdfPages.write(out,note,order,heading,captions);toast("PDF multipage enregistré");
            }catch(Exception e){toast("PDF non enregistré ou incomplet : réessayez");}
            return;
        }
        if(locked)return;
        if(request==SAVE_PLAIN_BACKUP){
            byte[] bytes=pendingPlainBackup;pendingPlainBackup=null;
            if(result==RESULT_OK&&data!=null&&data.getData()!=null&&bytes!=null)writeBackupDocument(data.getData(),bytes);
            else if(bytes!=null)Arrays.fill(bytes,(byte)0);
            else if(result==RESULT_OK)toast("Enregistrement interrompu : recréez la sauvegarde.");
            return;
        }
        if(request==PICK_PLAIN_BACKUP){
            if(result==RESULT_OK&&data!=null&&data.getData()!=null)readPlainBackup(data.getData());
            return;
        }
        if(request==CAMERA){
            int mode=cameraMode,index=-1;
            try{
                File f=pendingCameraFile();
                if(result==RESULT_OK&&editing&&current.optString("id").equals(cameraNoteId)&&f!=null&&f.length()>0)index=addPhoto(Uri.fromFile(f),mode);
                else if(result==RESULT_OK)toast("Capture non récupérée");
            }catch(Exception|OutOfMemoryError e){toast("Photo impossible à enregistrer");}
            finally{clearCamera();finishPhotoDraft(index>=0);}
            if(index>=0)openDocumentTool(mode,index);
            return;
        }
        if(request==PICK_PHOTO){
            String id=pickerNoteId;int mode=pickerMode,index=-1;pickerNoteId=null;pickerMode=PHOTO_NORMAL;
            try{
                if(result==RESULT_OK&&data!=null&&editing&&current.optString("id").equals(id)&&data.getData()!=null)
                    index=addPhoto(data.getData(),mode);
            }catch(Exception|OutOfMemoryError e){toast("Photo illisible ou trop volumineuse");}
            finally{finishPhotoDraft(index>=0);}
            if(index>=0)openDocumentTool(mode,index);
            return;
        }
        if(result!=RESULT_OK||data==null)return;try{
        if(request==PICK_JSON&&data.getData()!=null)importJson(data.getData());
        else if(request==SAVE_JSON&&data.getData()!=null&&pendingExport!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException();out.write(pendingExport.getBytes(StandardCharsets.UTF_8));}pendingExport=null;toast("Sauvegarde enregistrée");}
        else if(request==DICTATE&&editing){ArrayList<String> words=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(words!=null&&!words.isEmpty())insert(words.get(0));}
        else if(request==SAVE_PDF&&data.getData()!=null&&pendingPdf!=null){writePdf(data.getData(),pendingPdf);pendingPdf=null;toast("PDF enregistré");}
    }catch(Exception e){toast("Opération impossible : fichier invalide ou inaccessible");}}
    @Override public void onBackPressed(){if(editing)leaveEditor();else super.onBackPressed();}
    @Override protected void onSaveInstanceState(Bundle state){if(editing){if(dirty)saveCurrent(false);state.putString("editorNoteId",current.optString("id"));}
        state.putString("cameraFile",cameraFile);state.putString("cameraNoteId",cameraNoteId);state.putString("pickerNoteId",pickerNoteId);state.putString("provisionalPhotoDraft",provisionalPhotoDraft);state.putInt("cameraMode",cameraMode);state.putInt("pickerMode",pickerMode);super.onSaveInstanceState(state);}
    @Override protected void onResume(){super.onResume();if(ssiView!=null){ssiView.onResume();ssiView.evaluateJavascript("window.suspendPanel && suspendPanel(false)",null);}long now=android.os.SystemClock.elapsedRealtime();if(backgroundSince>0&&lockDelay()>0&&now-backgroundSince>=lockDelay()*60000L)autoLockRequested=true;backgroundSince=0;lastInteraction=now;if(academy!=null)academy.resumeFromBackground();scheduleIdle();}
    @Override protected void onPause(){if(ssiView!=null){ssiView.evaluateJavascript("window.suspendPanel && suspendPanel(true)",null);ssiView.onPause();}backgroundSince=android.os.SystemClock.elapsedRealtime();handler.removeCallbacks(idleCheck);if(academy!=null)academy.pauseForBackground();if(recorder!=null)finishRecording();releaseAudioPlayer();if(editing&&dirty)saveCurrent(false);super.onPause();}
    @Override protected void onDestroy(){if(ssiDialog!=null)ssiDialog.dismiss();if(pendingPlainBackup!=null){Arrays.fill(pendingPlainBackup,(byte)0);pendingPlainBackup=null;}handler.removeCallbacks(refreshNotes);if(expertExam!=null)expertExam.close();if(tutorTts!=null){tutorTts.stop();tutorTts.shutdown();tutorTts=null;}if(tutorDialog!=null)tutorDialog.dismiss();if(academy!=null)academy.close();if(transcriptionCancel!=null)transcriptionCancel.set(true);if(recorder!=null)abortRecording();releaseAudioPlayer();handler.removeCallbacks(autoSave);handler.removeCallbacks(audioTick);handler.removeCallbacks(idleCheck);super.onDestroy();}
}
