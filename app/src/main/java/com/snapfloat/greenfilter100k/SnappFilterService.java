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
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SnappFilterService extends AccessibilityService {
    private static final String SNAPP_PACKAGE = "cab.snapp.driver";
    private static final long LIMIT_TOMAN = 100000L;
    private static final Pattern AMOUNT = Pattern.compile("([0-9۰-۹٠-٩][0-9۰-۹٠-٩,٬،.٫\\s]{0,18})");
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windowManager;
    private View greenCover;
    private boolean coverShown = false;
    private final Runnable scan = this::analyzeCurrentScreen;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        if (!SNAPP_PACKAGE.contentEquals(event.getPackageName())) {
            if (coverShown) hideCover();
            handler.removeCallbacks(scan);
            return;
        }
        handler.removeCallbacks(scan);
        handler.postDelayed(scan, 120);
    }

    private void analyzeCurrentScreen() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) { hideCover(); return; }
        List<String> texts = new ArrayList<>();
        StringBuilder ids = new StringBuilder();
        collect(root, texts, ids);
        String all = String.join(" ", texts);
        String idText = ids.toString();

        boolean offerMarker = idText.contains("acceptOfferButton")
                || all.contains("مشاهده جزئیات سفر")
                || all.contains("تا مبدا")
                || all.contains("تا مبدأ")
                || all.contains("پیشنهاد سفر")
                || all.contains("قبول سفر");
        Long fare = findFare(texts);
        if (!offerMarker || fare == null) {
            hideCover();
        } else if (fare < LIMIT_TOMAN) {
            showCover();
        } else {
            hideCover();
        }
        root.recycle();
    }

    private void collect(AccessibilityNodeInfo node, List<String> texts, StringBuilder ids) {
        if (node == null) return;
        CharSequence text = node.getText();
        if (text != null && text.length() > 0) texts.add(text.toString());
        CharSequence desc = node.getContentDescription();
        if (desc != null && desc.length() > 0) texts.add(desc.toString());
        String viewId = node.getViewIdResourceName();
        if (viewId != null) ids.append(viewId).append(' ');
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                collect(child, texts, ids);
                child.recycle();
            }
        }
    }

    private Long findFare(List<String> texts) {
        for (int i = 0; i < texts.size(); i++) {
            String s = texts.get(i);
            if (s.contains("تومان") || s.contains("تومن")) {
                Long direct = lastNumber(s);
                if (direct != null) return direct;
                for (int j = i - 1; j >= 0 && j >= i - 3; j--) {
                    Long previous = lastNumber(texts.get(j));
                    if (previous != null) return previous;
                }
            }
        }
        return null;
    }

    private Long lastNumber(String source) {
        Matcher matcher = AMOUNT.matcher(source);
        Long result = null;
        while (matcher.find()) {
            String digits = normalizeDigits(matcher.group(1)).replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                try { result = Long.parseLong(digits); } catch (NumberFormatException ignored) { }
            }
        }
        return result;
    }

    private String normalizeDigits(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= '۰' && c <= '۹') c = (char) ('0' + c - '۰');
            else if (c >= '٠' && c <= '٩') c = (char) ('0' + c - '٠');
            out.append(c);
        }
        return out.toString();
    }

    private void showCover() {
        if (coverShown || windowManager == null) return;
        FrameLayout cover = new FrameLayout(this);
        cover.setBackgroundColor(Color.rgb(0, 190, 70));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.OPAQUE);
        params.gravity = Gravity.TOP | Gravity.START;
        try {
            windowManager.addView(cover, params);
            greenCover = cover;
            coverShown = true;
        } catch (Exception ignored) { }
    }

    private void hideCover() {
        if (!coverShown || windowManager == null || greenCover == null) return;
        try { windowManager.removeView(greenCover); } catch (Exception ignored) { }
        greenCover = null;
        coverShown = false;
    }

    @Override public void onInterrupt() { hideCover(); }
    @Override public void onDestroy() {
        handler.removeCallbacks(scan);
        hideCover();
        super.onDestroy();
    }
}
