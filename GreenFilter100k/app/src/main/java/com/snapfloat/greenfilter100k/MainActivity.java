package com.snapfloat.greenfilter100k;
import android.app.Activity; import android.content.Intent; import android.os.Bundle; import android.provider.Settings; import android.view.Gravity; import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) { super.onCreate(b);
  LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(28,36,28,28); l.setGravity(Gravity.CENTER_HORIZONTAL);
  TextView t=new TextView(this); t.setText("فیلتر سبز اسنپ"); t.setTextSize(24); t.setGravity(Gravity.CENTER); l.addView(t,new LinearLayout.LayoutParams(-1,-2));
  TextView d=new TextView(this); d.setText("کرایه کمتر از ۱۰۰٬۰۰۰ تومان: پوشاندن کامل صفحه اسنپ با رنگ سبز.\nکرایه ۱۰۰٬۰۰۰ تومان یا بیشتر: برداشتن پوشش و نمایش سفر.\nبدون پیشنهاد فعال: صفحه عادی.\n\nبرای کارکرد برنامه، دسترسی‌پذیری را فعال کنید."); d.setTextSize(17); d.setPadding(0,28,0,28); l.addView(d,new LinearLayout.LayoutParams(-1,-2));
  Button e=new Button(this); e.setText("رفتن به تنظیمات دسترسی‌پذیری"); e.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); l.addView(e,new LinearLayout.LayoutParams(-1,-2));
  TextView n=new TextView(this); n.setText("این برنامه مستقل است و برنامه تحلیل‌گر قبلی را تغییر نمی‌دهد."); n.setPadding(0,24,0,0); l.addView(n); setContentView(l);
 }
}
