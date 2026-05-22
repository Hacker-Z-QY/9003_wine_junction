package com.example.a9003_wine_junction.demo;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a9003_wine_junction.R;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.ui.view.FlavorRadarView;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

/**
 * Graphical result screen for the presentation demo.
 *
 * <p>Default view shows identity, the flavour hexagon, aromas (as a text list),
 * the tasting note and the Top-3 similar wines. Technical details -- trust level
 * and raw OCR text -- are hidden behind a "Developer Mode" toggle. Data is read
 * from {@link DemoResult#current}.
 */
public class DemoResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo_result);

        Button back = findViewById(R.id.btn_back);
        back.setOnClickListener(v -> finish());

        Button adjust = findViewById(R.id.btn_adjust);
        adjust.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, FlavorAdjustmentActivity.class);
            startActivity(intent);
        });

        LinearLayout devPanel = findViewById(R.id.ll_dev);
        SwitchMaterial devSwitch = findViewById(R.id.sw_dev);
        devSwitch.setOnCheckedChangeListener((b, checked) ->
                devPanel.setVisibility(checked ? View.VISIBLE : View.GONE));

        DemoResult result = DemoResult.current;
        if (result == null) {
            ((TextView) findViewById(R.id.tv_name)).setText("No result");
            return;
        }

        ((TextView) findViewById(R.id.tv_name)).setText(
                isBlank(result.name) ? "Unknown wine" : result.name);

        ((TextView) findViewById(R.id.tv_meta)).setText(buildMeta(result));

        FlavorRadarView radar = findViewById(R.id.radar);
        radar.setProfile(result.flavor);

        ((TextView) findViewById(R.id.tv_aromas)).setText(
                result.keywords.isEmpty() ? "-" : joinKeywords(result.keywords));

        ((TextView) findViewById(R.id.tv_note)).setText(
                isBlank(result.tastingNote) ? "-" : result.tastingNote);

        fillTop3(result.top3);

        // Developer-only details.
        ((TextView) findViewById(R.id.tv_trust)).setText(
                result.trust + "  " + stars(result.trust));
        ((TextView) findViewById(R.id.tv_ocr)).setText(
                isBlank(result.rawText) ? "-" : result.rawText.trim());
    }

    /** Public-facing meta: identity only (trust is in the developer panel). */
    private static String buildMeta(DemoResult r) {
        return "Producer: " + orDash(r.producer) + '\n'
                + "Region: " + orDash(r.region) + '\n'
                + "Vintage: " + (r.vintage > 0 ? r.vintage : "-") + '\n'
                + "Grape: " + orDash(r.grapeVariety);
    }

    /** Maps a trust level name to its star rating. */
    private static String stars(String trust) {
        int rank;
        try {
            rank = TrustLevel.valueOf(trust).getRank();
        } catch (RuntimeException e) {
            rank = 0;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < rank ? '★' : '☆'); // filled / empty star
        }
        return sb.toString();
    }

    private void fillTop3(List<String> top3) {
        LinearLayout container = findViewById(R.id.ll_top3);
        container.removeAllViews();
        if (top3 == null || top3.isEmpty()) {
            container.addView(makeRow("(no recommendations)"));
            return;
        }
        int i = 1;
        for (String line : top3) {
            container.addView(makeRow(i++ + ". " + line));
        }
    }

    private TextView makeRow(String text) {
        TextView tv = new TextView(this);
        tv.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        tv.setText(text);
        tv.setTextSize(16f);
        tv.setTextColor(0xFF4A3333);
        tv.setGravity(Gravity.START);
        int pad = (int) (getResources().getDisplayMetrics().density * 4);
        tv.setPadding(0, pad, 0, pad);
        return tv;
    }

    private static String joinKeywords(List<String> keywords) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keywords.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(keywords.get(i));
        }
        return sb.toString();
    }

    private static String orDash(String s) {
        return isBlank(s) ? "-" : s;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
