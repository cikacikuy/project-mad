
package com.example.kawan.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.model.Konstanta;

public class TicketActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        final String ticket =
                getIntent().getStringExtra(Konstanta.Extras.TICKET);

        TextView tvKode = findViewById(R.id.tvKode);

        if (ticket == null || ticket.trim().isEmpty()) {
            Toast.makeText(this,
                    "Kode tiket tidak ditemukan.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvKode.setText(ticket);

        findViewById(R.id.btnSalin).setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);

            cm.setPrimaryClip(
                    ClipData.newPlainText("Kode tiket", ticket));

            Toast.makeText(this,
                    "Kode disalin",
                    Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnBagikan).setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");

            send.putExtra(
                    Intent.EXTRA_TEXT,
                    "Kode tiket laporan KAWAN-ku: " + ticket
            );

            startActivity(
                    Intent.createChooser(send, "Bagikan kode"));
        });

        findViewById(R.id.btnBeranda).setOnClickListener(v -> {
            Intent home = new Intent(
                    this, SiswaHomeActivity.class);

            home.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(home);
            finish();
        });
    }
}
