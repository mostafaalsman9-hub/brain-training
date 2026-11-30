package com.mano.brain;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Random;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0E0A1F"), CARD = Color.parseColor("#1D1640"), VI = Color.parseColor("#A5B4FC"), TXT = Color.parseColor("#F1EFFF"), SUB = Color.parseColor("#9E98CC"), GRN = Color.parseColor("#22C55E"), RED = Color.parseColor("#EF4444");
    FrameLayout root; SharedPreferences sp; Handler h = new Handler(); Random rnd = new Random(); Runnable pending; long startT; boolean ready;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    LinearLayout page() { root.removeAllViews(); root.setBackgroundColor(BG); LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(20), dp(44), dp(20), dp(30)); root.addView(c, new FrameLayout.LayoutParams(-1, -1)); return c; }
    TextView button(String s, int bgc, int fg) { TextView t = tv(s, 17, fg, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(16), dp(16), dp(16), dp(16)); t.setBackground(bg(bgc, 18)); return t; }

    @Override protected void onCreate(Bundle b) { super.onCreate(b); sp = getSharedPreferences("d", 0); root = new FrameLayout(this); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); setContentView(root); home(); }
    @Override public void onBackPressed() { if (pending != null) { h.removeCallbacks(pending); pending = null; } ready = false; if (home) super.onBackPressed(); else home(); }
    boolean home;

    void home() {
        home = true; LinearLayout c = page(); c.addView(tv("🧠 تمرين العقل", 30, VI, true)); c.addView(tv("اختبارات قصيرة تقيس سرعة رد فعلك وذاكرتك، وتتحسن بالتكرار", 14, SUB, false));
        int rt = sp.getInt("rt", 0), dg = sp.getInt("dg", 0);
        TextView a = button("⚡ اختبار رد الفعل\nأفضل: " + (rt == 0 ? "-" : rt + " مللي ثانية"), CARD, TXT), d = button("🔢 ذاكرة الأرقام\nأفضل: " + (dg == 0 ? "-" : dg + " أرقام"), CARD, TXT);
        a.setOnClickListener(v -> reaction()); d.setOnClickListener(v -> digits(3)); c.addView(a, lp(24)); c.addView(d, lp(12));
        c.addView(tv("الأرقام تتأثر بسرعة شاشة الهاتف واللمس، فهي للمقارنة مع نفسك وليست قياساً طبياً.", 12, SUB, false), lp(20));
    }

    void reaction() {
        home = false; final LinearLayout c = page(); final TextView area = tv("استنى اللون الأخضر...\nواضغط بأسرع ما تقدر", 22, Color.WHITE, true); area.setGravity(Gravity.CENTER); area.setBackground(bg(RED, 28));
        c.addView(area, new LinearLayout.LayoutParams(-1, 0, 1)); final TextView back = button("رجوع", CARD, TXT); c.addView(back, lp(12)); back.setOnClickListener(v -> onBackPressed()); ready = false;
        final boolean[] waiting = {true};
        Runnable go = () -> { ready = true; startT = System.currentTimeMillis(); area.setBackground(bg(GRN, 28)); area.setText("اضغط الآن!"); }; pending = go; h.postDelayed(go, 1500 + rnd.nextInt(3500));
        area.setOnClickListener(v -> {
            if (!ready && pending != null) { h.removeCallbacks(pending); pending = null; area.setText("بدري! 😅\nاضغط لتحاول من جديد"); area.setOnClickListener(x -> reaction()); return; }
            if (ready) { int ms = (int) (System.currentTimeMillis() - startT); ready = false; pending = null; int best = sp.getInt("rt", 0); boolean nb = best == 0 || ms < best; if (nb) sp.edit().putInt("rt", ms).apply();
                area.setBackground(bg(Color.parseColor("#4338CA"), 28)); area.setText(ms + " مللي ثانية\n" + (ms < 250 ? "ممتاز ⚡" : ms < 350 ? "جيد 👍" : "عادي، حاول تاني") + (nb ? "\n🏆 رقم قياسي جديد" : "") + "\n\nاضغط للإعادة"); area.setOnClickListener(x -> reaction()); }
        });
    }

    void digits(final int n) {
        home = false; LinearLayout c = page(); StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) sb.append(rnd.nextInt(10)); final String num = sb.toString();
        c.addView(tv("المستوى: " + n + " أرقام", 15, SUB, true)); TextView big = tv(num, 52, VI, true); big.setGravity(Gravity.CENTER); big.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); big.setLetterSpacing(0.15f); c.addView(big, lp(70));
        c.addView(tv("احفظ الرقم... سيختفي بعد لحظات", 14, SUB, false), lp(16));
        pending = () -> { pending = null; ask(num); }; h.postDelayed(pending, 1000 + n * 600L);
    }

    void ask(final String num) {
        LinearLayout c = page(); c.addView(tv("اكتب الرقم اللي شفته", 20, TXT, true)); final EditText e = new EditText(this); e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setTextSize(30); e.setTextColor(TXT); e.setGravity(Gravity.CENTER); e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); e.setBackground(bg(CARD, 16)); c.addView(e, lp(30));
        TextView ok = button("تأكيد", VI, Color.BLACK); c.addView(ok, lp(16)); e.requestFocus();
        ok.setOnClickListener(v -> { int n = num.length(); if (e.getText().toString().trim().equals(num)) { digits(n + 1); } else { int best = sp.getInt("dg", 0); int got = n - 1; if (got > best) sp.edit().putInt("dg", got).apply();
            LinearLayout r = page(); r.addView(tv("❌ غلط", 26, RED, true)); r.addView(tv("الرقم كان: " + num + "\nوصلت لـ " + got + " أرقام" + (got > best ? "\n🏆 رقم قياسي جديد" : ""), 18, TXT, false), lp(14)); TextView re = button("حاول تاني", VI, Color.BLACK), hm = button("الرئيسية", CARD, TXT); r.addView(re, lp(24)); r.addView(hm, lp(10)); re.setOnClickListener(x -> digits(3)); hm.setOnClickListener(x -> home()); } });
    }
}
