package com.example.focus;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        // main.js 파일 내용을 읽어와 WebView에서 실행
        String jsContent = loadJavaScriptFromFile("main.js");
        String fullContent = "<html><body><script>" + jsContent + "</script><script>document.body.innerHTML = getHtmlContent();</script></body></html>";
        webView.loadDataWithBaseURL(null, fullContent, "text/html", "UTF-8", null);
    }

    // main.js 파일 내용을 읽어오는 메서드
    private String loadJavaScriptFromFile(String fileName) {
        InputStream inputStream;
        StringBuilder sb = new StringBuilder();
        try {
            inputStream = getAssets().open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
}
