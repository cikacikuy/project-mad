package com.example.kawan.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
    private TextView tvResultMessage;
    private TextView tvHistoryEmpty;
    private LinearLayout layoutTimeline;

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
        tvResultMessage = findViewById(R.id.tvResultMessage);
        tvHistoryEmpty = findViewById(R.id.tvHistoryEmpty);
        layoutTimeline = findViewById(R.id.layoutTimeline);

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
        tvResultMessage.setText("Sedang mencari laporan...");
        layoutTimeline.removeAllViews();

        repository.getReportById(ticket, new Callback<Report>() {
            @Override
            public void onSuccess(Report report) {
                btnCheck.setEnabled(true);

                if (report == null) {
                    cardResult.setVisibility(View.VISIBLE);
                    tvResultMessage.setText("Kode tiket tidak ditemukan. Coba periksa lagi huruf dan angkanya ya.");
                    return;
                }

                // Tiket ditemukan: sembunyikan kartu tengah dan langsung tampilkan riwayat
                cardResult.setVisibility(View.GONE);
                loadHistory(ticket);
            }

            @Override
            public void onError(String message) {
                btnCheck.setEnabled(true);
                cardResult.setVisibility(View.VISIBLE);
                tvResultMessage.setText("Kode tiket tidak ditemukan.");
                cardHistory.setVisibility(View.GONE);
            }
        });
    }

    private void loadHistory(String ticket) {
        repository.getUpdates(ticket, new Callback<List<StatusUpdate>>() {
            @Override
            public void onSuccess(List<StatusUpdate> updates) {
                cardHistory.setVisibility(View.VISIBLE);
                layoutTimeline.removeAllViews();

                if (updates == null || updates.isEmpty()) {
                    tvHistoryEmpty.setVisibility(View.VISIBLE);
                    tvHistoryEmpty.setText("Guru BK belum memberikan pembaruan status.");
                    return;
                }

                tvHistoryEmpty.setVisibility(View.GONE);
                SimpleDateFormat dateFormat =
                        new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

                for (int i = 0; i < updates.size(); i++) {
                    StatusUpdate update = updates.get(i);
                    boolean isLast = (i == updates.size() - 1);
                    String formattedDate = dateFormat.format(new Date(update.createdAt));
                    addTimelineItem(update, formattedDate, isLast);
                }
            }

            @Override
            public void onError(String message) {
                cardHistory.setVisibility(View.VISIBLE);
                tvHistoryEmpty.setVisibility(View.VISIBLE);
                tvHistoryEmpty.setText("Riwayat belum dapat dimuat.");
            }
        });
    }

    private void addTimelineItem(StatusUpdate update, String formattedDate, boolean isLast) {
        int[] colors = getStatusColors(update.status);
        int mainColor = colors[0];
        int pastelBg = colors[1];

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // --- KOLOM KIRI: TITIK & GARIS PENGHUBUNG ---
        LinearLayout leftCol = new LinearLayout(this);
        leftCol.setOrientation(LinearLayout.VERTICAL);
        leftCol.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(
                dp(24),
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        leftParams.rightMargin = dp(10);
        leftCol.setLayoutParams(leftParams);

        View dot = new View(this);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(14), dp(14));
        dotParams.topMargin = dp(4);
        dot.setLayoutParams(dotParams);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(mainColor);
        dotBg.setStroke(dp(3), pastelBg);
        dot.setBackground(dotBg);
        leftCol.addView(dot);

        if (!isLast) {
            View line = new View(this);
            LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(dp(2), 0, 1f);
            lineParams.topMargin = dp(4);
            line.setLayoutParams(lineParams);
            line.setBackgroundColor(Color.parseColor("#D1E7DD"));
            leftCol.addView(line);
        }

        row.addView(leftCol);

        // --- KOLOM KANAN: KONTEN RIWAYAT ---
        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        rightParams.bottomMargin = isLast ? 0 : dp(18);
        rightCol.setLayoutParams(rightParams);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvBadge = new TextView(this);
        tvBadge.setText(update.status);
        tvBadge.setTextSize(11);
        tvBadge.setTextColor(Color.WHITE);
        tvBadge.setTypeface(null, Typeface.BOLD);
        tvBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(12));
        badgeBg.setColor(mainColor);
        tvBadge.setBackground(badgeBg);
        headerRow.addView(tvBadge);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        headerRow.addView(spacer);

        TextView tvDate = new TextView(this);
        tvDate.setText(formattedDate);
        tvDate.setTextSize(11);
        tvDate.setTextColor(Color.parseColor("#6B8A77"));
        headerRow.addView(tvDate);

        rightCol.addView(headerRow);

        LinearLayout msgBox = new LinearLayout(this);
        msgBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams msgBoxParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        msgBoxParams.topMargin = dp(8);
        msgBox.setLayoutParams(msgBoxParams);
        msgBox.setPadding(dp(14), dp(10), dp(14), dp(10));

        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setCornerRadius(dp(14));
        boxBg.setColor(pastelBg);
        msgBox.setBackground(boxBg);

        String pesan = (update.message == null || update.message.trim().isEmpty())
                ? "Tidak ada catatan tambahan."
                : update.message.trim();

        TextView tvMsg = new TextView(this);
        tvMsg.setText(pesan);
        tvMsg.setTextSize(13);
        tvMsg.setLineSpacing(dp(2), 1f);
        tvMsg.setTextColor(Color.parseColor("#1E293B"));
        msgBox.addView(tvMsg);

        rightCol.addView(msgBox);
        row.addView(rightCol);

        layoutTimeline.addView(row);
    }

    private int[] getStatusColors(String status) {
        String key = status == null ? "" : status.toLowerCase();
        if (key.contains("diproses")) {
            return new int[]{Color.parseColor("#D97706"), Color.parseColor("#FEF3C7")}; // Kuning-Amber
        } else if (key.contains("ditindaklanjuti")) {
            return new int[]{Color.parseColor("#7C3AED"), Color.parseColor("#F3E8FF")}; // Ungu
        } else if (key.contains("selesai")) {
            return new int[]{Color.parseColor("#16A34A"), Color.parseColor("#DCFCE7")}; // Hijau
        } else {
            return new int[]{Color.parseColor("#0284C7"), Color.parseColor("#E0F2FE")}; // Biru (Diterima)
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}