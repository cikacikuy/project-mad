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
import com.google.android.material.button.MaterialButton;

public class HelpActivity extends AppCompatActivity {

    // Nomor kontak simulasi sekolah & kontak resmi SAPA 129
    private static final String NOMOR_BK_TELP = "081234567890";
    private static final String NOMOR_BK_WA = "6281234567890";
    private static final String NOMOR_SAPA_TELP = "129";
    private static final String NOMOR_SAPA_WA = "628111129129";

    private static final String TEMPLATE_BK =
            "Halo Bapak/Ibu Guru BK SMA XYZ, saya ingin berkonsultasi mengenai kejadian perundungan yang saya alami/saksikan. Kapan kiranya saya bisa menemui Bapak/Ibu secara aman?";

    private static final String TEMPLATE_SAPA =
            "Halo Layanan SAPA 129, saya siswa SMA ingin mengadukan/berkonsultasi terkait kasus perundungan (bullying).";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnWaBk = findViewById(R.id.btnWaBk);
        MaterialButton btnCallBk = findViewById(R.id.btnCallBk);
        MaterialButton btnCopyTemplate = findViewById(R.id.btnCopyTemplate);
        MaterialButton btnCallSapa = findViewById(R.id.btnCallSapa);
        MaterialButton btnWaSapa = findViewById(R.id.btnWaSapa);

        btnBack.setOnClickListener(v -> finish());

        btnWaBk.setOnClickListener(v -> bukaWhatsApp(NOMOR_BK_WA, TEMPLATE_BK));
        btnCallBk.setOnClickListener(v -> bukaTelepon(NOMOR_BK_TELP));

        btnCopyTemplate.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Template Guru BK", TEMPLATE_BK));
                Toast.makeText(this, "Template pesan disalin ke clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        btnCallSapa.setOnClickListener(v -> bukaTelepon(NOMOR_SAPA_TELP));
        btnWaSapa.setOnClickListener(v -> bukaWhatsApp(NOMOR_SAPA_WA, TEMPLATE_SAPA));
    }

    private void bukaTelepon(String nomor) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + nomor));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak dapat membuka aplikasi telepon.", Toast.LENGTH_SHORT).show();
        }
    }

    private void bukaWhatsApp(String nomorInternasional, String pesan) {
        try {
            String url = "https://wa.me/" + nomorInternasional + "?text=" + Uri.encode(pesan);
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp tidak terpasang di perangkat ini.", Toast.LENGTH_SHORT).show();
        }
    }
}