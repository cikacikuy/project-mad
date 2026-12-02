package com.example.kawan.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.data.TindakLanjutRepository;
import com.example.kawan.model.AppUser;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.TindakLanjut;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TindakLanjutActivity extends AppCompatActivity {

    private EditText etRespondentName, etVerification;
    private EditText etActionType, etNote;
    private Button btnSaveAction;
    private TextView tvActionHistory;

    private final AuthRepository authRepository =
            new AuthRepository();

    private final TindakLanjutRepository repository =
            new TindakLanjutRepository();

    private String reportId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tindak_lanjut);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        etRespondentName = findViewById(R.id.etRespondentName);
        etVerification = findViewById(R.id.etVerification);
        etActionType = findViewById(R.id.etActionType);
        etNote = findViewById(R.id.etNote);

        btnSaveAction = findViewById(R.id.btnSaveAction);
        tvActionHistory = findViewById(R.id.tvActionHistory);

        reportId = getIntent().getStringExtra(
                Konstanta.Extras.TICKET);

        btnSaveAction.setOnClickListener(
                v -> simpanTindakLanjut());

        muatRiwayatTindakLanjut();
    }

    private void simpanTindakLanjut() {

        String respondentName =
                etRespondentName.getText().toString().trim();

        String verification =
                etVerification.getText().toString().trim();

        String actionType =
                etActionType.getText().toString().trim();

        String note =
                etNote.getText().toString().trim();

        if (reportId == null || reportId.trim().isEmpty()) {
            Toast.makeText(this,
                    "Kode laporan tidak ditemukan.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (respondentName.isEmpty()
                || verification.isEmpty()
                || actionType.isEmpty()
                || note.isEmpty()) {

            Toast.makeText(this,
                    "Semua kolom harus diisi.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveAction.setEnabled(false);

        authRepository.getCurrentUser(new Callback<AppUser>() {

            @Override
            public void onSuccess(AppUser user) {

                if (user == null
                        || !Konstanta.Role.BK.equals(user.role)) {

                    btnSaveAction.setEnabled(true);

                    Toast.makeText(
                            TindakLanjutActivity.this,
                            "Hanya guru BK yang dapat menyimpan tindak lanjut.",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                TindakLanjut data = new TindakLanjut();

                data.respondentName = respondentName;
                data.verificationResult = verification;
                data.actionType = actionType;
                data.note = note;
                data.byUid = user.uid;

                repository.simpanTindakLanjut(
                        reportId,
                        data,
                        new Callback<Void>() {

                            @Override
                            public void onSuccess(Void result) {

                                btnSaveAction.setEnabled(true);

                                Toast.makeText(
                                        TindakLanjutActivity.this,
                                        "Tindak lanjut berhasil disimpan.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                etRespondentName.setText("");
                                etVerification.setText("");
                                etActionType.setText("");
                                etNote.setText("");

                                muatRiwayatTindakLanjut();
                            }

                            @Override
                            public void onError(String message) {

                                btnSaveAction.setEnabled(true);

                                Toast.makeText(
                                        TindakLanjutActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        });
            }

            @Override
            public void onError(String message) {

                btnSaveAction.setEnabled(true);

                Toast.makeText(
                        TindakLanjutActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void muatRiwayatTindakLanjut() {

        if (reportId == null || reportId.trim().isEmpty()) {
            tvActionHistory.setText(
                    "Kode laporan tidak ditemukan.");
            return;
        }

        tvActionHistory.setText("Memuat riwayat...");

        repository.ambilRiwayatTindakLanjut(
                reportId,
                new Callback<List<TindakLanjut>>() {

                    @Override
                    public void onSuccess(List<TindakLanjut> riwayat) {

                        if (riwayat.isEmpty()) {
                            tvActionHistory.setText(
                                    "Belum ada riwayat tindak lanjut.");
                            return;
                        }

                        StringBuilder history = new StringBuilder();

                        SimpleDateFormat dateFormat =
                                new SimpleDateFormat(
                                        "dd MMM yyyy, HH:mm",
                                        Locale.getDefault());

                        for (TindakLanjut item : riwayat) {

                            history.append("Nama terlapor: ")
                                    .append(item.respondentName)
                                    .append("\n");

                            history.append("Hasil verifikasi: ")
                                    .append(item.verificationResult)
                                    .append("\n");

                            history.append("Jenis tindakan: ")
                                    .append(item.actionType)
                                    .append("\n");

                            history.append("Catatan: ")
                                    .append(item.note)
                                    .append("\n");

                            history.append("Tanggal: ")
                                    .append(dateFormat.format(
                                            new Date(item.createdAt)))
                                    .append("\n");

                            history.append("------------------------")
                                    .append("\n\n");
                        }

                        tvActionHistory.setText(history.toString());
                    }

                    @Override
                    public void onError(String message) {
                        tvActionHistory.setText(
                                "Gagal memuat riwayat: " + message);
                    }
                });
    }
}
