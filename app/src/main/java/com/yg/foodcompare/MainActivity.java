package com.yg.foodcompare;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 外卖比价 · 验证版
 * 作用：内嵌 H5 页面，点「分析当前页」读取 DOM 上的价格/评分/距离
 */
public class MainActivity extends AppCompatActivity {

    private WebView web;
    private TextView out;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        // 顶部工具条
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        Button toMeituan = new Button(this);
        toMeituan.setText("美团");
        toMeituan.setOnClickListener(v -> load("https://h5.waimai.meituan.com"));

        Button toEleme = new Button(this);
        toEleme.setText("饿了么");
        toEleme.setOnClickListener(v -> load("https://h5.ele.me"));

        Button analyze = new Button(this);
        analyze.setText("分析当前页");
        analyze.setOnClickListener(v -> analyze());

        bar.addView(toMeituan);
        bar.addView(toEleme);
        bar.addView(analyze);

        out = new TextView(this);
        out.setTextSize(12);
        out.setPadding(16, 8, 16, 8);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setGeolocationEnabled(true);
        s.setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 "
                + "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "YGBridge");

        root.addView(bar);
        root.addView(out);
        root.addView(web, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        load("https://h5.waimai.meituan.com");
    }

    private void load(String url) {
        out.setText("加载中…");
        web.loadUrl(url);
    }

    /** 注入 JS：把页面上的候选条目文本抓出来回传 */
    private void analyze() {
        String js =
            "(function(){" +
            "  var txt = document.body ? document.body.innerText : '';" +
            "  var lines = txt.split('\\n').map(function(s){return s.trim();})" +
            "               .filter(function(s){return s.length>0;});" +
            "  var hits = lines.filter(function(s){" +
            "     return /[¥￥]\\s?\\d/.test(s) || /\\d+(\\.\\d+)?\\s?分/.test(s)" +
            "         || /\\d+\\s?(m|km)\\b/.test(s);" +
            "  });" +
            "  YGBridge.receive(hits.slice(0,80).join('\\n'));" +
            "})();";
        web.evaluateJavascript(js, null);
    }

    public class Bridge {
        @JavascriptInterface
        public void receive(final String data) {
            runOnUiThread(() -> {
                if (data == null || data.isEmpty()) {
                    out.setText("没抓到内容。可能页面还在加载，或需要在页面里先搜索一次。");
                } else {
                    out.setText("抓到 " + data.split("\n").length + " 行：\n\n" + data);
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
