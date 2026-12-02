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

        String ticketCode = getIntent().getStringExtra(Konstanta.Extras.TICKET);
        if (ticketCode == null) ticketCode = "-";

        TextView tvTicketCode = findViewById(R.id.tvTicketCode);
        tvTicketCode.setText(ticketCode);

        final String finalCode = ticketCode;
        findViewById(R.id.btnSalin).setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cb.setPrimaryClip(ClipData.newPlainText("Kode Tiket KAWAN", finalCode));
            Toast.makeText(this, "Kode tiket berhasil disalin", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnBagikan).setOnClickListener(v -> {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Kode tiket laporan KAWAN-ku: " + finalCode);
            startActivity(Intent.createChooser(sendIntent, "Bagikan kode tiket"));
        });

        findViewById(R.id.btnSelesai).setOnClickListener(v -> finish());
    }
}