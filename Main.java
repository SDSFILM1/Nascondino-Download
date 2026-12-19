package it.sdsfilm.nascondino;
import android.app.*;
import android.os.*;
import android.widget.*;
import android.view.*;
import android.net.Uri;
import android.webkit.*;
import android.content.pm.PackageManager;
import android.Manifest;
public class Main extends Activity {
 WebView w; String host; GeolocationPermissions.Callback permission; String site;
 static final String BASE="https://sdsfilm1.github.io/Nascondino-Download/";
 public void onCreate(Bundle b){
   super.onCreate(b);
   host="https://sdsfilm1.github.io";
   open();
   new Thread(()->{
     try{
       java.net.HttpURLConnection connection=(java.net.HttpURLConnection)new java.net.URL(BASE+"endpoint.json?t="+System.currentTimeMillis()).openConnection();
       connection.setInstanceFollowRedirects(false);
       connection.setConnectTimeout(6000);connection.setReadTimeout(6000);
       try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(connection.getInputStream(),"UTF-8"))){
         String value=new org.json.JSONObject(in.readLine()).getString("origin");
         if(!value.matches("https://[a-z0-9-]+[.]onrender[.]com"))return;
         runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()){host=value;w.evaluateJavascript("document.getElementById('extra').hidden",v->w.loadUrl(host+("false".equals(v)?"/#registrati":"/")));}});
       }finally{connection.disconnect();}
     }catch(Exception ignored){}
   }).start();
 }
 boolean trusted(String s){return s.equals(host)||s.startsWith(host+"/");}
 void open(){
 w=new WebView(this);w.setBackgroundColor(0xff0b0a0c);w.setKeepScreenOn(true);setContentView(w);w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setAllowFileAccess(false);w.getSettings().setAllowContentAccess(false);w.getSettings().setGeolocationEnabled(true);
 w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String s=r.getUrl().toString();return !trusted(s)&&!s.equals("file:///android_asset/policy.html");}});
 w.setWebChromeClient(new WebChromeClient(){public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){
 if(!trusted(origin)){cb.invoke(origin,false,false);return;}
 new AlertDialog.Builder(Main.this).setTitle("Posizione precisa").setMessage("Consentire a "+origin+" di leggere il GPS per questa sessione?").setNegativeButton("No",(d,i)->cb.invoke(origin,false,false)).setPositiveButton("Consenti",(d,i)->{
 permission=cb;site=origin;requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},5);}).show();
 }});
 w.loadUrl("file:///android_asset/game.html");
 }
 public void onRequestPermissionsResult(int n,String[] p,int[] g){super.onRequestPermissionsResult(n,p,g);if(n==5&&permission!=null){permission.invoke(site,checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED,false);permission=null;}}
 public void onBackPressed(){if(w==null){super.onBackPressed();return;}if(w.canGoBack()&&w.getUrl()!=null&&w.getUrl().contains("policy.html")){w.goBack();return;}super.onBackPressed();}
}