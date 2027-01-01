package com.evrostar.assistant;
import android.app.*;import android.content.*;import android.os.*;import android.speech.*;import java.util.*;
public class WakeWordService extends Service {
 public static final String ACTION_START="com.evrostar.assistant.WAKE_START", ACTION_STOP="com.evrostar.assistant.WAKE_STOP";
 private static final String CHANNEL="evrostar_wake"; private SpeechRecognizer sr;
 private final Handler handler=new Handler(Looper.getMainLooper()); private boolean active=false,starting=false; private long lastWake=0;
 @Override public void onCreate(){super.onCreate();if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"EVROSTAR — бедоркунӣ",NotificationManager.IMPORTANCE_LOW);getSystemService(NotificationManager.class).createNotificationChannel(c);}}
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(i!=null&&ACTION_STOP.equals(i.getAction())){stopWake();return START_NOT_STICKY;}
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
  Intent open=new Intent(this,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  startForeground(7301,b.setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("EVROSTAR гӯш мекунад").setContentText("Бигӯед: Эй EVROSTAR").setContentIntent(pi).setOngoing(true).build());
  active=true;listen();return START_NOT_STICKY;
 }
 private void createRecognizer(){
  sr=SpeechRecognizer.createSpeechRecognizer(this);
  sr.setRecognitionListener(new RecognitionListener(){
   public void onReadyForSpeech(Bundle b){starting=false;} public void onBeginningOfSpeech(){} public void onRmsChanged(float r){} public void onBufferReceived(byte[]b){} public void onEndOfSpeech(){starting=false;}
   public void onError(int e){starting=false;if(active)handler.postDelayed(WakeWordService.this::listen,e==SpeechRecognizer.ERROR_RECOGNIZER_BUSY?1400:700);}
   public void onResults(Bundle b){starting=false;ArrayList<String>a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null)for(String p:a)if(check(p))return;if(active)handler.postDelayed(WakeWordService.this::listen,450);}
   public void onPartialResults(Bundle b){ArrayList<String>a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null)for(String p:a)if(check(p))return;}
   public void onEvent(int e,Bundle b){}
  });
 }
 private void listen(){
  if(!active||starting)return;if(!SpeechRecognizer.isRecognitionAvailable(this)){stopWake();return;}
  try{if(sr==null)createRecognizer();Intent r=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
   r.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);r.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ru-RU");
   r.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"ru-RU");r.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,3);
   r.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);starting=true;sr.startListening(r);
  }catch(Exception e){starting=false;handler.postDelayed(this::listen,1200);}
 }
 private boolean check(String phrase){
  if(phrase==null||!active)return false;String n=phrase.toLowerCase(Locale.ROOT).replace('ё','е').replaceAll("[^\\p{L}\\p{N}]+"," ").trim();
  String[] keys={"эй евростар","эй евро стар","эй евра стар","hey evrostar","hey eurostar","эй evro star","евростар","евро стар","evrostar","eurostar"};
  for(String k:keys){int p=n.indexOf(k);if(p>=0){long now=System.currentTimeMillis();if(now-lastWake<2500)return true;lastWake=now;
   String rest=n.substring(Math.min(n.length(),p+k.length())).trim();Intent x=new Intent(this,MainActivity.class);x.setAction(MainActivity.ACTION_WAKE_WORD);
   x.putExtra(MainActivity.EXTRA_WAKE_COMMAND,rest);x.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);startActivity(x);stopWake();return true;}}
  return false;
 }
 private void stopWake(){active=false;starting=false;handler.removeCallbacksAndMessages(null);if(sr!=null){try{sr.cancel();sr.destroy();}catch(Exception ignored){}sr=null;}stopForeground(true);stopSelf();}
 @Override public void onDestroy(){active=false;handler.removeCallbacksAndMessages(null);if(sr!=null){try{sr.destroy();}catch(Exception ignored){}sr=null;}super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}