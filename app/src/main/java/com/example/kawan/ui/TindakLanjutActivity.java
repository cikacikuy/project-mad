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
    private TextView tvActionHistory, tvToggleOptional, tvHistoryCount, tvEmptySub;
    private LinearLayout layoutOptionalFields, layoutHistoryContainer, layoutQuickActions, layoutEmptyHistory;

    private final AuthRepository authRepository = new AuthRepository();
    private final TindakLanjutRepository repository = new TindakLanjutRepository();

    private String reportId = "";
    private boolean optionalVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tindak_lanjut);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etRespondentName = findViewById(R.id.etRespondentName);
        etVerification = findViewById(R.id.etVerification);
        etActionType = findViewById(R.id.etActionType);
        etNote = findViewById(R.id.etNote);

        btnSaveAction = findViewById(R.id.btnSaveAction);
        tvActionHistory = findViewById(R.id.tvActionHistory);
        tvToggleOptional = findViewById(R.id.tvToggleOptional);
        tvHistoryCount = findViewById(R.id.tvHistoryCount);
        tvEmptySub = findViewById(R.id.tvEmptySub);

        layoutOptionalFields = findViewById(R.id.layoutOptionalFields);
        layoutHistoryContainer = findViewById(R.id.layoutHistoryContainer);
        layoutQuickActions = findViewById(R.id.layoutQuickActions);
        layoutEmptyHistory = findViewById(R.id.layoutEmptyHistory);

        // Styling badge jumlah riwayat
        GradientDrawable countBg = new GradientDrawable();
        countBg.setColor(Color.parseColor("#DCFCE7"));
        countBg.setCornerRadius(dp(12));
        countBg.setStroke(dp(1), Color.parseColor("#86EFAC"));
        tvHistoryCount.setBackground(countBg);

        // Styling kotak empty state riwayat bernuansa mint pastel
        GradientDrawable emptyBg = new GradientDrawable();
        emptyBg.setColor(Color.parseColor("#FFFFFF"));
        emptyBg.setCornerRadius(dp(18));
        emptyBg.setStroke(dp(1), Color.parseColor("#DDD6FE"));
        layoutEmptyHistory.setBackground(emptyBg);

        reportId = getIntent().getStringExtra(Konstanta.Extras.TICKET);

        setupQuickActionChips();

        tvToggleOptional.setOnClickListener(v -> {
            optionalVisible = !optionalVisible;
            layoutOptionalFields.setVisibility(optionalVisible ? View.VISIBLE : View.GONE);
            tvToggleOptional.setText(optionalVisible
                    ? "− Sembunyikan Detail Opsional"
                    : "+ Tambah Detail Terlapor & Verifikasi");
        });

        btnSaveAction.setOnClickListener(v -> simpanTindakLanjut());

        muatRiwayatTindakLanjut();
    }

    private void setupQuickActionChips() {
        String[] presets = new String[]{
                "Konseling",
                "Mediasi",
                "Panggilan Orang Tua",
                "Pemantauan"
        };

        for (String label : presets) {
            TextView chip = new TextView(this);
            chip.setText(label);
            chip.setTextSize(12);
            chip.setTextColor(Color.parseColor("#14532D"));
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#ECFDF5"));
            bg.setCornerRadius(dp(14));
            bg.setStroke(dp(1), Color.parseColor("#A7F3D0"));
            chip.setBackground(bg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);

            chip.setOnClickListener(v -> {
                etActionType.setText(label);
                etActionType.setSelection(label.length());
            });

            layoutQuickActions.addView(chip);
        }
    }

    private void simpanTindakLanjut() {
        String respondentName = etRespondentName.getText().toString().trim();
        String verification = etVerification.getText().toString().trim();
        String actionType = etActionType.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (reportId == null || reportId.trim().isEmpty()) {
            Toast.makeText(this, "Kode laporan tidak ditemukan.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (note.isEmpty()) {
            etNote.setError("Isi catatan penanganan terlebih dahulu");
            return;
        }

        btnSaveAction.setEnabled(false);

        authRepository.getCurrentUser(new Callback<AppUser>() {
            @Override
            public void onSuccess(AppUser user) {
                if (user == null || !Konstanta.Role.BK.equals(user.role)) {
                    btnSaveAction.setEnabled(true);
                    Toast.makeText(
                            TindakLanjutActivity.this,
                            "Hanya guru BK yang dapat menyimpan tindak lanjut.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                TindakLanjut data = new TindakLanjut();
                data.respondentName = respondentName.isEmpty() ? "-" : respondentName;
                data.verificationResult = verification.isEmpty() ? "-" : verification;
                data.actionType = actionType.isEmpty() ? "Catatan Progres" : actionType;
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
                                        "Catatan berhasil disimpan.",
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
            layoutEmptyHistory.setVisibility(View.VISIBLE);
            layoutHistoryContainer.setVisibility(View.GONE);
            tvActionHistory.setText("Kode laporan tidak ditemukan.");
            tvEmptySub.setVisibility(View.GONE);
            return;
        }

        layoutEmptyHistory.setVisibility(View.VISIBLE);
        layoutHistoryContainer.setVisibility(View.GONE);
        tvActionHistory.setText("Memuat riwayat...");
        tvEmptySub.setVisibility(View.GONE);

        repository.ambilRiwayatTindakLanjut(
                reportId,
                new Callback<List<TindakLanjut>>() {
                    @Override
                    public void onSuccess(List<TindakLanjut> riwayat) {
                        int jumlah = (riwayat == null) ? 0 : riwayat.size();
                        tvHistoryCount.setText(jumlah + " catatan");

                        if (jumlah == 0) {
                            layoutEmptyHistory.setVisibility(View.VISIBLE);
                            layoutHistoryContainer.setVisibility(View.GONE);
                            tvActionHistory.setText("Belum ada riwayat tindak lanjut.");
                            tvEmptySub.setVisibility(View.VISIBLE);
                            return;
                        }

                        layoutEmptyHistory.setVisibility(View.GONE);
                        layoutHistoryContainer.setVisibility(View.VISIBLE);
                        layoutHistoryContainer.removeAllViews();

                        SimpleDateFormat dateFormat = new SimpleDateFormat(
                                "dd MMM yyyy, HH:mm", Locale.getDefault());

                        for (TindakLanjut item : riwayat) {
                            addHistoryItemCard(item, dateFormat);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        layoutEmptyHistory.setVisibility(View.VISIBLE);
                        layoutHistoryContainer.setVisibility(View.GONE);
                        tvActionHistory.setText("Gagal memuat riwayat");
                        tvEmptySub.setText(message);
                        tvEmptySub.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void addHistoryItemCard(TindakLanjut item, SimpleDateFormat dateFormat) {
        String action = (item.actionType != null && !item.actionType.trim().isEmpty())
                ? item.actionType.trim()
                : "Catatan Progres";
        String key = action.toLowerCase();

        String badgeBgHex, badgeStrokeHex, badgeTextHex, cardBgHex;
        if (key.contains("konseling")) {
            badgeBgHex = "#DCFCE7"; badgeStrokeHex = "#86EFAC"; badgeTextHex = "#15803D"; cardBgHex = "#F7FDF9";
        } else if (key.contains("mediasi")) {
            badgeBgHex = "#E0F2FE"; badgeStrokeHex = "#7DD3FC"; badgeTextHex = "#0369A1"; cardBgHex = "#F5FAFF";
        } else if (key.contains("panggilan") || key.contains("orang tua")) {
            badgeBgHex = "#FEF3C7"; badgeStrokeHex = "#FCD34D"; badgeTextHex = "#B45309"; cardBgHex = "#FFFBEB";
        } else {
            badgeBgHex = "#EDE9FE"; badgeStrokeHex = "#C4B5FD"; badgeTextHex = "#6D28D9"; cardBgHex = "#FAF8FF";
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor(cardBgHex));
        cardBg.setCornerRadius(dp(16));
        cardBg.setStroke(dp(1), Color.parseColor(badgeStrokeHex));
        card.setBackground(cardBg);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardLp.bottomMargin = dp(10);
        card.setLayoutParams(cardLp);

        // Baris atas: Badge Jenis Tindakan + Tanggal
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvBadge = new TextView(this);
        tvBadge.setText(action);
        tvBadge.setTextSize(11);
        tvBadge.setTextColor(Color.parseColor(badgeTextHex));
        tvBadge.setTypeface(tvBadge.getTypeface(), Typeface.BOLD);
        tvBadge.setPadding(dp(10), dp(4), dp(10), dp(4));

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Color.parseColor(badgeBgHex));
        badgeBg.setCornerRadius(dp(10));
        badgeBg.setStroke(dp(1), Color.parseColor(badgeStrokeHex));
        tvBadge.setBackground(badgeBg);
        topRow.addView(tvBadge);

        TextView tvDate = new TextView(this);
        tvDate.setText(dateFormat.format(new Date(item.createdAt)));
        tvDate.setTextSize(11);
        tvDate.setTextColor(Color.parseColor("#4B6B58"));
        tvDate.setGravity(Gravity.END);
        tvDate.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topRow.addView(tvDate);

        card.addView(topRow);

        // Isi Catatan
        TextView tvNote = new TextView(this);
        tvNote.setText(item.note);
        tvNote.setTextSize(13);
        tvNote.setTextColor(Color.parseColor("#14532D"));
        tvNote.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.topMargin = dp(8);
        tvNote.setLayoutParams(noteLp);
        card.addView(tvNote);

        // Info Tambahan (Terlapor / Verifikasi jika diisi)
        boolean hasRespondent = item.respondentName != null && !item.respondentName.equals("-") && !item.respondentName.isEmpty();
        boolean hasVerification = item.verificationResult != null && !item.verificationResult.equals("-") && !item.verificationResult.isEmpty();

        if (hasRespondent || hasVerification) {
            StringBuilder meta = new StringBuilder();
            if (hasRespondent) meta.append("Terlapor: ").append(item.respondentName);
            if (hasRespondent && hasVerification) meta.append("\n");
            if (hasVerification) meta.append("Verifikasi: ").append(item.verificationResult);

            TextView tvMeta = new TextView(this);
            tvMeta.setText(meta.toString());
            tvMeta.setTextSize(12);
            tvMeta.setTextColor(Color.parseColor("#4B6B58"));
            LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            metaLp.topMargin = dp(6);
            tvMeta.setLayoutParams(metaLp);
            card.addView(tvMeta);
        }

        layoutHistoryContainer.addView(card);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}