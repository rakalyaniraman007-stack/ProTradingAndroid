package com.example.protrading;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Color;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(11,16,32));
        getWindow().setNavigationBarColor(Color.rgb(11,16,32));
        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(11,16,32));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        // Allow the bundled file dashboard to call the intercepted local API route.
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String path = request.getUrl().getPath();
                if (path != null && path.equals("/api/chart")) {
                    try {
                        String symbol = request.getUrl().getQueryParameter("s");
                        String interval = request.getUrl().getQueryParameter("i");
                        String range = request.getUrl().getQueryParameter("r");
                        if (symbol == null || interval == null || range == null) {
                            return response(400, "Bad Request", "{}");
                        }
                        String endpoint = "https://query1.finance.yahoo.com/v8/finance/chart/"
                                + java.net.URLEncoder.encode(symbol, "UTF-8").replace("+", "%20")
                                + "?interval=" + java.net.URLEncoder.encode(interval, "UTF-8")
                                + "&range=" + java.net.URLEncoder.encode(range, "UTF-8");
                        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                        conn.setConnectTimeout(12000);
                        conn.setReadTimeout(15000);
                        int code = conn.getResponseCode();
                        InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                        byte[] chunk = new byte[8192];
                        int count;
                        while ((count = in.read(chunk)) != -1) buffer.write(chunk, 0, count);
                        byte[] bytes = buffer.toByteArray();
                        in.close();
                        conn.disconnect();
                        return new WebResourceResponse("application/json", "UTF-8", code, 
                                code == 200 ? "OK" : "Upstream Error",
                                corsHeaders(),
                                new ByteArrayInputStream(bytes));
                    } catch (Exception e) {
                        String msg = "{\"error\":\"" + e.getClass().getSimpleName() + ": " +
                                String.valueOf(e.getMessage()).replace("\"", "'") + "\"}";
                        return response(502, "Bad Gateway", msg);
                    }
                }
                return super.shouldInterceptRequest(view, request);
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    private java.util.Map<String, String> corsHeaders() {
        java.util.Map<String, String> headers = new java.util.HashMap<>();
        headers.put("Cache-Control", "no-store");
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Access-Control-Allow-Methods", "GET, OPTIONS");
        headers.put("Access-Control-Allow-Headers", "Content-Type");
        return headers;
    }

    private WebResourceResponse response(int code, String reason, String body) {
        return new WebResourceResponse("application/json", "UTF-8", code, reason,
                corsHeaders(),
                new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
