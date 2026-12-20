package cn.lanpage.vocab;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class MainActivity extends Activity {
 private WebView web;
 private FrameLayout frame;
 private TextToSpeech voice;
 private boolean ready,failed;
 private String pendingWord,backup;
 private ValueCallback<Uri[]> picker;
 private static final String HOME="https://appassets.androidplatform.net/index.html";
 private void message(String t){Toast.makeText(this,t,Toast.LENGTH_SHORT).show();}
 private boolean wasTyping,night;
 private int topInset;
 private void immersive(){
  if(Build.VERSION.SDK_INT>=30){
   WindowInsetsController ctl=getWindow().getInsetsController();
   if(ctl!=null){
    ctl.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    ctl.hide(WindowInsets.Type.systemBars());
   }
  }else{
   int flags=View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN|
     View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|
     View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
   if(!night)flags|=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
   getWindow().getDecorView().setSystemUiVisibility(flags);
  }
 }
 @Override public void onWindowFocusChanged(boolean focus){
  super.onWindowFocusChanged(focus);
  if(focus)immersive();
 }
 private void safeHeader(){
  int dp=(int)Math.ceil(topInset/getResources().getDisplayMetrics().density);
  web.evaluateJavascript("if(document.body)document.body.style.paddingTop='"+dp+"px'",null);
 }
 private void bars(boolean dark){
  night=dark;
  int c=Color.parseColor(dark?"#0b1020":"#eaf0fc");
  frame.setBackgroundColor(c);
  getWindow().setStatusBarColor(c);getWindow().setNavigationBarColor(c);
  if(Build.VERSION.SDK_INT>=30){
   WindowInsetsController ctl=getWindow().getInsetsController();
   int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
   if(ctl!=null)ctl.setSystemBarsAppearance(dark?0:flags,flags);
  }else immersive();
 }
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  frame=new FrameLayout(this);web=new WebView(this);frame.addView(web,new FrameLayout.LayoutParams(-1,-1));setContentView(frame);bars(false);
  if(Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   WindowManager.LayoutParams layout=getWindow().getAttributes();
   layout.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
   getWindow().setAttributes(layout);
   frame.setOnApplyWindowInsetsListener((v,insets)->{
    android.graphics.Insets p=insets.getInsets(WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(p.left,0,p.right,p.bottom);
    if(topInset!=p.top){topInset=p.top;safeHeader();}
    boolean typing=insets.isVisible(WindowInsets.Type.ime());
    if(wasTyping&&!typing)v.post(()->{if(hasWindowFocus()&&!wasTyping)immersive();});
    wasTyping=typing;
    return WindowInsets.CONSUMED;
   });
   frame.requestApplyInsets();
  }
  immersive();
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);
  settings.setAllowContentAccess(false);settings.setBlockNetworkLoads(true);settings.setTextZoom(100);
  web.setWebViewClient(new WebViewClient(){
   @Override public void onPageFinished(WebView view,String url){safeHeader();immersive();}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){
    if(picker!=null)picker.onReceiveValue(null);
    picker=cb;
    try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),1);}
    catch(ActivityNotFoundException e){cb.onReceiveValue(null);picker=null;message("未找到文件选择器");}return true;
   }
  });
  web.addJavascriptInterface(new NativeActions(),"VocabApp");
  voice=new TextToSpeech(getApplicationContext(),status->runOnUiThread(()->{
   if(isDestroyed()||voice==null)return;
   ready=status==TextToSpeech.SUCCESS&&voice.setLanguage(Locale.US)>=0;
   failed=!ready;if(ready)voice.setSpeechRate(0.9f);
   if(pendingWord!=null){String word=pendingWord;pendingWord=null;say(word);}
  }));
  try{
   String html=asset("index.html");
   String hooks=asset("android.js");
   int pos=html.lastIndexOf("</script>");
   web.loadDataWithBaseURL(HOME,html.substring(0,pos)+"\n"+hooks+"\n"+html.substring(pos),"text/html","UTF-8",null);
  }catch(IOException e){message("无法打开本地词表");finish();}
 }
 private String asset(String f)throws IOException{
  try(InputStream in=getAssets().open(f);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);return out.toString("UTF-8");
  }
 }
 private void say(String w){
  if(failed){message("请在系统文字转语音设置中安装英语语音包");return;}
  if(!ready){pendingWord=w;return;}
  if(voice.speak(w,TextToSpeech.QUEUE_FLUSH,null,"word")==TextToSpeech.ERROR)message("无法朗读，请检查英语语音包");
 }
 public final class NativeActions {
  @JavascriptInterface public void speak(String w){if(w!=null&&w.length()<180)runOnUiThread(()->say(w));}
  @JavascriptInterface public void appearance(boolean dark){runOnUiThread(()->bars(dark));}
  @JavascriptInterface public void tap(){
   runOnUiThread(()->{
    if(!isDestroyed()&&web.hasWindowFocus()){
     web.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }
   });
  }
  private long lastTick;
  @JavascriptInterface public void tick(){
   runOnUiThread(()->{
    long now=SystemClock.uptimeMillis();
    if(now-lastTick>=38){web.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);lastTick=now;}
   });
  }
  @JavascriptInterface public void template(String text){
   if(text!=null&&text.length()<2048)writeDocument("\uFEFF"+text,"text/plain","单词导入模板.txt");
  }
  @JavascriptInterface public void exportData(String data,String date){
   if(data==null||data.length()>10000000||!date.matches("[0-9-]{17}"))return;
   writeDocument(data,"application/json","背诵记录-"+date+".json");
  }
  private void writeDocument(String data,String mime,String title){
   runOnUiThread(()->{
    backup=data;
    Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,title);
    try{startActivityForResult(i,2);}catch(ActivityNotFoundException e){backup=null;message("未找到文件选择器");}
   });
  }
 }
 @Override protected void onActivityResult(int id,int result,Intent data){
  super.onActivityResult(id,result,data);
  Uri uri=result==RESULT_OK&&data!=null?data.getData():null;
  if(uri!=null&&!"content".equals(uri.getScheme()))uri=null;
  if(id==1&&picker!=null){picker.onReceiveValue(uri==null?null:new Uri[]{uri});picker=null;}
  if(id==2){
   final String payload=backup;backup=null;
   if(uri==null)return;
   if(payload==null){message("请重新导出备份");return;}
   final Uri dest=uri;
   new Thread(()->{
    try(OutputStream os=getContentResolver().openOutputStream(dest,"wt")){
     if(os==null)throw new IOException();os.write(payload.getBytes(StandardCharsets.UTF_8));os.flush();
    }catch(Exception ex){runOnUiThread(()->message("保存失败，请重新选择位置"));return;}
    runOnUiThread(()->message("文件已保存"));
   }).start();
  }
 }
 @Override public void onBackPressed(){
  web.evaluateJavascript("(function(){if(typeof view==='undefined')return false;if(document.querySelector('dialog[open]')){document.querySelector('dialog[open]').close();return true}if(view!=='learn'||quiz){go('learn');return true}return false})()",r->{if(!"true".equals(r))moveTaskToBack(true);});
 }
 @Override protected void onPause(){pendingWord=null;if(voice!=null)voice.stop();super.onPause();}
 @Override protected void onDestroy(){if(voice!=null)voice.shutdown();if(picker!=null)picker.onReceiveValue(null);frame.removeView(web);web.destroy();super.onDestroy();}
}
