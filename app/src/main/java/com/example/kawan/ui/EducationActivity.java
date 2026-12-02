package com.example.kawan.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.google.android.material.button.MaterialButton;

public class EducationActivity extends AppCompatActivity {

    private TextView[] bodies;
    private TextView[] arrows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_education);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        LinearLayout[] headers = new LinearLayout[]{
                findViewById(R.id.headerQ1),
                findViewById(R.id.headerQ2),
                findViewById(R.id.headerQ3),
                findViewById(R.id.headerQ4)
        };

        bodies = new TextView[]{
                findViewById(R.id.bodyQ1),
                findViewById(R.id.bodyQ2),
                findViewById(R.id.bodyQ3),
                findViewById(R.id.bodyQ4)
        };

        arrows = new TextView[]{
                findViewById(R.id.arrowQ1),
                findViewById(R.id.arrowQ2),
                findViewById(R.id.arrowQ3),
                findViewById(R.id.arrowQ4)
        };

        for (int i = 0; i < headers.length; i++) {
            final int index = i;
            headers[i].setOnClickListener(v -> toggleAccordion(index));
        }

        // Buka pertanyaan pertama secara default saat halaman dibuka
        toggleAccordion(0);
    }

    private void toggleAccordion(int selectedIndex) {
        boolean isAlreadyOpen = bodies[selectedIndex].getVisibility() == View.VISIBLE;

        // Tutup semua item terlebih dahulu
        for (int i = 0; i < bodies.length; i++) {
            bodies[i].setVisibility(View.GONE);
            arrows[i].setText("▼");
        }

        // Jika sebelumnya tertutup, buka item yang diklik
        if (!isAlreadyOpen) {
            bodies[selectedIndex].setVisibility(View.VISIBLE);
            arrows[selectedIndex].setText("▲");
        }
    }
}