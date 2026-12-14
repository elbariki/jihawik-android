package ma.jihawik.revision;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
 private WebView web;
 private static final String HOME = "file:///android_asset/index.html";

 static boolean isLocalPage(Uri uri) {
  if (uri == null || !"file".equals(uri.getScheme()) ||
      (uri.getAuthority() != null && !uri.getAuthority().isEmpty())) return false;
  String path = uri.getPath();
  if (path == null || !path.startsWith("/android_asset/") || !path.endsWith(".html")) return false;
  for (String segment : path.split("/")) {
   if ("..".equals(segment) || ".".equals(segment) || segment.indexOf('\\') >= 0) return false;
  }
  return true;
 }

 private boolean blockNavigation(Uri uri) {
  if (isLocalPage(uri)) return false;
  Toast.makeText(this, "هذا الرابط غير متاح في النسخة دون إنترنت", Toast.LENGTH_SHORT).show();
  return true;
 }

 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  web = new WebView(this);
  setContentView(web);
  WebSettings settings = web.getSettings();
  settings.setJavaScriptEnabled(true);
  settings.setBlockNetworkLoads(true);
  settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false);
  settings.setAllowContentAccess(false);
  settings.setAllowFileAccessFromFileURLs(false);
  settings.setAllowUniversalAccessFromFileURLs(false);
  settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  settings.setSupportZoom(true);
  settings.setBuiltInZoomControls(true);
  settings.setDisplayZoomControls(false);
  web.setWebViewClient(new WebViewClient() {
   @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
    return blockNavigation(request.getUrl());
   }
   @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
    return blockNavigation(Uri.parse(url));
   }
  });
  if (state == null || web.restoreState(state) == null) web.loadUrl(HOME);
 }
 @Override protected void onSaveInstanceState(Bundle state) {
  web.saveState(state);
  super.onSaveInstanceState(state);
 }
 @Override public void onBackPressed() {
  if (web.canGoBack()) web.goBack(); else super.onBackPressed();
 }
 @Override protected void onDestroy() {
  if (web != null) {
   web.stopLoading();
   if (web.getParent() instanceof ViewGroup) ((ViewGroup) web.getParent()).removeView(web);
   web.destroy();
   web = null;
  }
  super.onDestroy();
 }
}
