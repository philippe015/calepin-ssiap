package fr.philou.quartdenuit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintManager;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.OutputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public final class GameActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String HOME = "https://" + HOST + "/assets/gestion/index.html";
    private static final int OPEN = 10, SAVE = 11;
    WebView web;
    private ValueCallback<Uri[]> chooser;
    private byte[] pending;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        web.setBackgroundColor(0xff0a111c);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);
        settings.setMediaPlaybackRequiresUserGesture(true);
        WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri u=request.getUrl();
                if (allowed(u)) {
                    if (u.getPath().endsWith("/")) u=u.buildUpon().path(u.getPath()+"index.html").build();
                    WebResourceResponse response=loader.shouldInterceptRequest(u);
                    if(response!=null) return response;
                }
                return new WebResourceResponse("text/plain","utf-8",404,"Not found",java.util.Collections.emptyMap(),
                    new ByteArrayInputStream("Ressource hors ligne indisponible".getBytes(StandardCharsets.UTF_8)));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !allowed(request.getUrl());
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> result,FileChooserParams params) {
                if(chooser!=null)chooser.onReceiveValue(null);
                chooser=result;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                try {startActivityForResult(i,OPEN);} catch(Exception e) {chooser=null;result.onReceiveValue(null);toast("Impossible d’ouvrir les fichiers");}
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(),"QuartAndroid");
        web.loadUrl(HOME);
    }
    private static boolean allowed(Uri u) {
        return "https".equals(u.getScheme()) && HOST.equals(u.getHost()) &&
            u.getPath()!=null && u.getPath().startsWith("/assets/gestion/");
    }
    private void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
    private final class Bridge {
        @JavascriptInterface public void error(String msg) {runOnUiThread(()->toast(msg));}
        @JavascriptInterface public void printPage() {
            runOnUiThread(()->((PrintManager)getSystemService(PRINT_SERVICE)).print("Quart de nuit",
                web.createPrintDocumentAdapter("Quart-de-nuit"),null));
        }
        @JavascriptInterface public void save(String name,String mime,String data) {
            if(data==null||data.length()>34*1024*1024){error("Fichier trop volumineux");return;}
            final byte[] bytes;
            try {bytes=Base64.decode(data,Base64.DEFAULT);} catch(IllegalArgumentException ex){error("Fichier invalide");return;}
            if(bytes.length>24*1024*1024){error("Fichier trop volumineux");return;}
            final String filename=(name==null?"Quart-de-nuit":name.replaceAll("[^a-zA-Z0-9._-]","_"));
            final String type=mime!=null&&mime.startsWith("text/csv")?"text/csv":mime!=null&&mime.startsWith("video/mp4")?"video/mp4":"application/json";
            runOnUiThread(()->{
                if(pending!=null){toast("Un enregistrement est déjà en cours");return;}
                pending=bytes;
                Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type);
                i.putExtra(Intent.EXTRA_TITLE,filename);
                try {startActivityForResult(i,SAVE);} catch(Exception ex){pending=null;toast("Impossible d’enregistrer le fichier");}
            });
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==OPEN && chooser!=null){
            ValueCallback<Uri[]> cb=chooser;chooser=null;
            cb.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);
        }
        if(request==SAVE){
            byte[] bytes=pending;pending=null;
            if(result==RESULT_OK&&data!=null&&data.getData()!=null&&bytes!=null){
                Uri uri=data.getData();
                new Thread(()->{
                    try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                        if(out==null)throw new java.io.IOException("Fichier indisponible");
                        out.write(bytes);out.flush();
                        runOnUiThread(()->toast("Fichier enregistré"));
                    }catch(Exception e){runOnUiThread(()->toast("Échec de l’enregistrement"));}
                }).start();
            }
        }
    }
    private boolean backBusy;
    @Override public void onBackPressed(){
        if(backBusy)return;
        backBusy=true;
        web.evaluateJavascript("(()=>{window.QuartAutoPause?.();const d=[...document.querySelectorAll('dialog[open]')].pop();if(d){d.close();return true;}return false;})()",closed->{
            if(isFinishing()||isDestroyed()){backBusy=false;return;}
            if("true".equals(closed)){backBusy=false;return;}
            if(web.canGoBack()){web.goBack();backBusy=false;return;}
            AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Quitter Quart de nuit ?")
                .setMessage("Les mois enregistrés et les copies locales restent disponibles.")
                .setNegativeButton("Continuer",null).setPositiveButton("Quitter",(d,w)->finish()).create();
            dialog.setOnDismissListener(d->backBusy=false);dialog.show();
        });
    }
    @Override protected void onPause(){super.onPause();web.evaluateJavascript("window.QuartAutoPause?.()",null);web.onPause();web.pauseTimers();}
    @Override protected void onResume(){super.onResume();web.resumeTimers();web.onResume();}
    @Override protected void onDestroy(){if(chooser!=null)chooser.onReceiveValue(null);web.removeJavascriptInterface("QuartAndroid");web.destroy();super.onDestroy();}
}
