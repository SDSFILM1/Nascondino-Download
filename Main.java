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
 public void onCreate(Bundle b){super.onCreate(b);menu();}
 void menu(){
 ScrollView sv=new ScrollView(this);
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(42,72,42,60);sv.addView(l);sv.setBackgroundColor(0xff100c10);
 ImageView icon=new ImageView(this);icon.setImageResource(getApplicationInfo().icon);l.addView(icon,-1,440);
 TextView title=new TextView(this);title.setText("NASCONDINO 2.0");title.setTextSize(32);title.setGravity(17);title.setTextColor(0xffff3649);l.addView(title);
 TextView info=new TextView(this);info.setText("Beta privata  /  Android\n\nUsa solo il server HTTPS comunicato dal tuo organizzatore. Chi gestisce il server riceve i dati della partita. Per un minore deve iscriverlo il genitore.\n");info.setTextSize(17);l.addView(info);
 EditText url=new EditText(this);url.setHint("https://server del gruppo");url.setSingleLine();url.setText(getPreferences(0).getString("server",""));l.addView(url);
 for(String label:new String[]{"Registrati","Accedi","Come si gioca"}){
 Button btn=new Button(this);btn.setText(label);l.addView(btn);
 btn.setOnClickListener(v->{
 if(label.equals("Come si gioca")){new AlertDialog.Builder(this).setTitle("Tieni gli occhi aperti").setMessage("Entra con il codice della lobby. Controlla chi partecipa e attiva il GPS. L’assassino vede i fuggitivi a intervalli. Confermate entrambi le catture a voce, senza contatto fisico. Hai dieci secondi per rientrare, solo se è sicuro. Evita strade, pericoli e proprietà private. Tieni lo schermo acceso e fermati per guardarlo.").setPositiveButton("Chiudi",null).show();return;}
 Uri u=Uri.parse(url.getText().toString().trim());
 if(!"https".equals(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||!android.util.Patterns.DOMAIN_NAME.matcher(u.getHost()).matches()||u.getPort()!=-1){url.setError("Inserisci il dominio HTTPS senza porta");return;}
 host="https://"+u.getHost().toLowerCase(java.util.Locale.ROOT);
 getPreferences(0).edit().putString("server",host).apply();
 open(label.equals("Registrati"));});
 }
 setContentView(sv);
 }
 boolean trusted(String s){return s.equals(host)||s.startsWith(host+"/");}
 void open(boolean signup){
 w=new WebView(this);setContentView(w);w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setAllowFileAccess(false);w.getSettings().setAllowContentAccess(false);w.getSettings().setGeolocationEnabled(true);
 w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !trusted(r.getUrl().toString());}});
 w.setWebChromeClient(new WebChromeClient(){public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){
 if(!trusted(origin)){cb.invoke(origin,false,false);return;}
 new AlertDialog.Builder(Main.this).setTitle("Posizione precisa").setMessage("Consentire a "+origin+" di leggere il GPS per questa sessione?").setNegativeButton("No",(d,i)->cb.invoke(origin,false,false)).setPositiveButton("Consenti",(d,i)->{
 permission=cb;site=origin;requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},5);}).show();
 }});
 w.loadUrl(host+(signup?"/#registrati":"/"));
 }
 public void onRequestPermissionsResult(int n,String[] p,int[] g){super.onRequestPermissionsResult(n,p,g);if(n==5&&permission!=null){permission.invoke(site,checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED,false);permission=null;}}
 public void onBackPressed(){if(w==null){super.onBackPressed();return;}if(w.canGoBack()){w.goBack();return;}WebView old=w;w=null;menu();old.destroy();}
}