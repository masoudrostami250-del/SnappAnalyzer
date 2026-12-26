package com.snapfloat.greenfilter100k;
import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;
import java.util.regex.*;

public class SnappFilterService extends AccessibilityService {
 private static final String PKG="cab.snapp.driver";
 private static final long LIMIT=100000L;
 private static final long HOLD_MS=6000L;
 private static final Pattern NUM=Pattern.compile("([0-9۰-۹٠-٩][0-9۰-۹٠-٩,٬،.٫\\s]{0,18})");
 private final Handler h=new Handler(Looper.getMainLooper());
 private WindowManager wm;
 private View cover;
 private boolean shown;
 private String lastLowSignature="";
 private final Runnable scan=this::analyze;
 private final Runnable delayedHide=()->hide();

 @Override public void onServiceConnected(){super.onServiceConnected();wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){
  if(e==null||e.getPackageName()==null)return;
  if(!PKG.contentEquals(e.getPackageName())){h.removeCallbacks(scan);return;}
  h.removeCallbacks(scan);
  h.postDelayed(scan,120);
 }
 private void analyze(){
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root==null)return;
  List<String> ts=new ArrayList<>();
  StringBuilder ids=new StringBuilder();
  collect(root,ts,ids);
  root.recycle();

  String all=String.join(" ",ts);
  boolean marker=ids.toString().contains("acceptOfferButton")
    ||all.contains("مشاهده جزئیات سفر")
    ||all.contains("تا مبدا")||all.contains("تا مبدأ")
    ||all.contains("پیشنهاد سفر")||all.contains("قبول سفر");
  if(!marker){resetAndHide();return;}

  List<Long> fares=findFares(ts);
  if(fares.isEmpty()){resetAndHide();return;}

  // When several offers are visible, do not cover the screen if ANY offer is >= 100,000.
  for(Long fare:fares){
   if(fare>=LIMIT){resetAndHide();return;}
  }

  String signature=fares.toString();
  // Start one fixed six-second window for each newly detected low-fare set.
  // Repeated accessibility events for the same offers never extend that window.
  if(!signature.equals(lastLowSignature)){
   lastLowSignature=signature;
   showForSixSeconds();
  }
 }
 private void collect(AccessibilityNodeInfo n,List<String> ts,StringBuilder ids){
  if(n==null)return;
  CharSequence x=n.getText(),d=n.getContentDescription();
  if(x!=null&&x.length()>0)ts.add(x.toString());
  if(d!=null&&d.length()>0)ts.add(d.toString());
  String id=n.getViewIdResourceName();
  if(id!=null)ids.append(id).append(' ');
  for(int i=0;i<n.getChildCount();i++){
   AccessibilityNodeInfo c=n.getChild(i);
   if(c!=null){collect(c,ts,ids);c.recycle();}
  }
 }
 private List<Long> findFares(List<String> ts){
  LinkedHashSet<Long> found=new LinkedHashSet<>();
  for(int i=0;i<ts.size();i++){
   String s=ts.get(i);
   if(s.contains("تومان")||s.contains("تومن")){
    Long v=lastNumber(s);
    if(v!=null)found.add(v);
    for(int j=i-1;j>=0&&j>=i-3;j--){
     v=lastNumber(ts.get(j));
     if(v!=null){found.add(v);break;}
    }
   }
  }
  List<Long> out=new ArrayList<>(found);
  Collections.sort(out);
  return out;
 }
 private Long lastNumber(String s){
  Matcher m=NUM.matcher(s);Long val=null;
  while(m.find()){
   String q=digits(m.group(1)).replaceAll("[^0-9]","");
   if(!q.isEmpty())try{val=Long.parseLong(q);}catch(Exception ignored){}
  }
  return val;
 }
 private String digits(String s){
  StringBuilder b=new StringBuilder();
  for(char c:s.toCharArray()){
   if(c>='۰'&&c<='۹')c=(char)('0'+c-'۰');
   else if(c>='٠'&&c<='٩')c=(char)('0'+c-'٠');
   b.append(c);
  }
  return b.toString();
 }
 private void showForSixSeconds(){
  h.removeCallbacks(delayedHide);
  if(!shown)show();
  if(shown)h.postDelayed(delayedHide,HOLD_MS);
 }
 private void resetAndHide(){
  lastLowSignature="";
  h.removeCallbacks(delayedHide);
  hide();
 }
 private void show(){
  if(shown||wm==null)return;
  FrameLayout v=new FrameLayout(this);
  v.setBackgroundColor(Color.rgb(0,190,70));
  LinearLayout textBox=new LinearLayout(this);
  textBox.setOrientation(LinearLayout.VERTICAL);
  textBox.setGravity(Gravity.CENTER);
  textBox.setPadding(24,24,24,24);
  addMessage(textBox,"استهلاک الکیه",28);
  addMessage(textBox,"روغن ۸ میلیونه",23);
  addMessage(textBox,"لاستیک ۱۰ میلیونه",23);
  addMessage(textBox,"بنزین لیتری ۱۰ هزار",23);
  addMessage(textBox,"صفحه کلاچ ۸ میلیون",23);
  FrameLayout.LayoutParams textParams=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);
  v.addView(textBox,textParams);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,
    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
      |WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
    PixelFormat.OPAQUE);
  p.gravity=Gravity.TOP|Gravity.START;
  try{wm.addView(v,p);cover=v;shown=true;}catch(Exception ignored){}
 }
 private void addMessage(LinearLayout box,String message,float size){
  TextView t=new TextView(this);
  t.setText(message);t.setTextColor(Color.WHITE);t.setTextSize(size);
  t.setGravity(Gravity.CENTER);t.setTypeface(null,1);t.setPadding(0,12,0,12);
  box.addView(t,new LinearLayout.LayoutParams(-1,-2));
 }
 private void hide(){
  if(!shown||wm==null||cover==null)return;
  try{wm.removeView(cover);}catch(Exception ignored){}
  cover=null;shown=false;
 }
 @Override public void onInterrupt(){resetAndHide();}
 @Override public void onDestroy(){
  h.removeCallbacks(scan);h.removeCallbacks(delayedHide);hide();super.onDestroy();
 }
}