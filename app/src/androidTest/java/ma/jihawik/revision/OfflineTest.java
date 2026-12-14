package ma.jihawik.revision;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.SystemClock;
import android.webkit.WebView;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class OfflineTest {
 @Rule public ActivityScenarioRule<MainActivity> rule = new ActivityScenarioRule<>(MainActivity.class);

 private String js(String script) throws Exception {
  CountDownLatch latch = new CountDownLatch(1);
  AtomicReference<String> result = new AtomicReference<>();
  rule.getScenario().onActivity(activity -> {
   WebView web = (WebView) ((android.view.ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
   web.evaluateJavascript(script, value -> { result.set(value); latch.countDown(); });
  });
  assertTrue("JavaScript timeout", latch.await(10, TimeUnit.SECONDS));
  return result.get();
 }
 private void waitTrue(String script) throws Exception {
  long deadline = SystemClock.elapsedRealtime() + 20000;
  do {
   if ("true".equals(js(script))) return;
   SystemClock.sleep(250);
  } while (SystemClock.elapsedRealtime() < deadline);
  fail("Condition not met: " + script);
 }
 private void open(String asset) throws Exception {
  rule.getScenario().onActivity(activity -> {
   WebView web = (WebView) ((android.view.ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
   web.loadUrl("file:///android_asset/" + asset);
  });
  waitTrue("location.pathname.endsWith('/" + asset + "') && document.readyState === 'complete'");
 }

 @Test public void offlineNavigationAndContents() throws Exception {
  assertEquals(PackageManager.PERMISSION_DENIED, InstrumentationRegistry.getInstrumentation().getTargetContext().checkSelfPermission(Manifest.permission.INTERNET));
  assertTrue(MainActivity.isLocalPage(Uri.parse("file:///android_asset/index.html")));
  assertFalse(MainActivity.isLocalPage(Uri.parse("https://elbariki.github.io")));
  assertFalse(MainActivity.isLocalPage(Uri.parse("file:///android_asset/../index.html")));
  waitTrue("document.querySelectorAll('#lessons article').length === 27");
  for (int i = 0; i < 27; i++) {
   open("lesson-" + i + ".html");
   waitTrue("document.querySelectorAll('.map-node').length > 0");
   waitTrue("(function(){var b=document.querySelectorAll('.map-node'); b[b.length-1].click(); return b[b.length-1].getAttribute('aria-pressed')==='true' && document.querySelector('.map-explain h3').textContent===b[b.length-1].textContent;})()");
  }
  open("handout.html");
  waitTrue("document.images.length === 20");
  waitTrue("(function(){var a=document.images;for(var i=0;i<a.length;i++)a[i].loading='eager';return a[0].naturalWidth>0 && a[a.length-1].naturalWidth>0;})()");
  open("reference.html");
  waitTrue("document.images.length === 7 && document.images[0].naturalWidth > 0");
  open("exams.html");
  waitTrue("document.querySelectorAll('a[href^=exam-]').length === 5");
  open("exam-147014.html");
  waitTrue("document.images.length === 4 && document.images[0].naturalWidth > 0");
  open("index.html");
  waitTrue("(function(){document.querySelector('[data-group=\"اختبر نفسك\"]').click();return document.querySelectorAll('#answers button').length===3;})()");
  for (int i = 0; i < 9; i++) {
   js("document.querySelector('#answers button').click();document.getElementById('next').click();true");
  }
  waitTrue("document.getElementById('counter').textContent==='انتهى الاختبار'");
  open("lesson-0.html");
  open("index.html");
  waitTrue("document.getElementById('saved-score').textContent.indexOf('آخر نتيجة:')!==-1");
 }
}
