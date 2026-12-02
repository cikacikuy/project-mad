package com.example.kawan.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.LinkedHashMap;
import java.util.Map;

public class StatsActivity extends AppCompatActivity {

    private TextView tvTotal;
    private LinearLayout categoryContainer, statusContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        tvTotal = findViewById(R.id.tvTotal);
        categoryContainer = findViewById(R.id.categoryContainer);
        statusContainer = findViewById(R.id.statusContainer);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        muatData();
    }

    private void muatData() {
        FirebaseFirestore.getInstance().collection("reports").get()
                .addOnSuccessListener(snap -> {
                    Map<String, Integer> perKategori = awal(Konstanta.Category.SEMUA);
                    Map<String, Integer> perStatus = awal(Konstanta.Status.SEMUA);

                    int total = 0;
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Report r = d.toObject(Report.class);
                        if (r == null) continue;
                        total++;
                        tambah(perKategori, r.category);
                        tambah(perStatus, r.status);
                    }

                    tvTotal.setText(total == 0
                            ? "Belum ada laporan."
                            : "Total laporan: " + total);
                    tampilkan(categoryContainer, perKategori, total);
                    tampilkan(statusContainer, perStatus, total);
                })
                .addOnFailureListener(e -> tvTotal.setText(
                        "Gagal memuat statistik. Halaman ini hanya untuk "
                                + "Guru BK, pastikan kamu login sebagai BK."));
    }

    // Siapkan semua kunci dengan nilai 0, urutan sesuai Konstanta
    private Map<String, Integer> awal(String[] kunciKunci) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String k : kunciKunci) map.put(k, 0);
        return map;
    }

    private void tambah(Map<String, Integer> map, String kunci) {
        if (kunci == null || !map.containsKey(kunci)) kunci = "Lainnya";
        Integer sekarang = map.get(kunci);
        map.put(kunci, sekarang == null ? 1 : sekarang + 1);
    }

    private void tampilkan(LinearLayout wadah, Map<String, Integer> data, int total) {
        wadah.removeAllViews();
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            // baris "Lainnya" disembunyikan kalau kosong
            if (e.getKey().equals("Lainnya") && e.getValue() == 0) continue;

            View baris = LayoutInflater.from(this)
                    .inflate(R.layout.item_stat_row, wadah, false);
            ((TextView) baris.findViewById(R.id.tvLabel)).setText(e.getKey());
            ((TextView) baris.findViewById(R.id.tvCount))
                    .setText(String.valueOf(e.getValue()));
            ProgressBar pb = baris.findViewById(R.id.pbBar);
            pb.setMax(Math.max(total, 1));
            pb.setProgress(e.getValue());
            wadah.addView(baris);
        }
    }
}