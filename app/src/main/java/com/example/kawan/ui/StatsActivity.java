package com.example.kawan.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.BkRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class StatsActivity extends AppCompatActivity {

    private TextView tvTotal;
    private ProgressBar progress;
    private LinearLayout layoutStatStatus, layoutStatCategory;

    private final BkRepository bkRepo = new BkRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        tvTotal = findViewById(R.id.tvTotal);
        progress = findViewById(R.id.progress);

        layoutStatStatus = findViewById(R.id.layoutStatStatus);
        layoutStatCategory = findViewById(R.id.layoutStatCategory);

        btnBack.setOnClickListener(v -> finish());

        loadStats();
    }

    private void loadStats() {
        progress.setVisibility(View.VISIBLE);

        bkRepo.getAllReports(new Callback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> list) {
                progress.setVisibility(View.GONE);

                if (list == null) {
                    list = new ArrayList<>();
                }

                int total = list.size();
                tvTotal.setText(total + " laporan");

                layoutStatStatus.removeAllViews();
                layoutStatCategory.removeAllViews();

                // Statistik berdasarkan status (Biru, Amber, Ungu, Hijau)
                for (String status : Konstanta.Status.SEMUA) {
                    int count = 0;
                    for (Report report : list) {
                        if (status.equals(report.status)) {
                            count++;
                        }
                    }
                    addStatRow(layoutStatStatus, status, count, total, true);
                }

                // Statistik berdasarkan kategori (Coral, Oranye, Toska, Indigo, Pink)
                for (String category : Konstanta.Category.SEMUA) {
                    int count = 0;
                    for (Report report : list) {
                        if (category.equals(report.category)) {
                            count++;
                        }
                    }
                    addStatRow(layoutStatCategory, category, count, total, false);
                }
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(
                        StatsActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void addStatRow(
            LinearLayout container,
            String label,
            int count,
            int total,
            boolean isStatus
    ) {
        int percentage = total > 0
                ? Math.round((count * 100f) / total)
                : 0;

        // Tentukan warna utama & warna track pastel
        String mainHex;
        String trackHex;
        String key = label == null ? "" : label.toLowerCase();

        if (isStatus) {
            if (key.contains("diterima")) {
                mainHex = "#0284C7"; // Biru
                trackHex = "#E0F2FE";
            } else if (key.contains("diproses")) {
                mainHex = "#D97706"; // Kuning-Amber
                trackHex = "#FEF3C7";
            } else if (key.contains("ditindaklanjuti")) {
                mainHex = "#7C3AED"; // Ungu
                trackHex = "#F3E8FF";
            } else {
                mainHex = "#16A34A"; // Hijau (Selesai)
                trackHex = "#DCFCE7";
            }
        } else {
            if (key.contains("fisik")) {
                mainHex = "#E11D48"; // Merah-Coral
                trackHex = "#FFE4E6";
            } else if (key.contains("verbal")) {
                mainHex = "#EA580C"; // Oranye
                trackHex = "#FFEDD5";
            } else if (key.contains("sosial")) {
                mainHex = "#0D9488"; // Toska
                trackHex = "#CCFBF1";
            } else if (key.contains("siber") || key.contains("cyber")) {
                mainHex = "#4F46E5"; // Indigo
                trackHex = "#E0E7FF";
            } else {
                mainHex = "#DB2777"; // Pink
                trackHex = "#FCE7F3";
            }
        }

        int mainColor = Color.parseColor(mainHex);
        int trackColor = Color.parseColor(trackHex);

        // Container untuk satu baris statistik
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rowParams.bottomMargin = dp(16);
        row.setLayoutParams(rowParams);

        // Baris atas: titik warna + nama status/kategori + jumlah laporan
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(this);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(10), dp(10));
        dotParams.rightMargin = dp(8);
        dot.setLayoutParams(dotParams);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(mainColor);
        dot.setBackground(dotBg);
        header.addView(dot);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(14);
        tvLabel.setTextColor(Color.parseColor("#14532D"));
        tvLabel.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        header.addView(tvLabel, labelParams);

        TextView tvCount = new TextView(this);
        tvCount.setText(count + " laporan (" + percentage + "%)");
        tvCount.setTextSize(12);
        tvCount.setTextColor(mainColor);
        tvCount.setTypeface(null, Typeface.BOLD);
        header.addView(tvCount);

        row.addView(header);

        // Custom Rounded Progress Bar
        FrameLayout track = new FrameLayout(this);
        LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(10)
        );
        trackParams.topMargin = dp(7);
        track.setLayoutParams(trackParams);

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(trackColor);
        trackBg.setCornerRadius(dp(5));
        track.setBackground(trackBg);

        if (percentage > 0) {
            LinearLayout fillWrapper = new LinearLayout(this);
            fillWrapper.setOrientation(LinearLayout.HORIZONTAL);
            fillWrapper.setWeightSum(100f);
            fillWrapper.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            View fill = new View(this);
            fill.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    percentage
            ));
            GradientDrawable fillBg = new GradientDrawable();
            fillBg.setColor(mainColor);
            fillBg.setCornerRadius(dp(5));
            fill.setBackground(fillBg);

            fillWrapper.addView(fill);
            track.addView(fillWrapper);
        }

        row.addView(track);
        container.addView(row);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}