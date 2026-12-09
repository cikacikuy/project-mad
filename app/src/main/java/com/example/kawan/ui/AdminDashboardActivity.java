package com.example.kawan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.model.Konstanta;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    private static final String SCHOOL_ID = "sma-bintang-utama";

    private final AuthRepository authRepo = new AuthRepository();
    private TextView tvTotalBk, tvPendingReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvTotalBk = findViewById(R.id.tvTotalBk);
        tvPendingReports = findViewById(R.id.tvPendingReports);

        MaterialButton btnTambahBk = findViewById(R.id.btnTambahBk);
        MaterialButton btnStatsAdmin = findViewById(R.id.btnStatsAdmin);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnTambahBk.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AddBkAccountActivity.class
            );
            startActivity(intent);
        });

        btnStatsAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    StatsActivity.class
            );
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Keluar dari Akun?")
                    .setMessage("Anda perlu masuk kembali untuk mengelola akun Guru BK/Pendamping dan ringkasan sistem.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Keluar", (dialog, which) -> {
                        authRepo.logout();

                        Intent intent = new Intent(
                                AdminDashboardActivity.this,
                                LoginActivity.class
                        );
                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );
                        startActivity(intent);
                    })
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadJumlahGuruBk();
        loadLaporanBelumSelesai();
    }

    private void loadJumlahGuruBk() {
        FirebaseFirestore.getInstance()
                .collection("users")
                .whereEqualTo("schoolId", SCHOOL_ID)
                .whereEqualTo("role", Konstanta.Role.BK)
                .count()
                .get(AggregateSource.SERVER)
                .addOnSuccessListener(snapshot -> {
                    long count = snapshot.getCount();
                    tvTotalBk.setText(count + " Akun");
                })
                .addOnFailureListener(e -> tvTotalBk.setText("Aktif"));
    }

    private void loadLaporanBelumSelesai() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Hitung total semua laporan sekolah tanpa mengunduh isi laporan
        db.collection("reports")
                .whereEqualTo("schoolId", SCHOOL_ID)
                .count()
                .get(AggregateSource.SERVER)
                .addOnSuccessListener(totalSnap -> {
                    long totalSemua = totalSnap.getCount();

                    // Hitung laporan yang sudah berstatus Selesai
                    db.collection("reports")
                            .whereEqualTo("schoolId", SCHOOL_ID)
                            .whereEqualTo("status", "Selesai")
                            .count()
                            .get(AggregateSource.SERVER)
                            .addOnSuccessListener(selesaiSnap -> {
                                long belumSelesai = Math.max(0, totalSemua - selesaiSnap.getCount());
                                tvPendingReports.setText(belumSelesai + " Kasus");
                            })
                            .addOnFailureListener(e -> tvPendingReports.setText("-"));
                })
                .addOnFailureListener(e -> tvPendingReports.setText("-"));
    }
}