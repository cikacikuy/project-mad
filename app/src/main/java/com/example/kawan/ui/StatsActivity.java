
package com.example.kawan.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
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
                    list = new java.util.ArrayList<>();
                }

                int total = list.size();

                tvTotal.setText(total + " laporan");

                layoutStatStatus.removeAllViews();
                layoutStatCategory.removeAllViews();

                // Statistik berdasarkan status
                for (String status : Konstanta.Status.SEMUA) {
                    int count = 0;

                    for (Report report : list) {
                        if (status.equals(report.status)) {
                            count++;
                        }
                    }

                    addStatRow(
                            layoutStatStatus,
                            status,
                            count,
                            total,
                            getColor(R.color.kawan_dark_green)
                    );
                }

                // Statistik berdasarkan kategori
                for (String category : Konstanta.Category.SEMUA) {
                    int count = 0;

                    for (Report report : list) {
                        if (category.equals(report.category)) {
                            count++;
                        }
                    }

                    addStatRow(
                            layoutStatCategory,
                            category,
                            count,
                            total,
                            0xFF6D8F7A
                    );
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
            int barColor
    ) {
        // Container untuk satu baris statistik
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.bottomMargin = dp(18);
        row.setLayoutParams(rowParams);

        // Bagian nama status dan jumlah laporan
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(14);
        tvLabel.setTextColor(getColor(R.color.kawan_text));

        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        header.addView(tvLabel, labelParams);

        int percentage = total > 0
                ? Math.round((count * 100f) / total)
                : 0;

        TextView tvCount = new TextView(this);
        tvCount.setText(count + " laporan  (" + percentage + "%)");
        tvCount.setTextSize(12);
        tvCount.setTextColor(getColor(R.color.kawan_dark_green));
        tvCount.setTypeface(null, android.graphics.Typeface.BOLD);

        header.addView(tvCount);

        row.addView(header);

        // Progress bar
        ProgressBar bar = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        bar.setMax(100);
        bar.setProgress(percentage);
        bar.setIndeterminate(false);

        bar.setProgressTintList(
                ColorStateList.valueOf(barColor)
        );

        bar.setProgressBackgroundTintList(
                ColorStateList.valueOf(0xFFE8EEE9)
        );

        LinearLayout.LayoutParams barParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(8)
                );

        barParams.topMargin = dp(8);

        row.addView(bar, barParams);

        container.addView(row);
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density
        );
    }
}
