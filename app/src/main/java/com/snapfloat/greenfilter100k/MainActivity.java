package com.snapfloat.greenfilter100k;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 36, 28, 28);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("فیلتر سبز اسنپ");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        layout.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setText("وقتی پیشنهاد سفر کمتر از ۱۰۰٬۰۰۰ تومان باشد، صفحه اسنپ سبز می‌شود. از ۱۰۰٬۰۰۰ تومان به بالا، پوشش برداشته می‌شود و سفر دیده می‌شود. وقتی پیشنهاد فعالی نباشد، صفحه عادی است.\n\nبرای کارکرد برنامه، دسترسی‌پذیری را فعال کنید.");
        info.setTextSize(17);
        info.setPadding(0, 28, 0, 28);
        layout.addView(info, new LinearLayout.LayoutParams(-1, -2));

        Button enable = new Button(this);
        enable.setText("رفتن به تنظیمات دسترسی‌پذیری");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(enable, new LinearLayout.LayoutParams(-1, -2));

        TextView note = new TextView(this);
        note.setText("این برنامه مستقل است و برنامه تحلیل‌گر قبلی را تغییر نمی‌دهد.");
        note.setTextSize(14);
        note.setPadding(0, 24, 0, 0);
        layout.addView(note, new LinearLayout.LayoutParams(-1, -2));
        setContentView(layout);
    }
}
