package com.example.focus;

import android.os.Bundle;
import android.webkit.JavascriptInterface;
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

        // JavaScript 인터페이스를 추가하여 Android에서 JS 함수 호출
        webView.addJavascriptInterface(new JavaScriptInterface(), "AndroidInterface");

        // main.js 파일 내용을 읽어와 WebView에서 실행
        String jsContent = loadJavaScriptFromFile("main.js");
        String fullContent = "<html><body><script>" + jsContent + "</script><script>document.write(AndroidInterface.getHtmlContent());</script></body></html>";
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

    // JavaScript 인터페이스 클래스 정의
    private class JavaScriptInterface {
        @JavascriptInterface
        public String getHtmlContent() {
            return getHtmlContentFromJs();
        }

        private String getHtmlContentFromJs() {
            return "<!DOCTYPE html><html lang=\"ko\"><head><meta charset=\"UTF-8\">" +
                    "<style>body{display:flex;flex-direction:column;align-items:center;justify-content:center;height:100vh;margin:0;background-color:#ffffff;text-align:center;}h1{font-size:48px;font-weight:bold;}p{font-size:24px;margin-top:8px;}</style>" +
                    "</head><body><h1>FOCUS</h1><p>시각장애인을 위한 배달 앱</p></body></html>";
        }
    }
}
