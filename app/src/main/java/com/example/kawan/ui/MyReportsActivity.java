package com.example.kawan.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.Callback;
import com.example.kawan.data.ReportRepository;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MyReportsActivity extends AppCompatActivity {

    private RecyclerView rvReports;
    private ProgressBar progress;
    private TextView tvEmpty;
    private final ReportRepository repo = new ReportRepository();
    private final List<Report> list = new ArrayList<>();
    private MyReportAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        rvReports = findViewById(R.id.rvLaporan);
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);

        btnBack.setOnClickListener(v -> finish());

        adapter = new MyReportAdapter(list, report -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Kode Tiket", report.id));
            }
            Toast.makeText(this, "Kode tiket " + report.id + " disalin!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, CheckStatusActivity.class);
            intent.putExtra(Konstanta.Extras.TICKET, report.id);
            startActivity(intent);
        });

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        rvReports.setAdapter(adapter);

        loadReports();
    }

    private void loadReports() {
        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        repo.getMyReports(new Callback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> data) {
                progress.setVisibility(View.GONE);
                list.clear();
                list.addAll(data);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(MyReportsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    interface OnItemClick {
        void onClick(Report report);
    }

    static class MyReportAdapter extends RecyclerView.Adapter<MyReportAdapter.VH> {
        private final List<Report> items;
        private final OnItemClick listener;

        MyReportAdapter(List<Report> items, OnItemClick listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Report r = items.get(position);
            boolean urgent = Konstanta.Urgency.MENDESAK.equals(r.urgency);
            h.tvUrgent.setVisibility(urgent ? View.VISIBLE : View.GONE);

            String tanggal = DateFormat.format("dd MMM yyyy", r.createdAt).toString();
            h.tvTitle.setText("Tiket: " + r.id);
            h.tvCategory.setText(r.category + " • " + r.location + " (" + tanggal + ")");
            h.tvReporter.setText(r.isAnonymous ? "Mode: Anonim" : "Mode: Dengan Nama (" + r.reporterName + ")");

            h.tvStatus.setText(r.status);
            int statusColor = getStatusColor(r.status);
            h.viewAccent.setBackgroundColor(urgent ? Color.parseColor("#E11D48") : statusColor);

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(24f);
            bg.setColor(statusColor);
            h.tvStatus.setBackground(bg);

            h.itemView.setOnClickListener(v -> listener.onClick(r));
        }

        private int getStatusColor(String status) {
            if (Konstanta.Status.DIPROSES.equals(status)) return Color.parseColor("#D97706");        // Kuning-Amber
            if (Konstanta.Status.DITINDAKLANJUTI.equals(status)) return Color.parseColor("#7C3AED"); // Ungu
            if (Konstanta.Status.SELESAI.equals(status)) return Color.parseColor("#16A34A");         // Hijau
            return Color.parseColor("#0284C7");                                                      // Biru (Diterima)
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            View viewAccent;
            TextView tvUrgent, tvTitle, tvCategory, tvReporter, tvStatus;

            VH(@NonNull View itemView) {
                super(itemView);
                viewAccent = itemView.findViewById(R.id.viewAccent);
                tvUrgent = itemView.findViewById(R.id.tvUrgent);
                tvTitle = itemView.findViewById(R.id.tvTitle);
                tvCategory = itemView.findViewById(R.id.tvCategory);
                tvReporter = itemView.findViewById(R.id.tvReporter);
                tvStatus = itemView.findViewById(R.id.tvStatus);
            }
        }
    }
}