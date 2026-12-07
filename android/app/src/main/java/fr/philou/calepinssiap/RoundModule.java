package fr.philou.calepinssiap;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import com.google.zxing.*;
import com.google.zxing.common.*;
import com.google.zxing.qrcode.*;

/** Local personal notebook only. Structured state is kept separate from the official note store. */
final class RoundModule {
    static final int PICK_QR=27;
    private final NativeCalepinActivity host;
    private final SharedPreferences prefs;
    private Dialog screen;
    private java.util.function.Consumer<String> pendingQr;
    private static final int MAX_ROUTES=30,MAX_POINTS=30,MAX_ROUNDS=100,MAX_ISSUES=200;
    RoundModule(NativeCalepinActivity host){this.host=host;prefs=host.getSharedPreferences("ssiap-rounds",Context.MODE_PRIVATE);}
    private int dp(int n){return Math.round(n*host.getResources().getDisplayMetrics().density);}
    private void toast(String s){Toast.makeText(host,s,Toast.LENGTH_SHORT).show();}
    private static void put(JSONObject o,String k,Object v){try{o.put(k,v);}catch(JSONException e){throw new IllegalStateException(e);}}
    private static JSONArray array(JSONObject o,String k){JSONArray a=o.optJSONArray(k);if(a==null)throw new IllegalStateException("Données invalides");return a;}
    private static JSONObject row(JSONArray a,int i){JSONObject o=a.optJSONObject(i);if(o==null)throw new IllegalStateException("Données invalides");return o;}
    private static String now(){return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss",Locale.FRANCE).format(new Date());}
    private static String id(){return UUID.randomUUID().toString();}
    private JSONObject read(){
        String raw=prefs.getString("state",null);
        try{if(raw==null)return new JSONObject("{\"routes\":[],\"rounds\":[],\"issues\":[]}");JSONObject o=new JSONObject(raw);array(o,"routes");array(o,"rounds");array(o,"issues");return o;}
        catch(Exception e){toast("Données de rondes illisibles : aucune réinitialisation automatique");return null;}
    }
    private boolean save(JSONObject o){if(!host.roundAvailable())return false;if(o.toString().length()>1_500_000){toast("Limite de stockage atteinte");return false;}boolean ok=prefs.edit().putString("state",o.toString()).commit();if(!ok)toast("Enregistrement impossible");return ok;}
    private JSONObject find(JSONArray a,String id){for(int i=0;i<a.length();i++){JSONObject o=row(a,i);if(id.equals(o.optString("id")))return o;}return null;}
    private JSONObject active(JSONObject o){JSONArray a=array(o,"rounds");for(int i=0;i<a.length();i++){JSONObject x=row(a,i);if(x.optString("end").isEmpty())return x;}return null;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(host);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView text(String value,int size){TextView t=new TextView(host);t.setText(value);t.setTextSize(size);t.setTextColor(host.roundFg());t.setPadding(dp(2),dp(5),dp(2),dp(5));return t;}
    private void label(LinearLayout area,String s,int size){area.addView(text(s,size));}
    private void button(LinearLayout area,String s,Runnable run){Button b=new Button(host);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->{if(host.roundAvailable())run.run();});area.addView(b);}
    private EditText field(LinearLayout a,String hint,String value,int max,boolean multiline){EditText e=new EditText(host);e.setHint(hint);e.setText(value);e.setTextColor(host.roundFg());e.setSingleLine(!multiline);e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(max)});a.addView(e);return e;}
    private Spinner spinner(LinearLayout area,String[] items){Spinner s=new Spinner(host);ArrayAdapter<String> a=new ArrayAdapter<>(host,android.R.layout.simple_spinner_item,items);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);area.addView(s);return s;}
    private String value(EditText e){return e.getText().toString().trim();}
    private LinearLayout page(String heading,Runnable back){
        if(screen!=null)screen.dismiss();pendingQr=null;
        Dialog d=new Dialog(host,host.roundDark()?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);screen=d;
        LinearLayout root=column();root.setBackgroundColor(host.roundBg());root.setPadding(dp(12),dp(10),dp(12),dp(10));
        TextView h=text(heading,23);h.setTextColor(host.roundAccent());root.addView(h);button(root,back==null?"Fermer Rondes Pro":"Retour",back==null?d::dismiss:back);
        ScrollView scroll=new ScrollView(host);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout area=column();scroll.addView(area);
        root.setFocusableInTouchMode(true);root.requestFocus();d.setContentView(root);d.show();
        if(d.getWindow()!=null){d.getWindow().setLayout(-1,-1);d.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);if(host.roundPrivacy())d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);}
        return area;
    }
    void close(){pendingQr=null;if(screen!=null){screen.dismiss();screen=null;}}
    void open(){
        if(!host.roundAvailable())return;
        LinearLayout a=page("Rondes & Anomalies Pro",null);JSONObject state=read();if(state==null)return;
        label(a,RoundRules.NOTICE,14);label(a,"Stockage privé Android non chiffré par le carnet. Backup Intégral Pro inclut les données de rondes dans le CSP chiffré. Les notes exportées suivent les règles du carnet.",13);
        JSONObject current=active(state);
        int opened=0;JSONArray issues=array(state,"issues");for(int i=0;i<issues.length();i++){JSONObject x=row(issues,i);if(!"Résolue".equals(x.optString("status"))&&!x.optBoolean("training"))opened++;}
        label(a,"Anomalies réelles non résolues : "+opened,17);
        if(current!=null)button(a,"Reprendre la ronde en cours",()->round(current.optString("id")));
        button(a,"Mes circuits personnalisés",this::routes);
        button(a,"Créer un circuit",()->editRoute(null));
        button(a,"Anomalies et suivi",this::issues);
        button(a,"Historique des rondes",this::history);
        button(a,"Simulateur de ronde fictive",()->start(null,true));
    }
    private void routes(){
        LinearLayout a=page("Circuits de ronde",this::open);JSONObject state=read();if(state==null)return;
        button(a,"Nouveau circuit",()->editRoute(null));JSONArray list=array(state,"routes");
        if(list.length()==0)label(a,"Aucun circuit. Créez vos points de contrôle.",15);
        for(int i=0;i<list.length();i++){JSONObject route=row(list,i);String key=route.optString("id");label(a,route.optString("name")+" · "+array(route,"points").length()+" points",19);
            button(a,"Démarrer — "+route.optString("name"),()->start(key,false));
            button(a,"Modifier / afficher les QR",()->editRoute(key));
        }
    }
    private void editRoute(String key){
        JSONObject state=read();if(state==null)return;JSONObject old=key==null?null:find(array(state,"routes"),key);
        if(key!=null&&old==null){routes();return;}
        if(old!=null&&active(state)!=null&&key.equals(active(state).optString("routeId"))){toast("Terminez la ronde active avant modification");return;}
        LinearLayout a=page(key==null?"Créer un circuit":"Modifier le circuit",this::routes);
        EditText name=field(a,"Nom du circuit",old==null?"":old.optString("name"),100,false);
        label(a,"Un point par ligne : emplacement | contrôle. Exemple : Accueil | Dégagements",14);
        StringBuilder lines=new StringBuilder();if(old!=null){JSONArray pts=array(old,"points");for(int i=0;i<pts.length();i++){JSONObject p=row(pts,i);lines.append(p.optString("place")).append(" | ").append(p.optString("check")).append("\n");}}
        EditText points=field(a,"Points et contrôles",lines.toString(),8500,true);points.setMinLines(5);
        label(a,"Contrôles suggérés : "+String.join(", ",RoundRules.CHECKS),14);
        button(a,"Enregistrer le circuit",()->{
            String n=RoundRules.clean(value(name),100);if(n.isEmpty()){toast("Indiquez un nom");return;}
            JSONArray pts=new JSONArray();for(String line:value(points).split("\\r?\\n")){if(line.trim().isEmpty())continue;String[] parts=line.split("\\|",2);if(parts.length!=2||!RoundRules.validPoint(parts[0],parts[1])||pts.length()>=MAX_POINTS){toast("Format emplacement | contrôle, 30 points maximum");return;}
                JSONObject p=new JSONObject();put(p,"place",RoundRules.clean(parts[0],120));put(p,"check",RoundRules.clean(parts[1],160));pts.put(p);}
            if(pts.length()==0){toast("Ajoutez au moins un point");return;}
            JSONObject fresh=read();if(fresh==null)return;JSONArray list=array(fresh,"routes");JSONObject route=key==null?null:find(list,key);
            if(route==null&&list.length()>=MAX_ROUTES){toast("30 circuits maximum");return;}
            // A new QR namespace invalidates previous labels whenever the route changes.
            if(route==null){route=new JSONObject();put(route,"id",id());list.put(route);}
            put(route,"qrId",id());put(route,"name",n);put(route,"points",pts);
            if(save(fresh)){toast("Circuit enregistré · nouveaux QR");routes();}
        });
        if(old!=null){label(a,"Les QR sont régénérés lors d’une modification du circuit.",13);JSONArray pts=array(old,"points");for(int i=0;i<pts.length();i++){final int index=i;button(a,"QR "+(i+1)+" — "+row(pts,i).optString("place"),()->showQr(RoundRules.token(old.optString("qrId"),index)));}
            button(a,"Supprimer ce circuit",()->new AlertDialog.Builder(host).setTitle("Supprimer le circuit ?").setMessage("Les rondes passées et anomalies restent conservées.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{JSONObject fresh=read();if(fresh==null)return;JSONArray list=array(fresh,"routes");for(int i=0;i<list.length();i++)if(key.equals(row(list,i).optString("id"))){list.remove(i);break;}if(save(fresh))routes();}).show());}
    }
    private void showQr(String token){
        try{BitMatrix matrix=new QRCodeWriter().encode(token,BarcodeFormat.QR_CODE,600,600);int[] pixels=new int[600*600];for(int y=0;y<600;y++)for(int x=0;x<600;x++)pixels[y*600+x]=matrix.get(x,y)?Color.BLACK:Color.WHITE;
            Bitmap bm=Bitmap.createBitmap(pixels,600,600,Bitmap.Config.ARGB_8888);ImageView image=new ImageView(host);image.setImageBitmap(bm);image.setAdjustViewBounds(true);image.setContentDescription("QR de pointage personnel");LinearLayout a=column();a.addView(image,new LinearLayout.LayoutParams(-1,dp(260)));TextView code=text(token,12);code.setTextIsSelectable(true);a.addView(code);
            AlertDialog d=new AlertDialog.Builder(host).setTitle("QR du point").setView(a).setMessage("Code personnel non certifié.").setPositiveButton("Fermer",null).create();d.setOnDismissListener(x->{image.setImageDrawable(null);bm.recycle();});d.show();
        }catch(Exception|OutOfMemoryError e){toast("QR indisponible");}
    }
    private void start(String routeId,boolean training){
        JSONObject s=read();if(s==null)return;JSONObject current=active(s);if(current!=null){toast("Une ronde est déjà en cours");round(current.optString("id"));return;}
        if(array(s,"rounds").length()>=MAX_ROUNDS){toast("100 rondes maximum. Exportez puis supprimez une ronde terminée.");return;}
        JSONObject route=training?null:find(array(s,"routes"),routeId);if(!training&&route==null)return;
        JSONArray pts;
        if(training){pts=new JSONArray();String[][] examples={{"Accueil fictif","Dégagements"},{"Réserve fictive","Porte coupe-feu"},{"Couloir fictif","Éclairage de sécurité"},{"Local fictif","Moyens de secours"}};for(String[] e:examples){JSONObject p=new JSONObject();put(p,"place",e[0]);put(p,"check",e[1]);pts.put(p);}}
        else pts=array(route,"points");
        JSONObject run=new JSONObject();put(run,"id",id());put(run,"routeId",training?"":routeId);put(run,"qrId",training?id():route.optString("qrId"));put(run,"name",training?"EXERCICE FICTIF":route.optString("name"));put(run,"training",training);put(run,"start",now());put(run,"end","");put(run,"points",pts);put(run,"checks",new JSONArray());
        array(s,"rounds").put(run);if(save(s))round(run.optString("id"));
    }
    private void round(String key){
        JSONObject s=read();if(s==null)return;JSONObject run=find(array(s,"rounds"),key);if(run==null){open();return;}
        if(!run.optString("end").isEmpty()){report(key);return;}
        JSONArray points=array(run,"points"),checks=array(run,"checks");int cursor=checks.length();boolean training=run.optBoolean("training");
        LinearLayout a=page(training?"Ronde fictive — exercice":"Ronde en cours",this::open);label(a,run.optString("name")+" · Début : "+run.optString("start"),16);
        label(a,"Points traités : "+cursor+"/"+points.length()+" · "+RoundRules.percent(cursor,points.length())+" %",18);
        if(cursor>=points.length()){button(a,"Clôturer la ronde",()->finish(key,false));return;}
        JSONObject p=row(points,cursor);label(a,"Point "+(cursor+1)+" — "+p.optString("place"),21);label(a,"Contrôle : "+p.optString("check"),17);
        if(training){String[] scenes={"Un carton bloque partiellement une sortie.","La porte coupe-feu est maintenue ouverte par un obstacle.","Le voyant du bloc est normal dans cet exercice.","Un extincteur est inaccessible."};label(a,"Observation fictive : "+scenes[cursor],16);}
        final boolean[] qr={false};TextView qrStatus=text("Pointage manuel (déclaratif)",14);a.addView(qrStatus);
        EditText code=field(a,"Code QR du point (facultatif)","",150,false);
        Runnable validate=()->{qr[0]=RoundRules.matches(run.optString("qrId"),cursor,value(code));qrStatus.setText(qr[0]?"QR reconnu pour ce point":"QR non reconnu · pointage manuel uniquement");};
        code.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){validate.run();}public void afterTextChanged(android.text.Editable e){}});
        button(a,"Lire un QR depuis une image",()->{if(pendingQr!=null){toast("Sélection déjà en cours");return;}pendingQr=raw->{if(screen!=null&&screen.isShowing()){code.setText(raw);validate.run();}};try{host.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PICK_QR);}catch(Exception e){pendingQr=null;toast("Sélecteur indisponible");}});
        label(a,"Résultat du contrôle",15);Spinner result=spinner(a,RoundRules.RESULTS);result.setSelection(2);
        label(a,"Criticité déclarée (si anomalie)",15);Spinner severity=spinner(a,RoundRules.PRIORITIES);
        EditText note=field(a,"Observation / mesure / motif du non-contrôle","",600,true);
        button(a,"Enregistrer le point",()->{
            int res=result.getSelectedItemPosition();String detail=RoundRules.clean(value(note),600);if(!RoundRules.validResult(res,detail)){toast("Une observation est requise pour anomalie ou non-contrôle");return;}
            JSONObject fresh=read();if(fresh==null)return;JSONObject target=find(array(fresh,"rounds"),key);if(target==null||!target.optString("end").isEmpty()||array(target,"checks").length()!=cursor){toast("Ronde modifiée, rechargez");round(key);return;}
            JSONArray issues=array(fresh,"issues");if(res==1&&issues.length()>=MAX_ISSUES){toast("200 anomalies maximum : exportez puis supprimez une anomalie résolue");return;}
            JSONObject check=new JSONObject();put(check,"at",now());put(check,"result",RoundRules.RESULTS[res]);put(check,"note",detail);put(check,"method",qr[0]?"QR reconnu (déclaratif)":"Manuel (déclaratif)");
            if(res==1){JSONObject issue=new JSONObject();String issueId=id();put(issue,"id",issueId);put(issue,"roundId",key);put(issue,"place",p.optString("place"));put(issue,"check",p.optString("check"));put(issue,"description",detail);put(issue,"severity",RoundRules.PRIORITIES[severity.getSelectedItemPosition()]);put(issue,"status","Ouverte");put(issue,"created",now());put(issue,"training",training);put(issue,"events",new JSONArray());issues.put(issue);put(check,"issueId",issueId);}
            array(target,"checks").put(check);if(save(fresh))round(key);
        });
        button(a,"Clôturer en ronde incomplète",()->new AlertDialog.Builder(host).setTitle("Clôturer sans tous les contrôles ?").setMessage("Les points non visités seront indiqués comme non contrôlés dans le rapport.").setNegativeButton("Annuler",null).setPositiveButton("Clôturer",(d,w)->finish(key,true)).show());
    }
    private void finish(String key,boolean incomplete){
        JSONObject s=read();if(s==null)return;JSONObject run=find(array(s,"rounds"),key);if(run==null||!run.optString("end").isEmpty())return;
        if(!incomplete&&array(run,"checks").length()!=array(run,"points").length())return;
        put(run,"end",now());if(save(s))report(key);
    }
    private String reportText(JSONObject run){
        StringBuilder b=new StringBuilder(run.optBoolean("training")?"RAPPORT DE RONDE FICTIVE\n":"RAPPORT PERSONNEL DE RONDE (non officiel)\n");
        b.append(run.optString("name")).append("\nDébut : ").append(run.optString("start")).append("\nFin : ").append(run.optString("end")).append("\n");
        JSONArray p=array(run,"points"),c=array(run,"checks");int done=0,ok=0,bad=0;
        for(int i=0;i<p.length();i++){JSONObject point=row(p,i),check=c.optJSONObject(i);b.append("\n").append(i+1).append(". ").append(point.optString("place")).append(" · ").append(point.optString("check")).append("\n");
            if(check==null){b.append("Non contrôlé — point non visité\n");continue;}
            String result=check.optString("result");if(!"Non contrôlé".equals(result))done++;if("Conforme".equals(result))ok++;if("Anomalie".equals(result))bad++;
            b.append(check.optString("at")).append(" · ").append(result).append(" · ").append(check.optString("method")).append("\n").append(check.optString("note")).append("\n");
            if(check.has("issueId"))b.append("Référence anomalie : ").append(check.optString("issueId")).append("\n");
        }
        if(run.optBoolean("training")){
            String[] expected={"Anomalie","Anomalie","Conforme","Anomalie"};int score=0;b.append("\nCorrection pédagogique :\n");
            for(int i=0;i<expected.length;i++){JSONObject chosen=c.optJSONObject(i);boolean good=chosen!=null&&expected[i].equals(chosen.optString("result"));if(good)score++;b.append("Point ").append(i+1).append(" : attendu ").append(expected[i]).append(good?" · correct":" · à revoir").append("\n");}
            b.append("Score indicatif : ").append(score).append("/4 · ").append(score*5).append("/20\n");
        }
        b.append("\nContrôlés : ").append(done).append("/").append(p.length()).append(" · Conformes : ").append(ok).append(" · Anomalies : ").append(bad).append(" · Non contrôlés : ").append(p.length()-done).append("\n").append(RoundRules.NOTICE);
        return b.toString();
    }
    private void report(String key){
        JSONObject s=read();if(s==null)return;JSONObject run=find(array(s,"rounds"),key);if(run==null)return;
        LinearLayout a=page("Rapport de ronde",this::history);String body=reportText(run);TextView t=text(body,15);t.setTextIsSelectable(true);a.addView(t);
        button(a,"Créer une note / exporter PDF",()->{close();host.roundNote("Ronde — "+run.optString("name"),run.optBoolean("training")?"Formation":"Ronde",body);});
        button(a,"Retour accueil Rondes Pro",this::open);
    }
    private void history(){
        LinearLayout a=page("Historique des rondes",this::open);JSONObject s=read();if(s==null)return;JSONArray list=array(s,"rounds");
        if(list.length()==0)label(a,"Aucune ronde enregistrée",15);
        for(int i=list.length()-1;i>=0;i--){JSONObject run=row(list,i);String key=run.optString("id");label(a,run.optString("name")+" · "+run.optString("start")+" · "+(run.optString("end").isEmpty()?"En cours":"Clôturée"),16);
            button(a,run.optString("end").isEmpty()?"Reprendre":"Consulter le rapport",()->round(key));
            if(!run.optString("end").isEmpty())button(a,"Supprimer cette ronde",()->new AlertDialog.Builder(host).setTitle("Supprimer définitivement ce rapport ?").setMessage("Exportez une note avant suppression. Les anomalies restent conservées.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{JSONObject fresh=read();if(fresh==null)return;JSONArray rounds=array(fresh,"rounds");for(int j=0;j<rounds.length();j++)if(key.equals(row(rounds,j).optString("id"))){rounds.remove(j);break;}if(save(fresh))history();}).show());
        }
    }
    private void issues(){
        LinearLayout a=page("Anomalies et suivi",this::open);JSONObject s=read();if(s==null)return;JSONArray list=array(s,"issues");
        Spinner filter=spinner(a,new String[]{"Non résolues","Toutes","Résolues","Exercices fictifs"});LinearLayout entries=column();a.addView(entries);
        Runnable refresh=()->{entries.removeAllViews();int count=0,mode=filter.getSelectedItemPosition();for(int i=list.length()-1;i>=0;i--){JSONObject x=row(list,i);boolean resolved="Résolue".equals(x.optString("status")),training=x.optBoolean("training");if(mode==0&&(resolved||training)||mode==1&&training||mode==2&&(!resolved||training)||mode==3&&!training)continue;
            count++;String key=x.optString("id");button(entries,x.optString("severity")+" · "+x.optString("status")+" — "+x.optString("place"),()->issue(key));}
            if(count==0)label(entries,"Aucune anomalie correspondante",15);};
        filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> parent,View v,int pos,long id){refresh.run();}public void onNothingSelected(AdapterView<?> parent){}});refresh.run();
    }
    private void issue(String key){
        JSONObject s=read();if(s==null)return;JSONObject x=find(array(s,"issues"),key);if(x==null){issues();return;}
        LinearLayout a=page(x.optBoolean("training")?"Anomalie fictive":"Suivi d’anomalie",this::issues);
        StringBuilder b=new StringBuilder(x.optString("place")+" · "+x.optString("check")+"\nRéférence : "+key+"\n"+x.optString("created")+" · "+x.optString("severity")+" · "+x.optString("status")+"\n"+x.optString("description")+"\n");
        JSONArray events=array(x,"events");for(int i=0;i<events.length();i++)b.append("\n").append(events.optString(i));label(a,b.toString(),16);
        Spinner next=spinner(a,RoundRules.STATES);next.setSelection(Arrays.asList(RoundRules.STATES).indexOf(x.optString("status")));
        EditText update=field(a,"Action / transmission / justification du changement","",600,true);
        button(a,"Enregistrer le suivi",()->{String to=RoundRules.STATES[next.getSelectedItemPosition()];if(!RoundRules.validTransition(x.optString("status"),to,value(update))){toast("Choisissez un nouvel état et indiquez une justification");return;}
            JSONObject fresh=read();if(fresh==null)return;JSONObject target=find(array(fresh,"issues"),key);if(target==null||!target.optString("status").equals(x.optString("status")))return;
            JSONArray log=array(target,"events");if(log.length()>=50){toast("Historique limité à 50 changements");return;}log.put(now()+" · "+target.optString("status")+" → "+to+" · "+RoundRules.clean(value(update),600));put(target,"status",to);if(save(fresh))issue(key);
        });
        button(a,"Créer une note liée / joindre une photo",()->{close();host.roundNote("Anomalie — "+x.optString("place"),x.optBoolean("training")?"Formation":"Anomalie",b.toString());});
        if("Résolue".equals(x.optString("status")))button(a,"Supprimer l’anomalie résolue",()->new AlertDialog.Builder(host).setTitle("Supprimer définitivement ?").setMessage("Exportez d’abord une note. Le rapport de ronde conserve son constat initial.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{JSONObject fresh=read();if(fresh==null)return;JSONArray list=array(fresh,"issues");for(int i=0;i<list.length();i++)if(key.equals(row(list,i).optString("id"))){list.remove(i);break;}if(save(fresh))issues();}).show());
    }
    void qrResult(int result,Intent data){
        java.util.function.Consumer<String> callback=pendingQr;pendingQr=null;Dialog origin=screen;
        if(callback==null||result!=Activity.RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        new Thread(()->{
            String decoded=null;Bitmap bm=null;
            try{
                BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(InputStream in=host.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
                if(o.outWidth<=0||o.outHeight<=0||o.outWidth>50000||o.outHeight>50000)throw new IOException("Image");
                int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>1600)sample*=2;
                o.inJustDecodeBounds=false;o.inSampleSize=sample;try(InputStream in=host.getContentResolver().openInputStream(uri)){bm=BitmapFactory.decodeStream(in,null,o);}
                if(bm==null||bm.getWidth()>2000||bm.getHeight()>2000)throw new IOException("Image");
                int w=bm.getWidth(),h=bm.getHeight();int[] pixels=new int[w*h];bm.getPixels(pixels,0,w,0,0,w,h);
                BinaryBitmap image=new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(w,h,pixels)));
                Result qr=new QRCodeReader().decode(image);if(qr.getText()!=null&&qr.getText().length()<=150)decoded=qr.getText();
            }catch(Exception|OutOfMemoryError e){/* no external calls or fallback */}
            finally{if(bm!=null)bm.recycle();}
            final String raw=decoded;host.runOnUiThread(()->{if(!host.roundAvailable()||screen!=origin||origin==null||!origin.isShowing())return;if(raw==null)toast("Aucun QR lisible dans cette image");else callback.accept(raw);});
        },"round-qr").start();
    }
}
