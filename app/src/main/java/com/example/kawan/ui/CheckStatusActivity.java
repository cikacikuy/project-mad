package com.example.kawan.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
    private View cardResult;
    private View cardHistory;
    private TextView tvResult;
    private TextView tvHistory;

    private final ReportRepository repository = new ReportRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_status);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etTicket = findViewById(R.id.etTicket);
        btnCheck = findViewById(R.id.btnCheck);
        cardResult = findViewById(R.id.cardResult);
        cardHistory = findViewById(R.id.cardHistory);
        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        btnCheck.setOnClickListener(v -> checkStatus());

        String extraTicket = getIntent().getStringExtra(Konstanta.Extras.TICKET);
        if (extraTicket != null && !extraTicket.trim().isEmpty()) {
            etTicket.setText(extraTicket);
            checkStatus();
        }
    }

    private void checkStatus() {
        String ticket = etTicket.getText().toString().trim();

        if (ticket.isEmpty()) {
            etTicket.setError("Masukkan kode tiket terlebih dahulu ya");
            return;
        }

        btnCheck.setEnabled(false);
        cardResult.setVisibility(View.VISIBLE);
        cardHistory.setVisibility(View.GONE);
        tvResult.setText("Sedang mencari laporan...");
        tvHistory.setText("");

        repository.getReportById(ticket, new Callback<Report>() {
            @Override
            public void onSuccess(Report report) {
                btnCheck.setEnabled(true);

                if (report == null) {
                    tvResult.setText("Kode tiket tidak ditemukan. Coba periksa lagi huruf dan angkanya ya.");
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
                tvResult.setText("Kode tiket tidak ditemukan.");
                cardHistory.setVisibility(View.GONE);

                Toast.makeText(
                        CheckStatusActivity.this,
                        message == null ? "Terjadi kesalahan." : message,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void loadHistory(String ticket) {
        repository.getUpdates(ticket, new Callback<List<StatusUpdate>>() {
            @Override
            public void onSuccess(List<StatusUpdate> updates) {
                cardHistory.setVisibility(View.VISIBLE);
                StringBuilder history = new StringBuilder();
                history.append("Riwayat Perubahan Status\n\n");

                if (updates == null || updates.isEmpty()) {
                    history.append("Belum ada perubahan status dari Guru BK.");
                } else {
                    SimpleDateFormat dateFormat =
                            new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());

                    for (StatusUpdate update : updates) {
                        history.append("Status: ")
                                .append(update.status)
                                .append("\n");

                        String pesan = (update.message == null || update.message.trim().isEmpty())
                                ? "-" : update.message;
                        history.append("Pesan: ")
                                .append(pesan)
                                .append("\n");

                        history.append("Tanggal: ")
                                .append(dateFormat.format(new Date(update.createdAt)))
                                .append("\n\n");
                    }
                }

                tvHistory.setText(history.toString().trim());
            }

            @Override
            public void onError(String message) {
                cardHistory.setVisibility(View.VISIBLE);
                tvHistory.setText("Riwayat belum dapat dimuat.");
            }
        });
    }
}