package com.example.a9003_wine_junction.demo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a9003_wine_junction.R;
import com.example.a9003_wine_junction.data.EuclideanSimilarityCalculator;
import com.example.a9003_wine_junction.data.WineDbLoader;
import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.WineLabel;
import com.google.android.material.slider.Slider;

import java.io.IOException;
import java.util.List;

public class FlavorAdjustmentActivity extends AppCompatActivity {

    private Slider sliderFruit, sliderTannin, sliderAcidity, sliderBody, sliderSweetness, sliderOak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flavor_adjustment);

        sliderFruit = findViewById(R.id.slider_fruit);
        sliderTannin = findViewById(R.id.slider_tannin);
        sliderAcidity = findViewById(R.id.slider_acidity);
        sliderBody = findViewById(R.id.slider_body);
        sliderSweetness = findViewById(R.id.slider_sweetness);
        sliderOak = findViewById(R.id.slider_oak);

        DemoResult current = DemoResult.current;
        if (current != null && current.flavor != null) {
            sliderFruit.setValue(current.flavor.getFruitiness());
            sliderTannin.setValue(current.flavor.getTannin());
            sliderAcidity.setValue(current.flavor.getAcidity());
            sliderBody.setValue(current.flavor.getBody());
            sliderSweetness.setValue(current.flavor.getSweetness());
            sliderOak.setValue(current.flavor.getOak());
        }

        Button btnAdjust = findViewById(R.id.btn_do_adjust);
        btnAdjust.setOnClickListener(v -> performAdjustment());

        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());
    }

    private void performAdjustment() {
        FlavorProfile target = new FlavorProfile(
                (int) sliderFruit.getValue(),
                (int) sliderTannin.getValue(),
                (int) sliderAcidity.getValue(),
                (int) sliderBody.getValue(),
                (int) sliderSweetness.getValue(),
                (int) sliderOak.getValue()
        );

        try {
            List<WineLabel> exploratoryWines = WineDbLoader.fromAssets(this, "exploratory_wines.json");
            WineLabel bestMatch = findBestMatch(target, exploratoryWines);

            if (bestMatch != null) {
                Intent intent = new Intent(this, RecommendationActivity.class);
                intent.putExtra("RECOMMENDED_WINE_NAME", bestMatch.getWine().getName());
                startActivity(intent);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private WineLabel findBestMatch(FlavorProfile target, List<WineLabel> library) {
        EuclideanSimilarityCalculator calculator = new EuclideanSimilarityCalculator();
        WineLabel best = null;
        double minDistance = Double.MAX_VALUE;

        for (WineLabel label : library) {
            FlavorProfile fp = label.getFlavorProfile();
            if (fp != null) {
                double dist = calculator.distance(target, fp);
                if (dist < minDistance) {
                    minDistance = dist;
                    best = label;
                }
            }
        }
        return best;
    }
}
