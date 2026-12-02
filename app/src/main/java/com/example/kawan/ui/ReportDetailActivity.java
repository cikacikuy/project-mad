package com.example.kawan.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kawan.R;
import com.example.kawan.data.BkRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.data.ReportRepository;
import com.example.kawan.model.Evidence;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Note;
import com.example.kawan.model.Report;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class ReportDetailActivity extends AppCompatActivity {

    // Rules hanya mengizinkan BK mengubah ke tiga status ini
    private static final String[] STATUS_BK = {
            Konstanta.Status.DIPROSES,
            Konstanta.Status.DITINDAKLANJUTI,
            Konstanta.Status.SELESAI
    };

    private final ReportRepository reportRepo = new ReportRepository();
    private final BkRepository bkRepo = new BkRepository();

    private String ticket;
    private TextView tvTicket, tvStatusNow, tvMeta, tvLokasi, tvPelapor, tvTerlapor,
            tvDeskripsi, tvFotoKosong, tvCatatanKosong;
    private LinearLayout llFoto, llCatatan;
    private Spinner spStatus;
    private TextInputEditText etPesan, etCatatan;
    private MaterialButton btnSimpanStatus, btnTambahCatatan, btnTindakLanjut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_report_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ticket = getIntent().getStringExtra(Konstanta.Extras.TICKET);
        if (ticket == null || ticket.isEmpty()) {
            toast("Kode tiket tidak ditemukan.");
            finish();
            return;
        }

        tvTicket = findViewById(R.id.tvTicket);
        tvStatusNow = findViewById(R.id.tvStatusNow);
        tvMeta = findViewById(R.id.tvMeta);
        tvLokasi = findViewById(R.id.tvLokasi);
        tvPelapor = findViewById(R.id.tvPelapor);
        tvTerlapor = findViewById(R.id.tvTerlapor);
        tvDeskripsi = findViewById(R.id.tvDeskripsi);
        tvFotoKosong = findViewById(R.id.tvFotoKosong);
        tvCatatanKosong = findViewById(R.id.tvCatatanKosong);
        llFoto = findViewById(R.id.llFoto);
        llCatatan = findViewById(R.id.llCatatan);
        spStatus = findViewById(R.id.spStatus);
        etPesan = findViewById(R.id.etPesan);
        etCatatan = findViewById(R.id.etCatatan);
        btnSimpanStatus = findViewById(R.id.btnSimpanStatus);
        btnTambahCatatan = findViewById(R.id.btnTambahCatatan);
        btnTindakLanjut = findViewById(R.id.btnTindakLanjut);

        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, STATUS_BK));

        btnSimpanStatus.setOnClickListener(v -> simpanStatus());
        btnTambahCatatan.setOnClickListener(v -> simpanCatatan());
        btnTindakLanjut.setOnClickListener(v -> {
            Intent i = new Intent(this, TindakLanjutActivity.class);
            i.putExtra(Konstanta.Extras.TICKET, ticket);
            startActivity(i);
        });

        loadReport();
        loadEvidence();
        loadNotes();
    }

    private void loadReport() {
        reportRepo.getReportById(ticket, new Callback<Report>() {
            @Override public void onSuccess(Report r) { tampilkan(r); }
            @Override public void onError(String message) { toast(message); }
        });
    }

    private void tampilkan(Report r) {
        tvTicket.setText("Kode: " + r.id);
        tvStatusNow.setText("Status: " + r.status);
        tvMeta.setText(r.category + " • Urgensi " + r.urgency + " • Pelapor sebagai " + r.reporterRole);
        tvLokasi.setText("Lokasi: " + r.location + "\nKejadian: "
                + DateFormat.format("dd MMM yyyy", r.incidentDate));

        boolean anonim = r.isAnonymous || r.reporterName == null || r.reporterName.isEmpty();
        tvPelapor.setText("Pelapor: " + (anonim ? "Anonim (identitas disembunyikan)" : r.reporterName));
        tvTerlapor.setText("Terlapor: " + (r.respondentInfo == null || r.respondentInfo.isEmpty()
                ? "-" : r.respondentInfo));
        tvDeskripsi.setText(r.description);

        for (int i = 0; i < STATUS_BK.length; i++) {
            if (STATUS_BK[i].equals(r.status)) { spStatus.setSelection(i); break; }
        }
    }

    private void simpanStatus() {
        String status = STATUS_BK[spStatus.getSelectedItemPosition()];
        String pesan = String.valueOf(etPesan.getText()).trim();
        btnSimpanStatus.setEnabled(false);
        bkRepo.updateStatus(ticket, status, pesan, new Callback<Void>() {
            @Override public void onSuccess(Void v) {
                btnSimpanStatus.setEnabled(true);
                etPesan.setText("");
                toast("Status diperbarui.");
                loadReport();
            }
            @Override public void onError(String message) {
                btnSimpanStatus.setEnabled(true);
                toast(message);
            }
        });
    }

    private void simpanCatatan() {
        String teks = String.valueOf(etCatatan.getText()).trim();
        if (teks.isEmpty()) { etCatatan.setError("Catatan masih kosong"); return; }
        btnTambahCatatan.setEnabled(false);
        bkRepo.addNote(ticket, teks, new Callback<Void>() {
            @Override public void onSuccess(Void v) {
                btnTambahCatatan.setEnabled(true);
                etCatatan.setText("");
                loadNotes();
            }
            @Override public void onError(String message) {
                btnTambahCatatan.setEnabled(true);
                toast(message);
            }
        });
    }

    private void loadNotes() {
        bkRepo.getNotes(ticket, new Callback<List<Note>>() {
            @Override public void onSuccess(List<Note> list) {
                llCatatan.removeAllViews();
                tvCatatanKosong.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                for (Note n : list) {
                    TextView tv = new TextView(ReportDetailActivity.this);
                    tv.setText(DateFormat.format("dd MMM yyyy, HH:mm", n.createdAt) + "\n" + n.text);
                    tv.setPadding(0, 12, 0, 12);
                    llCatatan.addView(tv);
                }
            }
            @Override public void onError(String message) { toast(message); }
        });
    }

    private void loadEvidence() {
        bkRepo.getEvidence(ticket, new Callback<List<Evidence>>() {
            @Override public void onSuccess(List<Evidence> list) {
                llFoto.removeAllViews();
                tvFotoKosong.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                for (Evidence ev : list) {
                    try {
                        byte[] bytes = Base64.decode(ev.imageBase64, Base64.DEFAULT);
                        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                        if (bmp == null) continue;
                        ImageView iv = new ImageView(ReportDetailActivity.this);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.topMargin = 12;
                        iv.setLayoutParams(lp);
                        iv.setAdjustViewBounds(true);
                        iv.setImageBitmap(bmp);
                        llFoto.addView(iv);
                    } catch (IllegalArgumentException ignored) { }
                }
            }
            @Override public void onError(String message) { toast(message); }
        });
    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }
}