package com.example.kawan.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.BkRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.data.ReportRepository;
import com.example.kawan.model.Evidence;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Note;
import com.example.kawan.model.Report;
import com.example.kawan.model.StatusUpdate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class ReportDetailActivity extends AppCompatActivity {

    private TextView tvTicketHeader, tvBadgeUrgency, tvMeta, tvDescription, tvRespondent;
    private TextView tvNoEvidence, tvHistoryList, tvNotesList;
    private LinearLayout containerEvidence;
    private Spinner spStatus;
    private TextInputEditText etStatusMessage, etInternalNote;
    private MaterialButton btnUpdateStatus, btnAddNote, btnTindakLanjut, btnBack;
    private ProgressBar progress;

    private final ReportRepository reportRepo = new ReportRepository();
    private final BkRepository bkRepo = new BkRepository();
    private String ticket = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_detail);

        btnBack = findViewById(R.id.btnBack);
        tvTicketHeader = findViewById(R.id.tvTicketHeader);
        tvBadgeUrgency = findViewById(R.id.tvBadgeUrgency);
        tvMeta = findViewById(R.id.tvMeta);
        tvDescription = findViewById(R.id.tvDescription);
        tvRespondent = findViewById(R.id.tvRespondent);
        tvNoEvidence = findViewById(R.id.tvNoEvidence);
        containerEvidence = findViewById(R.id.containerEvidence);
        spStatus = findViewById(R.id.spStatus);
        etStatusMessage = findViewById(R.id.etStatusMessage);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        tvHistoryList = findViewById(R.id.tvHistoryList);
        etInternalNote = findViewById(R.id.etInternalNote);
        btnAddNote = findViewById(R.id.btnAddNote);
        tvNotesList = findViewById(R.id.tvNotesList);
        btnTindakLanjut = findViewById(R.id.btnTindakLanjut);
        progress = findViewById(R.id.progress);

        btnBack.setOnClickListener(v -> finish());

        ticket = getIntent().getStringExtra(Konstanta.Extras.TICKET);
        if (ticket == null || ticket.trim().isEmpty()) {
            Toast.makeText(this, "Kode tiket tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTicketHeader.setText("Tiket: " + ticket);
        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Konstanta.Status.SEMUA));

        btnUpdateStatus.setOnClickListener(v -> simpanStatus());
        btnAddNote.setOnClickListener(v -> simpanCatatan());
        btnTindakLanjut.setOnClickListener(v -> {
            Intent intent = new Intent(ReportDetailActivity.this, TindakLanjutActivity.class);
            intent.putExtra(Konstanta.Extras.TICKET, ticket);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ticket != null && !ticket.trim().isEmpty()) {
            loadAllData();
        }
    }

    private void loadAllData() {
        progress.setVisibility(View.VISIBLE);

        // 1. Detail laporan
        reportRepo.getReportById(ticket, new Callback<Report>() {
            @Override
            public void onSuccess(Report r) {
                progress.setVisibility(View.GONE);
                tampilkanDetail(r);
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ReportDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });

        // 2. Foto bukti
        bkRepo.getEvidence(ticket, new Callback<List<Evidence>>() {
            @Override
            public void onSuccess(List<Evidence> list) {
                tampilkanFotoBukti(list);
            }

            @Override
            public void onError(String message) {
                tvNoEvidence.setText("Gagal memuat foto bukti: " + message);
            }
        });

        // 3. Riwayat perubahan status
        loadUpdates();

        // 4. Catatan internal rahasia BK
        loadNotes();
    }

    private void tampilkanDetail(Report r) {
        String urgensi = (r.urgency != null && !r.urgency.trim().isEmpty())
                ? r.urgency.trim()
                : "Normal";
        tvBadgeUrgency.setText("Urgensi: " + urgensi.toUpperCase() + " • Status saat ini: " + r.status);

        float density = getResources().getDisplayMetrics().density;
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(12 * density);

        if (Konstanta.Urgency.MENDESAK.equalsIgnoreCase(urgensi) || "Tinggi".equalsIgnoreCase(urgensi)) {
            badgeBg.setColor(Color.parseColor("#FEE2E2")); // Merah lembut
            badgeBg.setStroke((int) (1 * density), Color.parseColor("#FCA5A5"));
            tvBadgeUrgency.setTextColor(Color.parseColor("#B91C1C"));
        } else if ("Sedang".equalsIgnoreCase(urgensi)) {
            badgeBg.setColor(Color.parseColor("#FEF3C7")); // Kuning-oranye lembut
            badgeBg.setStroke((int) (1 * density), Color.parseColor("#FCD34D"));
            tvBadgeUrgency.setTextColor(Color.parseColor("#B45309"));
        } else {
            badgeBg.setColor(Color.parseColor("#E0F2FE")); // Biru langit lembut (Biasa/Normal)
            badgeBg.setStroke((int) (1 * density), Color.parseColor("#93C5FD"));
            tvBadgeUrgency.setTextColor(Color.parseColor("#0369A1"));
        }
        tvBadgeUrgency.setBackground(badgeBg);

        String tglKejadian = DateFormat.format("dd MMM yyyy", r.incidentDate).toString();
        String tglLapor = DateFormat.format("dd MMM yyyy, HH:mm", r.createdAt).toString();
        boolean anonim = r.isAnonymous || r.reporterName == null || r.reporterName.trim().isEmpty();
        String namaPelapor = anonim ? "Anonim (Identitas disembunyikan)" : r.reporterName;
        String peran = Konstanta.ReporterRole.SAKSI.equals(r.reporterRole) ? "Saksi" : "Korban";

        tvMeta.setText(
                "Kategori: " + r.category + "\n" +
                        "Lokasi: " + r.location + "\n" +
                        "Tanggal Kejadian: " + tglKejadian + "\n" +
                        "Waktu Lapor: " + tglLapor + "\n" +
                        "Peran & Pelapor: " + peran + " — " + namaPelapor
        );

        tvDescription.setText(r.description);

        String terlapor = (r.respondentInfo == null || r.respondentInfo.trim().isEmpty())
                ? "Tidak disebutkan"
                : r.respondentInfo;
        tvRespondent.setText("Pihak Terlapor: " + terlapor);

        // Set posisi spinner sesuai status laporan saat ini
        for (int i = 0; i < Konstanta.Status.SEMUA.length; i++) {
            if (Konstanta.Status.SEMUA[i].equals(r.status)) {
                spStatus.setSelection(i);
                break;
            }
        }

        // Sembunyikan tombol Tindak Lanjut jika kasus sudah Selesai
        if (Konstanta.Status.SELESAI.equals(r.status)) {
            btnTindakLanjut.setVisibility(View.GONE);
        } else {
            btnTindakLanjut.setVisibility(View.VISIBLE);
        }
    }

    private void tampilkanFotoBukti(List<Evidence> list) {
        containerEvidence.removeAllViews();
        if (list == null || list.isEmpty()) {
            tvNoEvidence.setVisibility(View.VISIBLE);
            return;
        }
        tvNoEvidence.setVisibility(View.GONE);
        for (Evidence ev : list) {
            if (ev.imageBase64 == null || ev.imageBase64.isEmpty()) continue;
            try {
                byte[] decoded = Base64.decode(ev.imageBase64, Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                if (bmp != null) {
                    ImageView iv = new ImageView(this);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    lp.bottomMargin = 16;
                    iv.setLayoutParams(lp);
                    iv.setAdjustViewBounds(true);
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setImageBitmap(bmp);
                    containerEvidence.addView(iv);
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void simpanStatus() {
        String newStatus = Konstanta.Status.SEMUA[spStatus.getSelectedItemPosition()];
        String msg = String.valueOf(etStatusMessage.getText()).trim();

        btnUpdateStatus.setEnabled(false);
        bkRepo.updateStatus(ticket, newStatus, msg, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                btnUpdateStatus.setEnabled(true);
                etStatusMessage.setText("");
                Toast.makeText(ReportDetailActivity.this, "Status berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                loadAllData();
            }

            @Override
            public void onError(String message) {
                btnUpdateStatus.setEnabled(true);
                Toast.makeText(ReportDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadUpdates() {
        reportRepo.getUpdates(ticket, new Callback<List<StatusUpdate>>() {
            @Override
            public void onSuccess(List<StatusUpdate> list) {
                if (list == null || list.isEmpty()) {
                    tvHistoryList.setText("Belum ada riwayat perubahan status.");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (StatusUpdate u : list) {
                    String waktu = DateFormat.format("dd MMM yyyy, HH:mm", u.createdAt).toString();
                    sb.append("• [").append(waktu).append("] ").append(u.status);
                    if (u.message != null && !u.message.trim().isEmpty()) {
                        sb.append(" — \"").append(u.message).append("\"");
                    }
                    sb.append("\n");
                }
                tvHistoryList.setText(sb.toString().trim());
            }

            @Override
            public void onError(String message) {
                tvHistoryList.setText("Gagal memuat riwayat: " + message);
            }
        });
    }

    private void simpanCatatan() {
        String noteText = String.valueOf(etInternalNote.getText()).trim();
        if (noteText.isEmpty()) {
            etInternalNote.setError("Tulis catatan dulu");
            return;
        }
        btnAddNote.setEnabled(false);
        bkRepo.addNote(ticket, noteText, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                btnAddNote.setEnabled(true);
                etInternalNote.setText("");
                Toast.makeText(ReportDetailActivity.this, "Catatan internal tersimpan.", Toast.LENGTH_SHORT).show();
                loadNotes();
            }

            @Override
            public void onError(String message) {
                btnAddNote.setEnabled(true);
                Toast.makeText(ReportDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadNotes() {
        float d = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable noteBg = new android.graphics.drawable.GradientDrawable();
        noteBg.setColor(android.graphics.Color.parseColor("#FFFFFF"));
        noteBg.setCornerRadius(20 * d);
        noteBg.setStroke((int) (1.2f * d), android.graphics.Color.parseColor("#FCD34D"));

        tvNotesList.setBackground(noteBg);
        tvNotesList.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (14 * d));

        bkRepo.getNotes(ticket, new Callback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> list) {
                if (list == null || list.isEmpty()) {
                    tvNotesList.setText("Belum ada catatan internal.");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (Note n : list) {
                    String waktu = DateFormat.format("dd MMM yyyy, HH:mm", n.createdAt).toString();
                    sb.append("• [").append(waktu).append("] ").append(n.text).append("\n");
                }
                tvNotesList.setText(sb.toString().trim());
            }

            @Override
            public void onError(String message) {
                tvNotesList.setText("Gagal memuat catatan: " + message);
            }
        });
    }
}