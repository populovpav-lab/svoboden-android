package ru.svoboden.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.Context;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView webView;
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new WidgetBridge(this), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (getIntent() != null && getIntent().getBooleanExtra("open_sos", false)) {
                    view.evaluateJavascript("(function(){var b=document.getElementById('sosBtn');if(b)b.click();})()", null);
                    getIntent().removeExtra("open_sos");
                }
            }
        });
        webView.loadUrl("file:///android_asset/index.html");
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
    public static class WidgetBridge {
        private final Context context;
        WidgetBridge(Context c) { context = c.getApplicationContext(); }
        @JavascriptInterface public void updateWidget(String json) {
            try {
                JSONObject data = new JSONObject(json);
                context.getSharedPreferences("svoboden_widget", MODE_PRIVATE).edit()
                    .putString("quitDate", data.optString("quitDate", "2026-12-11T20:00"))
                    .putInt("cigs", data.optInt("cigs", 13))
                    .putInt("packSize", data.optInt("packSize", 20))
                    .putString("packPrice", Double.toString(data.optDouble("packPrice", 237)))
                    .putString("currency", data.optString("currency", "₽"))
                    .apply();
                QuitWidgetProvider.updateAll(context);
            } catch (Exception ignored) { }
        }
    }
}
