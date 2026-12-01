package com.mano.worldtime;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06121A"), CARD = Color.parseColor("#0E2431"), ACC = Color.parseColor("#22D3EE"),
            TXT = Color.parseColor("#E6F9FF"), SUB = Color.parseColor("#86AEBF"), YEL = Color.parseColor("#FACC15");
    static final String[] NAMES = {"القاهرة", "الرياض", "دبي", "الدوحة", "الكويت", "إسطنبول", "لندن", "باريس", "برلين", "موسكو", "نيويورك", "تورنتو", "لوس أنجلوس", "طوكيو", "بكين", "دلهي", "سيدني"};
    static final String[] IDS = {"Africa/Cairo", "Asia/Riyadh", "Asia/Dubai", "Asia/Qatar", "Asia/Kuwait", "Europe/Istanbul", "Europe/London", "Europe/Paris", "Europe/Berlin", "Europe/Moscow", "America/New_York", "America/Toronto", "America/Los_Angeles", "Asia/Tokyo", "Asia/Shanghai", "Asia/Kolkata", "Australia/Sydney"};
    int base = 0; long when = System.currentTimeMillis(); LinearLayout list; TextView baseBtn, timeBtn;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🌍 مواعيد العالم", 28, ACC, true));
        c.addView(tv("اختار مدينتك وساعة، وشوف الوقت في باقي العالم (للاجتماعات والمكالمات)", 14, SUB, false));
        baseBtn = tv("", 16, Color.BLACK, true); baseBtn.setGravity(Gravity.CENTER); baseBtn.setPadding(dp(12), dp(13), dp(12), dp(13)); baseBtn.setBackground(bg(ACC, 12));
        baseBtn.setOnClickListener(v -> new android.app.AlertDialog.Builder(this).setTitle("المدينة").setItems(NAMES, (d, i) -> { base = i; render(); }).show());
        timeBtn = tv("", 16, Color.BLACK, true); timeBtn.setGravity(Gravity.CENTER); timeBtn.setPadding(dp(12), dp(13), dp(12), dp(13)); timeBtn.setBackground(bg(ACC, 12));
        timeBtn.setOnClickListener(v -> { Calendar k = cal(); new TimePickerDialog(this, (tp, h, m) -> { Calendar q = cal(); q.set(Calendar.HOUR_OF_DAY, h); q.set(Calendar.MINUTE, m); q.set(Calendar.SECOND, 0); when = q.getTimeInMillis(); render(); }, k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE), false).show(); });
        TextView now = tv("⏱ الوقت الحالي", 14, TXT, true); now.setGravity(Gravity.CENTER); now.setPadding(dp(12), dp(11), dp(12), dp(11)); now.setBackground(bg(CARD, 12)); now.setOnClickListener(v -> { when = System.currentTimeMillis(); render(); });
        c.addView(baseBtn, lp(14)); c.addView(timeBtn, lp(8)); c.addView(now, lp(8));
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); c.addView(list, lp(10));
        setContentView(sv); render();
    }

    Calendar cal() { Calendar c = Calendar.getInstance(TimeZone.getTimeZone(IDS[base])); c.setTimeInMillis(when); return c; }

    void render() {
        baseBtn.setText("📍 المدينة: " + NAMES[base]);
        Calendar bc = cal(); baseDay = bc.get(Calendar.YEAR) * 1000 + bc.get(Calendar.DAY_OF_YEAR);
        timeBtn.setText("🕒 " + fmt(bc));
        list.removeAllViews();
        for (int i = 0; i < IDS.length; i++) {
            Calendar c = Calendar.getInstance(TimeZone.getTimeZone(IDS[i])); c.setTimeInMillis(when);
            int h = c.get(Calendar.HOUR_OF_DAY); boolean night = h < 6 || h >= 22;
            long dd = dayDiff(bc, c); String dn = dd == 0 ? "نفس اليوم" : dd > 0 ? "اليوم التالي" : "اليوم السابق";
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(dp(14), dp(11), dp(14), dp(11)); r.setBackground(bg(i == base ? Color.parseColor("#14425A") : CARD, 12));
            LinearLayout m = new LinearLayout(this); m.setOrientation(LinearLayout.VERTICAL); m.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            m.addView(tv((night ? "🌙 " : "☀️ ") + NAMES[i], 16, TXT, true));
            m.addView(tv(dn + " | " + offset(c), 11, dd == 0 ? SUB : YEL, false));
            r.addView(m); r.addView(tv(fmt(c), 20, ACC, true));
            list.addView(r, lp(6));
        }
        list.addView(tv("الفروق تتحسب من بيانات المناطق الزمنية في جهازك، شاملة التوقيت الصيفي حسب التاريخ. اتأكد قبل المواعيد المهمة.", 11, SUB, false), lp(12));
    }
    int baseDay;

    static long dayDiff(Calendar a, Calendar b) {
        Calendar x = Calendar.getInstance(TimeZone.getTimeZone("UTC")), y = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        x.clear(); y.clear(); x.set(a.get(Calendar.YEAR), a.get(Calendar.MONTH), a.get(Calendar.DAY_OF_MONTH)); y.set(b.get(Calendar.YEAR), b.get(Calendar.MONTH), b.get(Calendar.DAY_OF_MONTH));
        return Math.round((y.getTimeInMillis() - x.getTimeInMillis()) / 86400000.0);
    }
    static String fmt(Calendar c) { int h = c.get(Calendar.HOUR_OF_DAY), m = c.get(Calendar.MINUTE); int h12 = h % 12 == 0 ? 12 : h % 12; return String.format(Locale.US, "%d:%02d %s", h12, m, h < 12 ? "ص" : "م"); }
    static String offset(Calendar c) { int mins = (c.get(Calendar.ZONE_OFFSET) + c.get(Calendar.DST_OFFSET)) / 60000; return String.format(Locale.US, "GMT%s%d:%02d", mins < 0 ? "-" : "+", Math.abs(mins) / 60, Math.abs(mins) % 60); }
}
