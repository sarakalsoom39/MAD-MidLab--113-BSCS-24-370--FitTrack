package com.example.fittrack;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);

        TextView tvPurpose = view.findViewById(R.id.tvAboutPurpose);
        TextView tvDisclaimer = view.findViewById(R.id.tvAboutDisclaimer);
        Button btnWho = view.findViewById(R.id.btnWhoGuide);
        Button btnCall = view.findViewById(R.id.btnCallEmergency);

        tvPurpose.setText(R.string.about_purpose);
        tvDisclaimer.setText(R.string.about_disclaimer);

        btnWho.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.who_bmi_url)));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(requireContext(), R.string.err_intent_failed, Toast.LENGTH_SHORT).show();
            }
        });

        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + getString(R.string.emergency_number)));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(requireContext(), R.string.err_intent_failed, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}