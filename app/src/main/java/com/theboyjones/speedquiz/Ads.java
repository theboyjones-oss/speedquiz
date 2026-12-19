package com.theboyjones.speedquiz;

import android.app.Activity;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

/** AdMob rewarded + interstitial ads. Currently Google's TEST ad units. */
public class Ads {
    static final String REWARDED_ID = "ca-app-pub-3940256099942544/5224354917";
    static final String INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712";
    private final Activity act;
    private final WebView web;
    private RewardedAd rewarded;
    private InterstitialAd inter;
    private boolean earned;

    Ads(Activity act, WebView web) {
        this.act = act;
        this.web = web;
        MobileAds.initialize(act, s -> { loadRewarded(); loadInter(); });
    }

    private void reply(String r) {
        web.post(() -> web.evaluateJavascript("window.__adResult&&window.__adResult('" + r + "')", null));
    }

    private void loadRewarded() {
        act.runOnUiThread(() -> RewardedAd.load(act, REWARDED_ID, new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override public void onAdLoaded(@NonNull RewardedAd ad) { rewarded = ad; }
            @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { rewarded = null; }
        }));
    }

    private void loadInter() {
        act.runOnUiThread(() -> InterstitialAd.load(act, INTERSTITIAL_ID, new AdRequest.Builder().build(), new InterstitialAdLoadCallback() {
            @Override public void onAdLoaded(@NonNull InterstitialAd ad) { inter = ad; }
            @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { inter = null; }
        }));
    }

    @JavascriptInterface
    public void showRewarded() {
        act.runOnUiThread(() -> {
            if (rewarded == null) { reply("failed"); loadRewarded(); return; }
            earned = false;
            RewardedAd ad = rewarded; rewarded = null;
            ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override public void onAdDismissedFullScreenContent() { reply(earned ? "rewarded" : "closed"); loadRewarded(); }
                @Override public void onAdFailedToShowFullScreenContent(@NonNull AdError e) { reply("failed"); loadRewarded(); }
            });
            ad.show(act, item -> earned = true);
        });
    }

    @JavascriptInterface
    public void showInterstitial() {
        act.runOnUiThread(() -> {
            if (inter == null) { reply("failed"); loadInter(); return; }
            InterstitialAd ad = inter; inter = null;
            ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override public void onAdDismissedFullScreenContent() { reply("closed"); loadInter(); }
                @Override public void onAdFailedToShowFullScreenContent(@NonNull AdError e) { reply("failed"); loadInter(); }
            });
            ad.show(act);
        });
    }
}
