package com.example.kawan.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;

public class HelpActivity extends AppCompatActivity {

    // TODO: isi sesuai sekolah simulasi (asumsi, tulis di laporan)
    private static final String KONTAK_BK =
            "Ruang BK SMA XYZ\nJam layanan: Senin-Jumat, 07.00-15.00\n"
                    + "Telepon: (isi nomor sekolah)";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        ((TextView) findViewById(R.id.tvKontakBk)).setText(KONTAK_BK);

        findViewById(R.id.btnCall129).setOnClickListener(v ->
                buka(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:129"))));
        findViewById(R.id.btnWa129).setOnClickListener(v ->
                buka(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/628111129129"))));

        LinearLayout faq = findViewById(R.id.faqContainer);

        AccordionHelper.addItem(this, faq,
                "Bagaimana cara membuat laporan?",
                "Dari beranda, pilih menu Lapor. Isi formulir, lampirkan foto "
                        + "bukti jika ada, lalu kirim. Setelah terkirim, kamu akan "
                        + "mendapat kode tiket.");

        AccordionHelper.addItem(this, faq,
                "Apa itu kode tiket?",
                "Kode tiket adalah kode unik untuk laporanmu. Simpan kode ini "
                        + "karena dipakai untuk mengecek perkembangan laporan.");

        AccordionHelper.addItem(this, faq,
                "Bagaimana cara mengecek status laporan?",
                "Buka menu Cek Status, lalu masukkan kode tiketmu. Kamu akan "
                        + "melihat status terbaru dan pesan dari Guru BK. Aplikasi ini "
                        + "belum punya notifikasi, jadi buka layar Cek Status secara "
                        + "berkala ya.");

        AccordionHelper.addItem(this, faq,
                "Apakah identitasku aman kalau melapor anonim?",
                "Identitasmu disembunyikan dari Guru BK. Aplikasi tetap "
                        + "mencatat akun yang membuat laporan untuk mencegah "
                        + "penyalahgunaan, tapi Guru BK tidak bisa melihatnya.");

        AccordionHelper.addItem(this, faq,
                "Berapa foto bukti yang bisa dilampirkan?",
                "Maksimal 3 foto per laporan. Foto dikecilkan otomatis sebelum "
                        + "dikirim dan hanya bisa dilihat Guru BK.");

        AccordionHelper.addItem(this, faq,
                "Apa yang terjadi setelah aku melapor?",
                "Guru BK membaca dan memeriksa laporanmu, lalu mengubah status: "
                        + "Diterima, Diproses, Ditindaklanjuti, Selesai. Laporan "
                        + "diperiksa dulu dan belum dianggap terbukti. Guru BK juga bisa "
                        + "mengirim pesan kepadamu lewat riwayat status.");

        AccordionHelper.addItem(this, faq,
                "Bagaimana kalau situasinya mendesak?",
                "Pilih urgensi Mendesak saat melapor, tapi jangan hanya "
                        + "menunggu aplikasi. Kalau kamu merasa tidak aman, segera "
                        + "minta bantuan guru atau orang dewasa yang kamu percaya, atau "
                        + "hubungi SAPA 129 di atas.");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void buka(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Tidak ada aplikasi yang bisa membuka ini",
                    Toast.LENGTH_SHORT).show();
        }
    }
}