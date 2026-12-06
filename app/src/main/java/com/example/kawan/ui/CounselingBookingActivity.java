package com.example.kawan.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.CounselingRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.CounselingRequest;
import com.example.kawan.model.Konstanta;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.Locale;

public class CounselingBookingActivity extends AppCompatActivity {

    private TextInputEditText etTopic, etDescription;
    private TextInputEditText etPreferredDate, etPreferredTime;
    private MaterialButton btnBack, btnSubmitRequest;
    private ProgressBar progress;

    private CounselingRepository repository;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String studentName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counseling_booking);

        etTopic = findViewById(R.id.etTopic);
        etDescription = findViewById(R.id.etDescription);
        etPreferredDate = findViewById(R.id.etPreferredDate);
        etPreferredTime = findViewById(R.id.etPreferredTime);

        btnBack = findViewById(R.id.btnBack);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);
        progress = findViewById(R.id.progress);

        repository = new CounselingRepository();

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack.setOnClickListener(v -> finish());

        etPreferredDate.setOnClickListener(v -> showDatePicker());

        etPreferredTime.setOnClickListener(v -> showTimePicker());

        btnSubmitRequest.setOnClickListener(v -> submitRequest());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );

                    etPreferredDate.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        dialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String time = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hourOfDay,
                            minute
                    );

                    etPreferredTime.setText(time);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    private void submitRequest() {
        String topic = getText(etTopic);
        String description = getText(etDescription);
        String preferredDate = getText(etPreferredDate);
        String preferredTime = getText(etPreferredTime);

        if (topic.isEmpty()) {
            etTopic.setError("Topik konseling harus diisi");
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Ceritakan hal yang ingin dibicarakan");
            return;
        }

        if (preferredDate.isEmpty()) {
            etPreferredDate.setError("Pilih tanggal konseling");
            return;
        }

        if (preferredTime.isEmpty()) {
            etPreferredTime.setError("Pilih waktu konseling");
            return;
        }

        if (auth.getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Silakan login terlebih dahulu",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        setLoading(true);

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {
                        studentName = document.getString("name");

                        if (studentName == null) {
                            studentName = "";
                        }
                    }

                    repository.submitRequest(
                            topic,
                            description,
                            preferredDate,
                            preferredTime,
                            new Callback<String>() {
                                @Override
                                public void onSuccess(String requestId) {
                                    setLoading(false);

                                    Toast.makeText(
                                            CounselingBookingActivity.this,
                                            "Permintaan konseling berhasil dikirim!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    finish();
                                }

                                @Override
                                public void onError(String message) {
                                    setLoading(false);

                                    Toast.makeText(
                                            CounselingBookingActivity.this,
                                            "Gagal mengirim: " + message,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );
                })
                .addOnFailureListener(error -> {
                    setLoading(false);

                    Toast.makeText(
                            this,
                            "Gagal mengambil data siswa: "
                                    + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );

        btnSubmitRequest.setEnabled(!loading);
        btnBack.setEnabled(!loading);
    }
}
