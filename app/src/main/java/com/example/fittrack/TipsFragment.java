package com.example.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class TipsFragment extends Fragment {

    private static final String ARG_CATEGORY = "arg_category";

    public static TipsFragment newInstance(String categoryKey) {
        TipsFragment fragment = new TipsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, categoryKey);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tips, container, false);

        TextView tvCategory = view.findViewById(R.id.tvTipsCategory);
        TextView tvNote = view.findViewById(R.id.tvTipsNote);
        TextView tvList = view.findViewById(R.id.tvTipsList);

        String category = getArguments() != null ? getArguments().getString(ARG_CATEGORY) : null;
        int arrayRes = R.array.tips_normal;
        String label = getString(R.string.cat_normal);

        if (category == null || category.trim().isEmpty()) {
            tvNote.setText(R.string.tips_empty_notice);
        } else {
            tvNote.setText("");
            if ("Underweight".equals(category)) {
                arrayRes = R.array.tips_underweight;
                label = getString(R.string.cat_underweight);
            } else if ("Overweight".equals(category)) {
                arrayRes = R.array.tips_overweight;
                label = getString(R.string.cat_overweight);
            } else if ("Obese".equals(category)) {
                arrayRes = R.array.tips_obese;
                label = getString(R.string.cat_obese);
            }
        }

        tvCategory.setText(label);
        String[] tips = getResources().getStringArray(arrayRes);
        StringBuilder sb = new StringBuilder();
        for (String tip : tips) {
            sb.append(tip).append("\n\n");
        }
        tvList.setText(sb.toString().trim());

        return view;
    }
}