package com.spicy.gameboost;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private TextView report;
    private static final String REPORT =
        "/data/adb/modules/spicy_game_boost/reports/latest_report.txt";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setBackgroundColor(Color.rgb(12, 15, 22));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);
        TextView title = new TextView(this);
        title.setText("SPICY GAME BOOST V9");
        title.setTextColor(Color.WHITE);
        title.setTextSize(23);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText("COMPETITIVE EDITION  •  DEVICE REPORTS");
        sub.setTextColor(Color.rgb(255, 92, 70));
        sub.setTextSize(12);
        sub.setPadding(0, 8, 0, 18);
        root.addView(sub);

        Button refresh = new Button(this);
        refresh.setText("GENERATE / REFRESH REPORT");
        root.addView(refresh);
        report = new TextView(this);
        report.setTextColor(Color.rgb(225, 230, 238));
        report.setTextSize(13);
        report.setPadding(0, 18, 0, 20);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(report);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        refresh.setOnClickListener(v -> loadReport());
        loadReport();
    }

    private void loadReport() {
        report.setText("Checking root access and reading latest report...");
        new Thread(() -> {
            StringBuilder out = new StringBuilder();
            try {
                Process p = new ProcessBuilder("su", "-c",
                    "if [ -x /data/adb/modules/spicy_game_boost/report.sh ]; then " +
                    "/data/adb/modules/spicy_game_boost/report.sh; " +
                    "else cat " + REPORT + "; fi").redirectErrorStream(true).start();
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line;
                while ((line = r.readLine()) != null) out.append(line).append('\n');
                int code = p.waitFor();
                if (code != 0) out.append("\nRoot command exited with code ").append(code);
            } catch (Exception e) {
                out.append("Unable to read report. Confirm Magisk root permission and that ")
                   .append("SPICY GAME BOOST V9 is installed.\n\n").append(e.toString());
            }
            final String text = out.length() == 0 ? "No report data returned." : out.toString();
            runOnUiThread(() -> report.setText(text));
        }).start();
    }
}
