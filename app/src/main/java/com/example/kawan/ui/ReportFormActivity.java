package com.example.kawan.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.Callback;
import com.example.kawan.data.ReportRepository;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportFormActivity extends AppCompatActivity {

    private TextInputEditText etLokasi, etTanggal, etDeskripsi, etTerlapor;
    private Spinner spKategori, spUrgensi;
    private RadioButton rbKorban;
    private CheckBox cbAnonim;
    private TextView tvDarurat, tvFotoInfo;
    private ProgressBar progress;
    private MaterialButton btnKirim, btnFoto;

    private final ReportRepository repo = new ReportRepository();
    private final ExecutorService bg = Executors.newSingleThreadExecutor();
    private final List<Uri> fotoUris = new ArrayList<>();
    private long tanggalKejadian = System.currentTimeMillis();
    private ActivityResultLauncher<String> picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_form);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        etLokasi = findViewById(R.id.etLokasi);
        etTanggal = findViewById(R.id.etTanggal);
        etDeskripsi = findViewById(R.id.etDeskripsi);
        etTerlapor = findViewById(R.id.etTerlapor);
        spKategori = findViewById(R.id.spKategori);
        spUrgensi = findViewById(R.id.spUrgensi);
        rbKorban = findViewById(R.id.rbKorban);
        cbAnonim = findViewById(R.id.cbAnonim);
        tvDarurat = findViewById(R.id.tvDarurat);
        tvFotoInfo = findViewById(R.id.tvFotoInfo);
        progress = findViewById(R.id.progress);
        btnKirim = findViewById(R.id.btnKirim);
        btnFoto = findViewById(R.id.btnFoto);

        spKategori.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Konstanta.Category.SEMUA));
        spUrgensi.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Konstanta.Urgency.SEMUA));
        spUrgensi.setSelection(1); // Sedang

        spUrgensi.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                boolean mendesak = Konstanta.Urgency.SEMUA[pos].equals(Konstanta.Urgency.MENDESAK);
                tvDarurat.setVisibility(mendesak ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        tampilkanTanggal();
        etTanggal.setOnClickListener(v -> pilihTanggal());

        picker = registerForActivityResult(new ActivityResultContracts.GetMultipleContents(), uris -> {
            fotoUris.clear();
            if (uris != null) {
                for (int i = 0; i < uris.size() && i < 3; i++) fotoUris.add(uris.get(i));
                if (uris.size() > 3) Toast.makeText(this, "Maksimal 3 foto, sisanya diabaikan.", Toast.LENGTH_SHORT).show();
            }
            tvFotoInfo.setText(fotoUris.isEmpty() ? "Belum ada foto" : fotoUris.size() + " foto dipilih");
        });
        btnFoto.setOnClickListener(v -> picker.launch("image/*"));
        btnKirim.setOnClickListener(v -> kirim());
    }

    private void pilihTanggal() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(tanggalKejadian);
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar n = Calendar.getInstance();
            n.set(y, m, d, 12, 0, 0);
            tanggalKejadian = n.getTimeInMillis();
            tampilkanTanggal();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void tampilkanTanggal() {
        etTanggal.setText(android.text.format.DateFormat.format("dd MMM yyyy", tanggalKejadian));
    }

    private void kirim() {
        String lokasi = String.valueOf(etLokasi.getText()).trim();
        String deskripsi = String.valueOf(etDeskripsi.getText()).trim();
        if (lokasi.isEmpty()) { etLokasi.setError("Isi lokasi kejadiannya dulu ya"); return; }
        if (deskripsi.isEmpty()) { etDeskripsi.setError("Ceritakan dulu apa yang terjadi ya"); return; }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { toast("Kamu belum login."); return; }

        final Report r = new Report();
        r.category = Konstanta.Category.SEMUA[spKategori.getSelectedItemPosition()];
        r.location = lokasi;
        r.incidentDate = tanggalKejadian;
        r.description = deskripsi;
        r.urgency = Konstanta.Urgency.SEMUA[spUrgensi.getSelectedItemPosition()];
        r.reporterRole = rbKorban.isChecked() ? Konstanta.ReporterRole.KORBAN : Konstanta.ReporterRole.SAKSI;
        r.isAnonymous = cbAnonim.isChecked();
        r.respondentInfo = String.valueOf(etTerlapor.getText()).trim();

        setLoading(true);
        if (r.isAnonymous) {
            kompresLaluKirim(r);
        } else {
            FirebaseFirestore.getInstance().collection("users").document(user.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        String nama = doc.getString("name");
                        r.reporterName = nama != null ? nama : "";
                        kompresLaluKirim(r);
                    })
                    .addOnFailureListener(e -> { r.reporterName = ""; kompresLaluKirim(r); });
        }
    }

    private void kompresLaluKirim(Report r) {
        bg.execute(() -> {
            List<String> images = new ArrayList<>();
            try {
                for (Uri u : fotoUris) images.add(toBase64(u));
            } catch (IOException e) {
                runOnUiThread(() -> { setLoading(false); toast("Foto gagal diproses. Coba foto lain."); });
                return;
            }
            runOnUiThread(() -> repo.submitReport(r, images, new Callback<String>() {
                @Override public void onSuccess(String ticket) {
                    setLoading(false);
                    Intent i = new Intent(ReportFormActivity.this, TicketActivity.class);
                    i.putExtra(Konstanta.Extras.TICKET, ticket);
                    startActivity(i);
                    finish();
                }
                @Override public void onError(String message) {
                    setLoading(false);
                    toast(message);
                }
            }));
        });
    }

    /** Kecilkan (lebar maks 1024 px, JPEG, target < 300 KB). Ini jugakmembuang data EXIF/lokasi. */
    private String toBase64(Uri uri) throws IOException {
        Bitmap src;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            src = BitmapFactory.decodeStream(in);
        }
        if (src == null) throw new IOException("Tidak bisa membaca gambar");
        float scale = Math.min(1f, 1024f / src.getWidth());
        Bitmap bmp = Bitmap.createScaledBitmap(src, Math.round(src.getWidth() * scale),
                Math.round(src.getHeight() * scale), true);
        int quality = 70;
        byte[] bytes;
        do {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, out);
            bytes = out.toByteArray();
            quality -= 10;
        } while (bytes.length > 300 * 1024 && quality >= 30);
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private void setLoading(boolean on) {
        progress.setVisibility(on ? View.VISIBLE : View.GONE);
        btnKirim.setEnabled(!on);
        btnFoto.setEnabled(!on);
    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }

    @Override protected void onDestroy() { super.onDestroy(); bg.shutdown(); }
}