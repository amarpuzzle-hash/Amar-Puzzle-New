package com.amarpuzzle.game;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.StartAppSDK;
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;
import com.startapp.sdk.adsbase.adlisteners.VideoListener;
import com.startapp.sdk.adsbase.model.AdMode;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private long lastBackPress = 0L;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.parseColor("#161032"));
        getWindow().setNavigationBarColor(Color.parseColor("#09081c"));

        StartAppSDK.initParams(this, "211501446")
                .setReturnAdsEnabled(false)
                .init();
        StartAppSDK.setTestAdsEnabled(false);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#09081c"));
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new NativeStartIoBridge(), "_NativeStartIo");

        setContentView(webView);

        ViewCompat.setOnApplyWindowInsetsListener(webView, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        webView.loadUrl("file:///android_asset/www/index.html");

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                    return;
                }
                long now = System.currentTimeMillis();
                if (now - lastBackPress < 2000L) {
                    finish();
                } else {
                    lastBackPress = now;
                    Toast.makeText(MainActivity.this, "Press back again to exit", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private void resolveJs(final String callbackId, final String jsonResult) {
        runOnUiThread(() -> {
            if (webView != null) {
                webView.evaluateJavascript(
                        "window.__startIoResolve && window.__startIoResolve('" + callbackId + "', " + jsonResult + ");",
                        null
                );
            }
        });
    }

    public class NativeStartIoBridge {
        @JavascriptInterface
        public void initialize(String appId, boolean isTest) {
            runOnUiThread(() -> {
                StartAppSDK.setTestAdsEnabled(isTest);
            });
        }

        @JavascriptInterface
        public void showInterstitial(final String callbackId) {
            runOnUiThread(() -> {
                final StartAppAd ad = new StartAppAd(MainActivity.this);
                final boolean[] done = {false};
                ad.loadAd(AdMode.AUTOMATIC, new AdEventListener() {
                    @Override
                    public void onReceiveAd(Ad receivedAd) {
                        boolean shown = ad.showAd(new AdDisplayListener() {
                            @Override public void adHidden(Ad a) { if (!done[0]) { done[0] = true; resolveJs(callbackId, "true"); } }
                            @Override public void adDisplayed(Ad a) {}
                            @Override public void adClicked(Ad a) {}
                            @Override public void adNotDisplayed(Ad a) { if (!done[0]) { done[0] = true; resolveJs(callbackId, "false"); } }
                        });
                        if (!shown && !done[0]) {
                            done[0] = true;
                            resolveJs(callbackId, "false");
                        }
                    }

                    @Override
                    public void onFailedToReceiveAd(Ad failedAd) {
                        if (!done[0]) {
                            done[0] = true;
                            resolveJs(callbackId, "false");
                        }
                    }
                });
            });
        }

        @JavascriptInterface
        public void showRewarded(final String callbackId) {
            runOnUiThread(() -> {
                final StartAppAd rewarded = new StartAppAd(MainActivity.this);
                final boolean[] earned = {false};
                final boolean[] done = {false};
                rewarded.setVideoListener(new VideoListener() {
                    @Override
                    public void onVideoCompleted() {
                        earned[0] = true;
                    }
                });
                rewarded.loadAd(AdMode.REWARDED_VIDEO, new AdEventListener() {
                    @Override
                    public void onReceiveAd(Ad receivedAd) {
                        boolean shown = rewarded.showAd(new AdDisplayListener() {
                            @Override public void adHidden(Ad a) { if (!done[0]) { done[0] = true; resolveJs(callbackId, "{rewarded:" + earned[0] + "}"); } }
                            @Override public void adDisplayed(Ad a) {}
                            @Override public void adClicked(Ad a) {}
                            @Override public void adNotDisplayed(Ad a) { if (!done[0]) { done[0] = true; resolveJs(callbackId, "{rewarded:false}"); } }
                        });
                        if (!shown && !done[0]) {
                            done[0] = true;
                            resolveJs(callbackId, "{rewarded:false}");
                        }
                    }

                    @Override
                    public void onFailedToReceiveAd(Ad failedAd) {
                        if (!done[0]) {
                            done[0] = true;
                            resolveJs(callbackId, "{rewarded:false}");
                        }
                    }
                });
            });
        }
    }
}
