package com.apksahl.waqt;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

import java.util.Calendar;

/** حاسبة الوقت — APKSahl. فارق التوقيت بين وقتين، المدة بين تاريخين، وإضافة/طرح مدة على وقت. */
public class MainActivity extends Activity {
    private Ui u;
    private final int c1 = 0xFF7A4B1E, c2 = 0xFFC98B4B;
    private int mode = 0;
    private TextView[] chips = new TextView[3];
    private final String[][] TITLES = {{"فارق الوقت", "المدة بين تاريخين", "أضف مدة إلى وقت"}};
    private final String[] names = {"فارق الوقت", "بين تاريخين", "إضافة مدة"};
    private TextView lab1, lab2, lab3, lab4, big, sub, hint;
    private EditText f1, f2, f3, f4;
    private LinearLayout out, res, g3, g4;
    private final TextView[] vals = new TextView[4];
    private final String[] keys = {"بصيغة ساعات:دقائق", "بالساعات العشرية", "أيام", "أسابيع وأيام"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "حاسبة الوقت", "كم ساعة عملت اليوم؟ كم يوماً بين موعدين؟ وكم تصبح الساعة إذا أضفت ساعتين و45 دقيقة؟", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        LinearLayout tabs = u.row();
        tabs.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            chips[i] = u.chip(names[i], i == 0, c1);
            chips[i].setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.setMarginEnd(u.dp(6));
            tabs.addView(chips[i], lp);
            chips[i].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { mode = idx; sync(); } });
        }
        card.addView(tabs, u.match(0));

        lab1 = u.label(""); card.addView(lab1, u.match(14)); f1 = u.input("", false); card.addView(f1, u.match(4));
        lab2 = u.label(""); card.addView(lab2, u.match(10)); f2 = u.input("", false); card.addView(f2, u.match(4));
        g3 = u.col(); lab3 = u.label(""); g3.addView(lab3, u.match(10)); f3 = u.input("", true); g3.addView(f3, u.match(4)); card.addView(g3);
        g4 = u.col(); lab4 = u.label(""); g4.addView(lab4, u.match(10)); f4 = u.input("", true); g4.addView(f4, u.match(4)); card.addView(g4);

        hint = u.tv("", 12.5f, u.muted, false);
        card.addView(hint, u.match(10));
        TextView btn = u.button("احسب", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(0xFF2B1B0C, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("النتيجة", 13, 0xFFEBC77E, true));
        big = u.tv("", 30, 0xFFFFFFFF, true);
        out.addView(big, u.match(4));
        sub = u.tv("", 13.5f, 0xFFF6D58E, true);
        out.addView(sub, u.match(6));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("تفاصيل إضافية", 16, u.ink, true));
        res.addView(u.divider());
        for (int i = 0; i < 4; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 13.5f, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14, u.ink, true);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.setVisibility(View.GONE);
        body.addView(res);

        sync();
        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void sync() {
        for (int i = 0; i < 3; i++) {
            boolean on = i == mode;
            chips[i].setTextColor(on ? 0xFFFFFFFF : u.ink);
            chips[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
            chips[i].setBackground(on ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        }
        hint.setTextColor(u.muted);
        out.setVisibility(View.GONE); res.setVisibility(View.GONE);
        if (mode == 0) {
            lab1.setText("وقت البداية (ساعة:دقيقة)"); f1.setHint("08:30"); f1.setText("08:30");
            lab2.setText("وقت النهاية (ساعة:دقيقة)"); f2.setHint("16:45"); f2.setText("16:45");
            g3.setVisibility(View.GONE); g4.setVisibility(View.GONE);
            hint.setText("مثال: من 08:30 صباحاً إلى 16:45 مساءً = 8 ساعات و15 دقيقة.");
        } else if (mode == 1) {
            lab1.setText("التاريخ الأول (يوم-شهر-سنة أو سنة-شهر-يوم)"); f1.setHint("2027-01-01"); f1.setText("2027-01-01");
            lab2.setText("التاريخ الثاني"); f2.setHint("01-03-2027"); f2.setText("01-03-2027");
            g3.setVisibility(View.GONE); g4.setVisibility(View.GONE);
            hint.setText("أمثلة: 2027-01-01 أو 01-03-2027 أو 1/3/2027.");
        } else {
            lab1.setText("الوقت (ساعة:دقيقة)"); f1.setHint("09:00"); f1.setText("09:00");
            lab2.setText("عدد الساعات (يمكن أن يكون سالباً للطرح)"); f2.setText("2"); f2.setHint("2");
            g3.setVisibility(View.VISIBLE); g4.setVisibility(View.GONE);
            lab3.setText("عدد الدقائق");
            f3.setText("45");
            f3.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            hint.setText("مثال: 09:00 + 2 ساعة و45 دقيقة = 11:45. استخدم الساعات السالبة للرجوع إلى الخلف.");
        }
    }

    /** "8:30" → 510 دقيقة، أو -1 عند الخطأ. */
    private int hm(String s) {
        if (s == null) return -1;
        String t = s.trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= 0x0660 && c <= 0x0669) c = (char) ('0' + (c - 0x0660));
            sb.append(c);
        }
        t = sb.toString().replace('٬', ' ').replace('،', ' ').trim();
        String[] p = t.split("[:\\u061B\\s.]+");
        if (p.length == 1 && p[0].length() == 4) { p = new String[]{p[0].substring(0, 2), p[0].substring(2)}; }
        if (p.length != 2) return -1;
        try {
            int h = Integer.parseInt(p[0].trim()), m = Integer.parseInt(p[1].trim());
            if (h < 0 || h > 47 || m < 0 || m > 59) return -1;
            return h * 60 + m;
        } catch (Exception e) { return -1; }
    }

    private String fmt(int mins) {
        int m = ((mins % 1440) + 1440) % 1440;
        return String.format(java.util.Locale.US, "%02d:%02d", m / 60, m % 60);
    }

    private Calendar parseDate(String s) {
        if (s == null) return null;
        String t = s.trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= 0x0660 && c <= 0x0669) c = (char) ('0' + (c - 0x0660));
            sb.append(c);
        }
        String[] p = sb.toString().trim().split("[-/.\\s]+");
        if (p.length != 3) return null;
        try {
            int a = Integer.parseInt(p[0]), b = Integer.parseInt(p[1]), c = Integer.parseInt(p[2]);
            int y, m, d;
            if (p[0].length() == 4) { y = a; m = b; d = c; } else { d = a; m = b; y = c; }
            Calendar cal = Calendar.getInstance(); cal.setLenient(false); cal.clear();
            cal.set(y, m - 1, d, 12, 0, 0);
            cal.getTimeInMillis();
            return cal;
        } catch (Exception e) { return null; }
    }

    private void calc() {
        hint.setTextColor(u.muted);
        if (mode == 0) {
            int a = hm(f1.getText().toString()), b = hm(f2.getText().toString());
            if (a < 0 || b < 0) { hint.setText("اكتب الوقت بصيغة ساعة:دقيقة مثل 08:30."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
            int d = b - a; boolean next = d < 0; if (next) d += 1440;
            big.setText((d / 60) + " ساعة و" + (d % 60) + " دقيقة");
            sub.setText(next ? "المدة تمتد إلى اليوم التالي (عبور منتصف الليل)" : "من " + fmt(a) + " إلى " + fmt(b));
            vals[0].setText(String.format(java.util.Locale.US, "%02d:%02d", d / 60, d % 60));
            vals[1].setText(Ui.num(d / 60.0, 2) + " ساعة");
            vals[2].setText(Ui.num(d / 1440.0, 3) + " يوم");
            vals[3].setText("= " + (d / 7) + " أسبوع و" + (d % 7) + " يوم (إن كانت أيام عمل: " + Ui.num(d / 60.0, 2) + " ساعة)");
        } else if (mode == 1) {
            Calendar a = parseDate(f1.getText().toString()), b = parseDate(f2.getText().toString());
            if (a == null || b == null) { hint.setText("اكتب التاريخ بصيغة 2027-01-01 أو 01-03-2027."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
            long d = Math.round((b.getTimeInMillis() - a.getTimeInMillis()) / 86400000.0);
            boolean neg = d < 0; long ad = Math.abs(d);
            boolean ordered = a.before(b);
            big.setText((neg ? "سالب " : "") + Ui.ints(ad) + " يوم");
            sub.setText(ordered ? "من " + f1.getText().toString().trim() + " إلى " + f2.getText().toString().trim() : "التاريخ الثاني قبل الأول — المدة بالسالب");
            vals[0].setText(Ui.ints(ad * 24) + " ساعة");
            vals[1].setText(Ui.ints(ad) + " يوم");
            vals[2].setText(Ui.ints(ad / 7) + " أسبوع و" + (ad % 7) + " يوم");
            vals[3].setText(Ui.ints(ad * 1440) + " دقيقة");
        } else {
            int a = hm(f1.getText().toString());
            double hh = Ui.parse(f2.getText().toString());
            String ds = f3.getText().toString().trim();
            double mmv = ds.isEmpty() ? 0 : Ui.parse(ds);
            if (a < 0 || Double.isNaN(hh) || Double.isNaN(mmv)) { hint.setText("أدخل الوقت بصيغة 09:00 والساعات والدقائق بالأرقام."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
            int totalAdd = (int) Math.round(hh * 60 + mmv);
            int r = ((a + totalAdd) % 1440 + 1440) % 1440;
            int dayShift = Math.floorDiv(a + totalAdd, 1440);
            big.setText(fmt(a + totalAdd));
            sub.setText("الوقت الأصلي " + fmt(a) + (totalAdd >= 0 ? " + " : " − ") + Math.abs(totalAdd) / 60 + " ساعة و" + Math.abs(totalAdd) % 60 + " دقيقة" + (dayShift > 0 ? " (اليوم التالي)" : dayShift < 0 ? " (اليوم السابق)" : " (نفس اليوم)"));
            vals[0].setText(Ui.ints(Math.abs(totalAdd)) + " دقيقة");
            vals[1].setText(Ui.num(totalAdd / 60.0, 2) + " ساعة");
            vals[2].setText(dayShift > 0 ? "+" + dayShift + " يوم" : dayShift < 0 ? dayShift + " يوم" : "نفس اليوم");
            vals[3].setText("الوقت الناتج بصيغة 24 ساعة: " + fmt(a + totalAdd));
        }
        out.setVisibility(View.VISIBLE); res.setVisibility(View.VISIBLE);
    }
}
