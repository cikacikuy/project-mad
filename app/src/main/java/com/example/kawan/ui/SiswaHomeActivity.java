package com.example.kawan.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.AppUser;
import com.example.kawan.data.FcmTokenManager;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SiswaHomeActivity extends AppCompatActivity {

    private final AuthRepository authRepo = new AuthRepository();

    private RadioGroup rgMood;
    private MaterialButton btnMoodSubmit;
    private TextView tvMoodStatus;
    private TextView tvMoodFeedback;

    private SharedPreferences moodPreferences;

    private static final String PREF_NAME = "kawan_mood_checkin";
    private static final String KEY_COMPLETED_DATE = "completed_date";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_siswa_home);
        findViewById(R.id.btnNotifikasi).setOnClickListener(v -> {
            Intent intent = new Intent(
                    SiswaHomeActivity.this,
                    NotificationActivity.class
            );
            startActivity(intent);
        });

        // Daftarkan perangkat untuk menerima notifikasi
        new FcmTokenManager().registerToken();

        // Sapaan pengguna
        TextView tvSapaan = findViewById(R.id.tvSapaan);

        authRepo.getCurrentUser(new Callback<AppUser>() {
            @Override
            public void onSuccess(AppUser user) {
                if (user != null) {
                    tvSapaan.setText("Halo, " + user.name + "!");
                }
            }

            @Override
            public void onError(String message) {
            }
        });

        // Navigasi menu utama
        findViewById(R.id.btnLapor).setOnClickListener(v ->
                startActivity(new Intent(this, ReportFormActivity.class)));

        findViewById(R.id.btnKonseling).setOnClickListener(v ->
                startActivity(new Intent(this, CounselingBookingActivity.class)));

        findViewById(R.id.btnRiwayatKonseling).setOnClickListener(v ->
                startActivity(new Intent(this, MyCounselingActivity.class)));

        findViewById(R.id.btnCekStatus).setOnClickListener(v ->
                startActivity(new Intent(this, CheckStatusActivity.class)));

        findViewById(R.id.btnLaporanSaya).setOnClickListener(v ->
                startActivity(new Intent(this, MyReportsActivity.class)));

        findViewById(R.id.btnBantuan).setOnClickListener(v ->
                startActivity(new Intent(this, HelpActivity.class)));

        findViewById(R.id.btnEdukasi).setOnClickListener(v ->
                startActivity(new Intent(this, EducationActivity.class)));

        // Tombol keluar
        findViewById(R.id.btnKeluar).setOnClickListener(v -> {
            authRepo.logout();

            Intent intent = new Intent(this, LoginActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
        });

        // Mood Check-in
        setupMoodCheckIn();
        requestNotificationPermission();
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        100
                );
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Periksa kembali status check-in setiap Home dibuka
        if (rgMood != null) {
            refreshMoodCheckIn();
        }
    }

    // =========================================
    // MOOD CHECK-IN
    // =========================================

    private void setupMoodCheckIn() {

        rgMood = findViewById(R.id.rgMood);
        btnMoodSubmit = findViewById(R.id.btnMoodSubmit);
        tvMoodStatus = findViewById(R.id.tvMoodStatus);
        tvMoodFeedback = findViewById(R.id.tvMoodFeedback);

        // Ambil UID akun yang sedang login
        String uid = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        // Preferences khusus untuk akun tersebut
        moodPreferences = getSharedPreferences(
                PREF_NAME + "_" + uid,
                MODE_PRIVATE
        );

        btnMoodSubmit.setOnClickListener(v -> submitMoodCheckIn());

        refreshMoodCheckIn();
    }

    private void submitMoodCheckIn() {

        int selectedId = rgMood.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(
                    this,
                    "Pilih mood kamu dulu ya!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String feedback;

        if (selectedId == R.id.rbMood1) {

            feedback = "Yay, ikut happy! Semoga harimu makin seru ke depannya.";

        } else if (selectedId == R.id.rbMood2) {

            feedback = "Seneng bacanya. Semoga rasa tenang ini terus nemenin aktivitasmu hari ini ya.";

        } else if (selectedId == R.id.rbMood3) {

            feedback = "It's okay kalau hari ini biasa aja. Take care of yourself ya!";

        } else if (selectedId == R.id.rbMood4) {

            feedback = "Tarik napas bentar, kamu aman kok. Kalau butuh teman cerita, hubungi orang yang kamu percaya ya.";

        } else {

            feedback = "Lagi berat ya hari ini? Jangan dipendem sendiri. Coba cerita ke orang yang kamu percaya atau Guru BK, ya.";

        }

        // Simpan tanggal check-in saja.
        // Pilihan mood tidak disimpan.
        moodPreferences.edit()
                .putString(KEY_COMPLETED_DATE, getTodayDate())
                .apply();

        int topSpacePx = (int) (18 * getResources().getDisplayMetrics().density);
        tvMoodFeedback.setPadding(0, topSpacePx, 0, 0);
        tvMoodFeedback.setVisibility(View.VISIBLE);
        tvMoodFeedback.setText(feedback);
        tvMoodFeedback.setTextColor(android.graphics.Color.parseColor("#9A3412"));


        refreshMoodCheckIn();
    }

    private void refreshMoodCheckIn() {

        if (moodPreferences == null) {
            return;
        }

        String completedDate = moodPreferences.getString(
                KEY_COMPLETED_DATE,
                "Makasih udah check-in hari ini!"
        );

        String today = getTodayDate();

        boolean alreadyCheckedIn = today.equals(completedDate);

        if (alreadyCheckedIn) {

            rgMood.setVisibility(View.GONE);
            btnMoodSubmit.setVisibility(View.GONE);

            tvMoodStatus.setText(
                    "Check-in hari ini selesai. See you besok!"
            );

            int topSpacePx = (int) (18 * getResources().getDisplayMetrics().density);
            tvMoodFeedback.setPadding(0, topSpacePx, 0, 0);
            tvMoodFeedback.setVisibility(View.VISIBLE);

        } else {

            rgMood.setVisibility(View.VISIBLE);
            btnMoodSubmit.setVisibility(View.VISIBLE);

            rgMood.clearCheck();

            tvMoodStatus.setText(
                    "Gimana mood kamu hari ini? Pilih yang paling relate dulu yuk!"
            );

            tvMoodFeedback.setText("");
            tvMoodFeedback.setVisibility(View.GONE);
            tvMoodFeedback.setTextColor(android.graphics.Color.parseColor("#9A3412"));

        }
    }

    private String getTodayDate() {

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        );

        return dateFormat.format(new Date());
    }
}
