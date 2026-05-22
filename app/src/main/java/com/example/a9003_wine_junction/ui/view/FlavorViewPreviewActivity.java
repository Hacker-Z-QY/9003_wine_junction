package com.example.a9003_wine_junction.ui.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a9003_wine_junction.R;
import com.example.a9003_wine_junction.model.FlavorProfile;

/**
 * Preview screen for {@link FlavorRadarView} and {@link FlavorWheelView}, for manual
 * visual checking on a device. Cycles through sample profiles, including one with a
 * value above 10 to prove the radar scale is not hard-coded.
 *
 * <p>Demo branch only; not part of the production navigation.
 */
public class FlavorViewPreviewActivity extends AppCompatActivity {

    private static final String[] SAMPLE_NAMES = {
            "Barossa Shiraz", "Yarra Chardonnay", "Out-of-range demo (>10)"
    };

    private static final FlavorProfile[] SAMPLES = {
            new FlavorProfile(8, 7, 5, 8, 4, 6),   // Shiraz
            new FlavorProfile(6, 1, 8, 5, 3, 3),   // Chardonnay
            // FlavorProfile clamps to 10, so pass raw values straight to the radar
            // below to exercise the auto-expanding scale.
            new FlavorProfile(),
    };

    private static final float[] OUT_OF_RANGE = {12, 7, 5, 14, 4, 6};

    private int index = 0;

    private TextView nameView;
    private FlavorRadarView radar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flavor_preview);

        nameView = findViewById(R.id.tv_sample_name);
        radar = findViewById(R.id.radar);

        Button next = findViewById(R.id.btn_next_sample);
        next.setOnClickListener(v -> {
            index = (index + 1) % SAMPLE_NAMES.length;
            showSample();
        });

        showSample();
    }

    private void showSample() {
        nameView.setText(SAMPLE_NAMES[index]);
        if (index == 2) {
            // Raw values above 10: the radar expands its scale instead of clipping.
            radar.setValues(OUT_OF_RANGE);
        } else {
            radar.setProfile(SAMPLES[index]);
        }
    }
}
