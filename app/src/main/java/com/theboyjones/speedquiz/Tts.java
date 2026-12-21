package com.theboyjones.speedquiz;

import android.app.Activity;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.util.Locale;

/** Phone text-to-speech, stand-in for lines Dave hasn't recorded yet. */
public class Tts {
    private final WebView web;
    private TextToSpeech tts;
    private boolean ready;

    Tts(Activity act, WebView web) {
        this.web = web;
        tts = new TextToSpeech(act, s -> {
            if (s != TextToSpeech.SUCCESS) return;
            tts.setLanguage(Locale.UK); tts.setPitch(0.9f); tts.setSpeechRate(1.1f); ready = true;
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) { done(id); }
                @Override public void onError(String id) { done(id); }
                @Override public void onStop(String id, boolean i) { done(id); }
            });
        });
    }
    private void done(String id) { web.post(() -> web.evaluateJavascript("window.__ttsDone&&window.__ttsDone('" + id + "')", null)); }

    @JavascriptInterface public boolean ok() { return ready; }
    @JavascriptInterface public void speak(String text, String id) { if (ready) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id); else done(id); }
    @JavascriptInterface public void stop() { if (ready) tts.stop(); }
}
