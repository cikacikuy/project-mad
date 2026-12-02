package com.example.kawan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.AppUser;

public class SiswaHomeActivity extends AppCompatActivity {

    private final AuthRepository authRepo = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_siswa_home);

        TextView tvSapaan = findViewById(R.id.tvSapaan);
        authRepo.getCurrentUser(new Callback<AppUser>() {
            @Override
            public void onSuccess(AppUser user) {
                if (user != null) tvSapaan.setText("Halo, " + user.name + "!");
            }

            @Override
            public void onError(String message) { }
        });

        findViewById(R.id.btnLapor).setOnClickListener(v ->
                startActivity(new Intent(this, ReportFormActivity.class)));
        findViewById(R.id.btnCekStatus).setOnClickListener(v ->
                startActivity(new Intent(this, CheckStatusActivity.class)));
        findViewById(R.id.btnLaporanSaya).setOnClickListener(v ->
                startActivity(new Intent(this, MyReportsActivity.class)));
        findViewById(R.id.btnBantuan).setOnClickListener(v ->
                startActivity(new Intent(this, HelpActivity.class)));
        findViewById(R.id.btnEdukasi).setOnClickListener(v ->
                startActivity(new Intent(this, EducationActivity.class)));

        findViewById(R.id.btnKeluar).setOnClickListener(v -> {
            authRepo.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        findViewById(R.id.btnLapor).setOnClickListener(v -> {
            com.example.kawan.model.Report r = new com.example.kawan.model.Report();
            r.category = "Verbal";
            r.location = "Kantin";
            r.description = "tes dari kode";
            r.isAnonymous = true;

            new com.example.kawan.data.ReportRepository().submitReport(
                    r,
                    new java.util.ArrayList<>(),
                    new com.example.kawan.data.Callback<String>() {
                        @Override
                        public void onSuccess(String ticket) {
                            android.widget.Toast.makeText(SiswaHomeActivity.this,
                                    "Tiket: " + ticket, android.widget.Toast.LENGTH_LONG).show();
                        }
                        @Override
                        public void onError(String message) {
                            android.widget.Toast.makeText(SiswaHomeActivity.this,
                                    "GAGAL: " + message, android.widget.Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}