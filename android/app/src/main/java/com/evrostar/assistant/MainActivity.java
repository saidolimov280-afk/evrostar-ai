package com.evrostar.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    public static final String ACTION_TRANSLATE_SCREEN = "com.evrostar.assistant.TRANSLATE_SCREEN";
    public static final String EXTRA_SCREEN_TEXT = "screen_text";
    public static final String ACTION_WAKE_WORD = "com.evrostar.assistant.WAKE_WORD";
    public static final String EXTRA_WAKE_COMMAND = "wake_command";
    private static final int AUDIO_REQUEST = 41;
    private WebView web;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private boolean handsFree = false;
    private boolean speaking = false;
    private boolean recognizerReady = false;
    private String speechLanguage = "ru-RU";
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        tts = new TextToSpeech(this, result -> {
            if (result != TextToSpeech.ERROR) {
                tts.setLanguage(new Locale("ru", "RU"));
                tts.setSpeechRate(0.92f);
                tts.setPitch(0.82f);
                tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                    @Override public void onStart(String id) { speaking = true; }
                    @Override public void onDone(String id) {
                        speaking = false;
                        if (handsFree) handler.postDelayed(() -> startRecognition(), 500);
                    }
                    @Override public void onError(String id) {
                        speaking = false;
                        if (handsFree) handler.postDelayed(() -> startRecognition(), 700);
                    }
                });
            }
        });
        web = new WebView(this);
        web.setBackgroundColor(0xFF07111F);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new PhoneActions(), "EVROSTAR");
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> {
                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) request.grant(request.getResources());
                    else { request.deny(); requestAudioPermission(); }
                });
            }
        });
        setContentView(web);
        web.loadUrl("https://saidolimov280-afk.github.io/evrostar-ai/");
        handleScreenIntent(getIntent());
        handleWakeIntent(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) { super.onNewIntent(intent); setIntent(intent); handleScreenIntent(intent); handleWakeIntent(intent); }
    private void handleWakeIntent(Intent intent) {
        if (intent == null || !ACTION_WAKE_WORD.equals(intent.getAction())) return;
        String command = intent.getStringExtra(EXTRA_WAKE_COMMAND);
        handsFree = true;
        ensureRecognizer();
        if (command != null && !command.trim().isEmpty()) {
            web.postDelayed(() -> web.evaluateJavascript("window.handleNativeSpeech && window.handleNativeSpeech(" + org.json.JSONObject.quote(command) + ")", null), 1200);
        } else {
            web.postDelayed(() -> {
                setStatus("EVROSTAR фаъол аст. Гӯш мекунам…");
                web.evaluateJavascript("window.EVROSTAR && window.EVROSTAR.speak('Ман фаъолам. Фармон диҳед.')", null);
            }, 1200);
        }
    }

    private void handleScreenIntent(Intent intent) {
        if (intent == null || !ACTION_TRANSLATE_SCREEN.equals(intent.getAction())) return;
        String captured = intent.getStringExtra(EXTRA_SCREEN_TEXT);
        if (captured == null || captured.trim().isEmpty()) return;
        String prompt = "Переведи этот текст на таджикский язык. Сохрани смысл и форматирование:\\n\\n" + captured;
        web.postDelayed(() -> web.evaluateJavascript("(function(){var i=document.getElementById('question');i.value=" + org.json.JSONObject.quote(prompt) + ";document.getElementById('send').click();})()", null), 1400);
    }

    private class PhoneActions {
        @JavascriptInterface public void speak(String text) {
            runOnUiThread(() -> {
                if (tts != null && text != null && !text.trim().isEmpty()) {
                    stopRecognition();
                    speaking = true;
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "evrostar-answer");
                }
            });
        }
        @JavascriptInterface public void startListening() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requestAudioPermission(); return;
                }
                handsFree = !handsFree;
                if (handsFree) {
                    ensureRecognizer();
                    startRecognition();
                    Toast.makeText(MainActivity.this, "Режим разговора включён. Говорите; нажмите кнопку ещё раз, чтобы остановить.", Toast.LENGTH_LONG).show();
                } else {
                    stopRecognition();
                    Toast.makeText(MainActivity.this, "Режим разговора остановлен.", Toast.LENGTH_SHORT).show();
                }
            });
        }
        @JavascriptInterface public void startWakeWord() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) { requestAudioPermission(); return; }
                Intent i = new Intent(MainActivity.this, WakeWordService.class);
                i.setAction(WakeWordService.ACTION_START);
                try {
                    if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
                    Toast.makeText(MainActivity.this, "Бедоркунии Эй EVROSTAR фаъол шуд.", Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(MainActivity.this, "Иҷозати микрофонро санҷед.", Toast.LENGTH_LONG).show(); }
            });
        }
        @JavascriptInterface public void openCalculator() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_APP_CALCULATOR);
                try { startActivity(intent); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "Калькулятор не найден на телефоне", Toast.LENGTH_SHORT).show(); }
            });
        }
    }

    private void ensureRecognizer() {
        if (recognizer != null || !SpeechRecognizer.isRecognitionAvailable(this)) return;
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) { setStatus("Слушаю вас…"); }
            @Override public void onBeginningOfSpeech() { setStatus("Говорите…"); }
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() { setStatus("Обрабатываю речь…"); }
            @Override public void onError(int error) {
                if (handsFree && !speaking) handler.postDelayed(() -> startRecognition(), 900);
            }
            @Override public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty() && web != null) {
                    String phrase = matches.get(0);
                    web.evaluateJavascript("window.handleNativeSpeech && window.handleNativeSpeech(" + org.json.JSONObject.quote(phrase) + ")", null);
                } else if (handsFree) handler.postDelayed(() -> startRecognition(), 500);
            }
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });
    }

    private void startRecognition() {
        if (!handsFree || speaking || recognizer == null) return;
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLanguage);
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            recognizer.startListening(intent);
        } catch (Exception e) {
            handler.postDelayed(() -> startRecognition(), 1200);
        }
    }

    private void stopRecognition() {
        if (recognizer != null) {
            try { recognizer.cancel(); } catch (Exception ignored) {}
        }
    }

    private void setStatus(String status) {
        if (web != null) web.post(() -> web.evaluateJavascript("document.getElementById('status').textContent=" + org.json.JSONObject.quote(status), null));
    }

    private void requestAudioPermission() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, AUDIO_REQUEST);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == AUDIO_REQUEST && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED)
            Toast.makeText(this, "Микрофон разрешён. Нажмите «ГОВОРИТЬ» один раз для режима разговора.", Toast.LENGTH_LONG).show();
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        handsFree = false;
        handler.removeCallbacksAndMessages(null);
        if (recognizer != null) { recognizer.destroy(); recognizer = null; }
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
