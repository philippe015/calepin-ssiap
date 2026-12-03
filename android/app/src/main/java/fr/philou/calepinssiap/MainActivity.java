package fr.philou.calepinssiap;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintManager;
import android.speech.RecognizerIntent;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.view.WindowInsets;
import android.webkit.WebResourceError;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ConsoleMessage;
import android.os.Handler;
import android.os.Looper;
import android.app.AlertDialog;
import android.util.Log;
import androidx.webkit.WebViewAssetLoader;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MainActivity extends Activity {
    private static final String ORIGIN = "https://calepin.local/";
    private static final int PICK = 10, EXPORT = 11, SPEECH = 12;
    private static final int MAX_EXPORT = 24 * 1024 * 1024;
    private WebView web, printWeb;
    private final Handler startupHandler = new Handler(Looper.getMainLooper());
    private boolean ready, startupErrorShown;
    private static final String TAG = "CalepinStartup";
    private ValueCallback<Uri[]> picker;
    private String pendingExport;
    private String speechNote;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try {web = new WebView(this);} catch (RuntimeException e) {
            showStartupError("Le composant Android WebView est indisponible. Mettez-le à jour avec Google Play.");return;
        }
        web.setBackgroundColor(Color.WHITE);
        if (android.os.Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        if (android.os.Build.VERSION.SDK_INT >= 30) web.setOnApplyWindowInsetsListener((v, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(web);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBlockNetworkLoads(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .setDomain("calepin.local")
                .addPathHandler("/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        web.addJavascriptInterface(new Bridge(), "CalepinAndroid");
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon) {
                Log.i(TAG,"CALEPIN_PAGE_STARTED "+url);
            }
            @Override public void onPageFinished(WebView v,String url) {
                Log.i(TAG,"CALEPIN_PAGE_FINISHED "+url);
                probeStartup();
            }
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest req,WebResourceResponse error) {
                if(req.isForMainFrame())showStartupError("HTTP local : "+error.getStatusCode());
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError error) {
                if(req.isForMainFrame()) showStartupError("Chargement local impossible ("+error.getErrorCode()+").");
            }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail detail){
                if(web==v){web=null;if(v.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)v.getParent()).removeView(v);v.destroy();showStartupError("Le moteur WebView s’est arrêté.");}return true;
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) { return true; }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req) {
                String url = req.getUrl().toString();
                if(url.startsWith("data:image/"))return null;
                if ("GET".equals(req.getMethod()) && ((ORIGIN+"index.html").equals(url) || (ORIGIN+"calepin.css").equals(url) || (ORIGIN+"native.js").equals(url))) {
                    WebResourceResponse response=loader.shouldInterceptRequest(req.getUrl());
                    if(response!=null)return response;
                }
                // Never fall back to remote networking, even with INTERNET permission.
                return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",null,new ByteArrayInputStream(new byte[0]));
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(ConsoleMessage message){
                if(!ready && message.messageLevel()==ConsoleMessage.MessageLevel.ERROR) Log.w(TAG,"CALEPIN_JS_ERROR ligne "+message.lineNumber()+": "+message.message());
                return true;
            }
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if(picker!=null)picker.onReceiveValue(null);
                picker=callback;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE);
                String[] types=params.getAcceptTypes();
                String type=types.length>0&&types[0]!=null?types[0]:"";
                i.setType(type.startsWith("image/")?"image/*":"*/*");
                try {startActivityForResult(i,PICK);} catch(Exception e){picker.onReceiveValue(null);picker=null;toast("Sélecteur de fichiers indisponible");}
                return true;
            }
        });
        web.loadUrl(ORIGIN+"index.html");
        startupHandler.postDelayed(()->{if(!ready&&!isFinishing())probeStartup();},5000);
        startupHandler.postDelayed(()->{if(!ready&&!isFinishing())showStartupError("L’interface n’a pas confirmé son démarrage. Vérifiez Android System WebView.");},45000);
    }
    private void probeStartup(){
        if(ready||web==null||isFinishing())return;
        web.evaluateJavascript("(function(){return JSON.stringify({state:document.readyState,init:window.calepinInitialized===true,bridge:typeof window.CalepinAndroid,receive:typeof window.receiveNativeSpeech});})()",result->{
            Log.i(TAG,"CALEPIN_PROBE "+result);
            if(result!=null&&result.contains("\\\"init\\\":true")&&result.contains("\\\"receive\\\":\\\"function\\\""))markReady();
        });
    }
    private void markReady(){
        if(ready)return;
        ready=true;startupHandler.removeCallbacksAndMessages(null);Log.i(TAG,"CALEPIN_READY");
    }
    private void showStartupError(String message){
        if(startupErrorShown||isFinishing()||isDestroyed())return;
        startupErrorShown=true;
        Log.e(TAG,"CALEPIN_STARTUP_ERROR: "+message);
        new AlertDialog.Builder(this).setTitle("Calepin SSIAP – diagnostic")
            .setMessage(message+"\n\nVersion 0.2.1. Vos données ne seront pas effacées.")
            .setPositiveButton("Réessayer",(d,w)->recreate()).setNegativeButton("Fermer",(d,w)->finish()).show();
    }
    private void toast(String message){Toast.makeText(this,message,Toast.LENGTH_LONG).show();}
    public final class Bridge {
        @JavascriptInterface public void ready(){runOnUiThread(()->markReady());}
        @JavascriptInterface public void exportJson(String name,String data){
            runOnUiThread(()->{
                if(pendingExport!=null){toast("Un export est déjà ouvert");return;}
                if(data==null||data.length()>MAX_EXPORT){toast("Export trop volumineux");return;}
                pendingExport=data;
                Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json");
                i.putExtra(Intent.EXTRA_TITLE,name!=null&&name.matches("[A-Za-z0-9._-]{1,120}")?name:"calepin.json");
                try {startActivityForResult(i,EXPORT);}catch(Exception e){pendingExport=null;toast("Export indisponible");}
            });
        }
        @JavascriptInterface public void printNote(String html){
            runOnUiThread(()->{
                if(html==null||html.length()>MAX_EXPORT){toast("Rapport trop volumineux");return;}
                if(printWeb!=null){toast("Une impression est déjà ouverte");return;}
                WebView report=new WebView(MainActivity.this);
                printWeb=report;
                report.getSettings().setJavaScriptEnabled(false);
                report.getSettings().setAllowFileAccess(false);
                report.getSettings().setAllowContentAccess(false);
                report.setWebViewClient(new WebViewClient(){
                    private boolean started=false;
                    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
                    @Override public void onPageFinished(WebView v,String url){
                        if(started)return;started=true;
                        try{
                            PrintManager manager=(PrintManager)getSystemService(PRINT_SERVICE);
                            android.print.PrintDocumentAdapter delegate=v.createPrintDocumentAdapter("Calepin SSIAP");
                            android.print.PrintDocumentAdapter adapter=new android.print.PrintDocumentAdapter(){
                                @Override public void onStart(){delegate.onStart();}
                                @Override public void onLayout(android.print.PrintAttributes oldA,android.print.PrintAttributes newA,android.os.CancellationSignal c,LayoutResultCallback cb,Bundle extras){delegate.onLayout(oldA,newA,c,cb,extras);}
                                @Override public void onWrite(android.print.PageRange[] p,android.os.ParcelFileDescriptor fd,android.os.CancellationSignal c,WriteResultCallback cb){delegate.onWrite(p,fd,c,cb);}
                                @Override public void onFinish(){delegate.onFinish();if(printWeb==report){printWeb=null;report.destroy();}}
                            };
                            manager.print("Calepin SSIAP",adapter,null);
                        }catch(Exception e){printWeb=null;report.destroy();toast("Impression indisponible");}
                    }
                });
                report.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
            });
        }
        @JavascriptInterface public void dictate(String noteId){
            runOnUiThread(()->{
                if(speechNote!=null)return;
                Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fr-FR");
                i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
                speechNote=noteId;
                try{startActivityForResult(i,SPEECH);}catch(Exception e){speechNote=null;toast("Reconnaissance vocale indisponible");}
            });
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==PICK){
            if(picker!=null){picker.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);picker=null;}
        }else if(request==EXPORT){
            String payload=pendingExport;pendingExport=null;
            if(result==RESULT_OK&&data!=null&&data.getData()!=null&&payload!=null){
                Uri uri=data.getData();
                io.execute(()->{
                    try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                        if(out==null)throw new IllegalStateException();
                        out.write(payload.getBytes(StandardCharsets.UTF_8));out.flush();
                        runOnUiThread(()->toast("Fichier JSON enregistré"));
                    }catch(Exception e){runOnUiThread(()->toast("Échec de l’enregistrement"));}
                });
            } else if(result==RESULT_OK)toast("Export interrompu : recommencez");
        }else if(request==SPEECH){
            String note=speechNote;speechNote=null;
            if(result==RESULT_OK&&data!=null&&note!=null){
                ArrayList<String> words=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if(web!=null&&words!=null&&!words.isEmpty())web.evaluateJavascript("window.receiveNativeSpeech("+JSONObject.quote(note)+","+JSONObject.quote(words.get(0))+")",null);
            }
        }
    }
    @Override protected void onPause(){if(web!=null)web.evaluateJavascript("flush()",null);super.onPause();}
    @Override protected void onDestroy(){
        startupHandler.removeCallbacksAndMessages(null);
        if(picker!=null){picker.onReceiveValue(null);picker=null;}
        if(web!=null){web.removeJavascriptInterface("CalepinAndroid");web.destroy();}
        io.shutdown();
        super.onDestroy();
    }
}
