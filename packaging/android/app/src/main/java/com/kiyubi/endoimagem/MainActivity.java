package com.kiyubi.endoimagem;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity {
  private WebView view;
  private WebView printView;
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    view = new WebView(this);
    setContentView(view);
    view.getSettings().setJavaScriptEnabled(true);
    view.getSettings().setDomStorageEnabled(true);
    view.getSettings().setAllowFileAccess(false);
    view.getSettings().setAllowContentAccess(false);
    view.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    WebViewAssetLoader loader = new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
    view.addJavascriptInterface(new Object(){
      @JavascriptInterface public void print(String html){runOnUiThread(()->printDocument(html,loader));}
    },"EndoPrint");
    view.setWebViewClient(new WebViewClient(){
      @Override public void onPageFinished(WebView v,String url){if(url.startsWith("https://appassets.androidplatform.net/assets/"))v.evaluateJavascript("window.print=function(){EndoPrint.print(document.documentElement.outerHTML)};",null);}
      @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest request){WebResourceResponse res=loader.shouldInterceptRequest(request.getUrl());return res!=null?res:new WebResourceResponse("text/plain","UTF-8",new java.io.ByteArrayInputStream(new byte[0]));}
      @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){
        Uri url=request.getUrl();
        if("https".equals(url.getScheme()) && "appassets.androidplatform.net".equals(url.getHost()))return false;
        if(request.isForMainFrame() && ("https".equals(url.getScheme())||"mailto".equals(url.getScheme())||"tel".equals(url.getScheme()))) {
          try { startActivity(new Intent(Intent.ACTION_VIEW,url)); } catch(android.content.ActivityNotFoundException ignored) {}
        }
        return true;
      }
    });
    view.setWebChromeClient(new WebChromeClient());
    if(state==null || view.restoreState(state)==null)view.loadUrl("https://appassets.androidplatform.net/assets/index.html");
  }
  private void printDocument(String html, WebViewAssetLoader loader){
    if(html==null||html.length()>1000000)return;
    printView=new WebView(this);
    printView.getSettings().setJavaScriptEnabled(false);
    printView.getSettings().setAllowFileAccess(false);
    printView.setWebViewClient(new WebViewClient(){
      @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}
      @Override public void onPageFinished(WebView v,String u){
        android.print.PrintManager pm=(android.print.PrintManager)getSystemService(PRINT_SERVICE);
        pm.print("Endoimagem - Preparo",v.createPrintDocumentAdapter("Endoimagem - Preparo"),new android.print.PrintAttributes.Builder().setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4).build());
      }
    });
    printView.loadDataWithBaseURL("https://appassets.androidplatform.net/assets/",html,"text/html","UTF-8",null);
  }
  @Override public void onSaveInstanceState(Bundle state){view.saveState(state);super.onSaveInstanceState(state);}
  @Override public void onBackPressed(){if(view.canGoBack())view.goBack();else super.onBackPressed();}
}