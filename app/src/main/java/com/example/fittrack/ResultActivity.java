package com.example.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_BMI = "extra_bmi";
    public static final String EXTRA_CATEGORY_KEY = "extra_category_key";
    public static final String EXTRA_CATEGORY_LABEL = "extra_category_label";
    public static final String EXTRA_MIN_WEIGHT = "extra_min_weight";
    public static final String EXTRA_MAX_WEIGHT = "extra_max_weight";
    public static final String EXTRA_WATER_LITERS = "extra_water_liters";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        Intent intent = getIntent();
        String name = intent.getStringExtra(EXTRA_NAME);
        String bmi = intent.getStringExtra(EXTRA_BMI);
        String categoryKey = intent.getStringExtra(EXTRA_CATEGORY_KEY);
        String categoryLabel = intent.getStringExtra(EXTRA_CATEGORY_LABEL);
        String minW = intent.getStringExtra(EXTRA_MIN_WEIGHT);
        String maxW = intent.getStringExtra(EXTRA_MAX_WEIGHT);
        String waterL = intent.getStringExtra(EXTRA_WATER_LITERS);

        TextView tvName = findViewById(R.id.tvResultName);
        TextView tvBmi = findViewById(R.id.tvResultBmi);
        TextView tvCategory = findViewById(R.id.tvResultCategory);
        TextView tvRange = findViewById(R.id.tvHealthyRange);
        TextView tvWater = findViewById(R.id.tvWaterIntake);

        tvName.setText(name);
        tvBmi.setText(getString(R.string.label_bmi_format, bmi));
        tvCategory.setText(getString(R.string.label_category_format, categoryLabel));
        tvRange.setText(getString(R.string.label_healthy_range, minW, maxW));
        tvWater.setText(getString(R.string.label_water_intake, waterL));

        int colorRes = R.color.bmi_normal;
        if ("Underweight".equals(categoryKey)) {
            colorRes = R.color.bmi_underweight;
        } else if ("Overweight".equals(categoryKey)) {
            colorRes = R.color.bmi_overweight;
        } else if ("Obese".equals(categoryKey)) {
            colorRes = R.color.bmi_obese;
        }

        int color = ContextCompat.getColor(this, colorRes);
        tvBmi.setTextColor(color);
        tvCategory.setTextColor(color);

        Button btnTips = findViewById(R.id.btnHealthTips);
        Button btnShare = findViewById(R.id.btnShareResult);
        Button btnRecalc = findViewById(R.id.btnRecalculate);

        btnTips.setOnClickListener(v -> {
            Intent backIntent = new Intent(this, MainActivity.class);
            backIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(backIntent);
            finish();
        });

        btnShare.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_bmi_format, bmi, categoryLabel));
            startActivity(Intent.createChooser(share, getString(R.string.btn_share_result)));
        });

        btnRecalc.setOnClickListener(v -> finish());
    }
}