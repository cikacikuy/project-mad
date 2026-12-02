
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
import com.example.kawan.data.Callback;
import com.example.kawan.data.ReportRepository;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.example.kawan.model.StatusUpdate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckStatusActivity extends AppCompatActivity {

    private EditText etTicket;
    private Button btnCheck;
    private TextView tvResult;
    private TextView tvHistory;

    private final ReportRepository repository =
            new ReportRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_check_status);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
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

        etTicket = findViewById(R.id.etTicket);
        btnCheck = findViewById(R.id.btnCheck);
        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        btnCheck.setOnClickListener(v -> checkStatus());

        String extraTicket = getIntent().getStringExtra(
                Konstanta.Extras.TICKET);

        if (extraTicket != null && !extraTicket.trim().isEmpty()) {
            etTicket.setText(extraTicket);
            checkStatus();
        }
    }

    private void checkStatus() {

        String ticket = etTicket.getText().toString().trim();

        if (ticket.isEmpty()) {
            etTicket.setError(
                    "Masukkan kode tiket terlebih dahulu");
            return;
        }

        btnCheck.setEnabled(false);
        tvResult.setText("Sedang mencari laporan...");
        tvHistory.setText("");

        repository.getReportById(ticket, new Callback<Report>() {

            @Override
            public void onSuccess(Report report) {

                btnCheck.setEnabled(true);

                if (report == null) {
                    tvResult.setText("Laporan tidak ditemukan.");
                    return;
                }

                tvResult.setText(
                        "Kode Tiket: " + report.id +
                                "\nStatus Laporan: " + report.status
                );

                loadHistory(ticket);
            }

            @Override
            public void onError(String message) {

                btnCheck.setEnabled(true);
                tvResult.setText("Laporan tidak ditemukan.");
                tvHistory.setText("");

                Toast.makeText(
                        CheckStatusActivity.this,
                        message == null
                                ? "Terjadi kesalahan."
                                : message,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void loadHistory(String ticket) {

        repository.getUpdates(
                ticket,
                new Callback<List<StatusUpdate>>() {

                    @Override
                    public void onSuccess(
                            List<StatusUpdate> updates) {

                        StringBuilder history =
                                new StringBuilder();

                        history.append(
                                "Riwayat Perubahan Status\n\n");

                        if (updates == null || updates.isEmpty()) {
                            history.append(
                                    "Belum ada riwayat perubahan status.");
                        } else {

                            SimpleDateFormat dateFormat =
                                    new SimpleDateFormat(
                                            "dd-MM-yyyy HH:mm",
                                            Locale.getDefault()
                                    );

                            for (StatusUpdate update : updates) {

                                history.append("Status: ")
                                        .append(update.status)
                                        .append("\n");

                                history.append("Pesan: ")
                                        .append(update.message)
                                        .append("\n");

                                history.append("Tanggal: ")
                                        .append(dateFormat.format(
                                                new Date(update.createdAt)))
                                        .append("\n\n");
                            }
                        }

                        tvHistory.setText(history.toString());
                    }

                    @Override
                    public void onError(String message) {
                        tvHistory.setText(
                                "Riwayat belum dapat dimuat.");
                    }
                });
    }
}
