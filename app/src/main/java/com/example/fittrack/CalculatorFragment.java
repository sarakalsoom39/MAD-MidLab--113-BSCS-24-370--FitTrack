package com.example.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class CalculatorFragment extends Fragment {

    private static final String STATE_NAME = "state_name";
    private static final String STATE_AGE = "state_age";
    private static final String STATE_HEIGHT = "state_height";
    private static final String STATE_WEIGHT = "state_weight";
    private static final String STATE_GENDER_ID = "state_gender_id";
    private static final String STATE_ACTIVITY_POS = "state_activity_pos";

    private EditText etName, etAge, etHeight, etWeight;
    private RadioGroup rgGender;
    private Spinner spActivity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        etName = view.findViewById(R.id.etName);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        rgGender = view.findViewById(R.id.rgGender);
        spActivity = view.findViewById(R.id.spActivity);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.activity_levels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spActivity.setAdapter(adapter);

        if (savedInstanceState != null) {
            etName.setText(savedInstanceState.getString(STATE_NAME, ""));
            etAge.setText(savedInstanceState.getString(STATE_AGE, ""));
            etHeight.setText(savedInstanceState.getString(STATE_HEIGHT, ""));
            etWeight.setText(savedInstanceState.getString(STATE_WEIGHT, ""));
            int genderId = savedInstanceState.getInt(STATE_GENDER_ID, -1);
            if (genderId != -1) {
                rgGender.check(genderId);
            }
            spActivity.setSelection(savedInstanceState.getInt(STATE_ACTIVITY_POS, 0));
        }

        Button btnCalculate = view.findViewById(R.id.btnCalculate);
        Button btnReset = view.findViewById(R.id.btnReset);

        btnCalculate.setOnClickListener(v -> validateAndCalculate());
        btnReset.setOnClickListener(v -> confirmReset());

        return view;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (etName != null) {
            outState.putString(STATE_NAME, etName.getText().toString());
            outState.putString(STATE_AGE, etAge.getText().toString());
            outState.putString(STATE_HEIGHT, etHeight.getText().toString());
            outState.putString(STATE_WEIGHT, etWeight.getText().toString());
            outState.putInt(STATE_GENDER_ID, rgGender.getCheckedRadioButtonId());
            outState.putInt(STATE_ACTIVITY_POS, spActivity.getSelectedItemPosition());
        }
    }

    private void validateAndCalculate() {
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.err_name_required));
            etName.requestFocus();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 5 || age > 100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            etAge.setError(getString(R.string.err_age_range));
            etAge.requestFocus();
            return;
        }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            new AlertDialog.Builder(requireContext())
                    .setMessage(R.string.err_gender_required)
                    .setPositiveButton(R.string.dialog_ok, null)
                    .show();
            return;
        }

        double heightCm, weightKg;
        try {
            heightCm = Double.parseDouble(heightStr);
            if (heightCm < 50 || heightCm > 250) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            etHeight.setError(getString(R.string.err_height_range));
            etHeight.requestFocus();
            return;
        }

        try {
            weightKg = Double.parseDouble(weightStr);
            if (weightKg < 10 || weightKg > 300) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            etWeight.setError(getString(R.string.err_weight_range));
            etWeight.requestFocus();
            return;
        }

        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);

        String categoryKey;
        String categoryLabel;
        if (bmi < 18.5) {
            categoryKey = "Underweight";
            categoryLabel = getString(R.string.cat_underweight);
        } else if (bmi < 25.0) {
            categoryKey = "Normal";
            categoryLabel = getString(R.string.cat_normal);
        } else if (bmi < 30.0) {
            categoryKey = "Overweight";
            categoryLabel = getString(R.string.cat_overweight);
        } else {
            categoryKey = "Obese";
            categoryLabel = getString(R.string.cat_obese);
        }

        double minHealthy = 18.5 * heightM * heightM;
        double maxHealthy = 24.9 * heightM * heightM;

        String activity = spActivity.getSelectedItem().toString();
        double waterMl = weightKg * 35.0 + ("High".equals(activity) ? 500.0 : 0.0);
        double waterLiters = waterMl / 1000.0;

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).setLastCalculation(name, categoryKey);
        }

        Intent intent = new Intent(requireContext(), ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_NAME, name);
        intent.putExtra(ResultActivity.EXTRA_BMI, String.format(Locale.US, "%.1f", bmi));
        intent.putExtra(ResultActivity.EXTRA_CATEGORY_KEY, categoryKey);
        intent.putExtra(ResultActivity.EXTRA_CATEGORY_LABEL, categoryLabel);
        intent.putExtra(ResultActivity.EXTRA_MIN_WEIGHT, String.format(Locale.US, "%.1f", minHealthy));
        intent.putExtra(ResultActivity.EXTRA_MAX_WEIGHT, String.format(Locale.US, "%.1f", maxHealthy));
        intent.putExtra(ResultActivity.EXTRA_WATER_LITERS, String.format(Locale.US, "%.2f", waterLiters));
        startActivity(intent);
    }

    private void confirmReset() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.reset_dialog_title)
                .setMessage(R.string.reset_dialog_msg)
                .setPositiveButton(R.string.dialog_yes, (d, w) -> {
                    etName.setText("");
                    etAge.setText("");
                    etHeight.setText("");
                    etWeight.setText("");
                    rgGender.clearCheck();
                    spActivity.setSelection(0);
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }
}