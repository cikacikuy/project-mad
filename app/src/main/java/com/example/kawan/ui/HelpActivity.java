
package com.example.kawan.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;

public class HelpActivity extends AppCompatActivity {

    private static final String NOMOR_SAPA_TELP = "129";
    private static final String NOMOR_SAPA_WA = "628111129129";

    private static final String TEMPLATE_PESAN =
            "Halo Bapak/Ibu Guru BK, saya ingin berkonsultasi mengenai kejadian perundungan yang saya alami/saksikan. Kapan kiranya saya bisa menemui Bapak/Ibu secara aman?";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Kontak BK belum tersedia karena sekolah masih simulasi
        findViewById(R.id.btnWaBk).setEnabled(false);
        findViewById(R.id.btnCallBk).setEnabled(false);

        findViewById(R.id.btnCopyTemplate).setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);

            cb.setPrimaryClip(
                    ClipData.newPlainText("Template Pesan BK", TEMPLATE_PESAN)
            );

            Toast.makeText(
                    this,
                    "Contoh pesan berhasil disalin",
                    Toast.LENGTH_SHORT
            ).show();
        });

        findViewById(R.id.btnCallSapa).setOnClickListener(v ->
                dialNumber(NOMOR_SAPA_TELP));

        findViewById(R.id.btnWaSapa).setOnClickListener(v ->
                openUrl("https://wa.me/" + NOMOR_SAPA_WA
                        + "?text=" + Uri.encode(
                        "Halo SAPA 129, saya membutuhkan bantuan terkait kasus perundungan."
                )));
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Tidak ada aplikasi untuk membuka tautan ini",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void dialNumber(String phone) {
        try {
            startActivity(new Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:" + phone)
            ));
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Aplikasi telepon tidak tersedia",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
