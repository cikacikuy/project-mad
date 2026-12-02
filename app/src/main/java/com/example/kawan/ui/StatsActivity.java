package com.example.kawan.ui;

import android.os.Bundle;
import android.view.View;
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

    private TextView tvTotal, tvStatStatus, tvStatCategory;
    private ProgressBar progress;
    private final BkRepository bkRepo = new BkRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        tvTotal = findViewById(R.id.tvTotal);
        tvStatStatus = findViewById(R.id.tvStatStatus);
        tvStatCategory = findViewById(R.id.tvStatCategory);
        progress = findViewById(R.id.progress);

        btnBack.setOnClickListener(v -> finish());
        loadStats();
    }

    private void loadStats() {
        progress.setVisibility(View.VISIBLE);
        bkRepo.getAllReports(new Callback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> list) {
                progress.setVisibility(View.GONE);
                tvTotal.setText("Total seluruh laporan masuk: " + list.size() + " laporan");

                StringBuilder sbStatus = new StringBuilder();
                for (String st : Konstanta.Status.SEMUA) {
                    int count = 0;
                    for (Report r : list) if (st.equals(r.status)) count++;
                    sbStatus.append("• ").append(st).append(": ").append(count).append(" laporan\n");
                }
                tvStatStatus.setText(sbStatus.toString().trim());

                StringBuilder sbCat = new StringBuilder();
                for (String cat : Konstanta.Category.SEMUA) {
                    int count = 0;
                    for (Report r : list) if (cat.equals(r.category)) count++;
                    sbCat.append("• ").append(cat).append(": ").append(count).append(" laporan\n");
                }
                tvStatCategory.setText(sbCat.toString().trim());
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(StatsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}