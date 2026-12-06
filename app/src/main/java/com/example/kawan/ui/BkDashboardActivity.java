package com.example.kawan.ui;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.BkRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.example.kawan.data.FcmTokenManager;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BkDashboardActivity extends AppCompatActivity {

    private static final String ALL = "Semua";

    private final BkRepository bkRepo = new BkRepository();
    private final List<Report> allReports = new ArrayList<>();
    private final List<Report> visibleReports = new ArrayList<>();

    private ReportAdapter adapter;
    private TextView tvSummary, tvEmpty;
    private ProgressBar progress;

    private String selectedStatus = ALL;
    private String selectedCategory = ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bk_dashboard);
        new FcmTokenManager().registerToken();
        requestNotificationPermission();

        findViewById(R.id.btnNotifikasi).setOnClickListener(v -> {
            Intent intent = new Intent(
                    BkDashboardActivity.this,
                    NotificationActivity.class
            );
            startActivity(intent);
        });

        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);
        RecyclerView rv = findViewById(R.id.rvLaporan);
        Spinner spinnerStatus = findViewById(R.id.spinnerStatus);
        Spinner spinnerCategory = findViewById(R.id.spinnerKategori);
        MaterialButton btnKeluar = findViewById(R.id.btnKeluar);
        MaterialButton btnStats = findViewById(R.id.btnStats);
        MaterialButton btnKonseling = findViewById(R.id.btnKonseling);

        adapter = new ReportAdapter(visibleReports, report -> {
            Intent intent = new Intent(BkDashboardActivity.this, ReportDetailActivity.class);
            intent.putExtra(Konstanta.Extras.TICKET, report.id);
            startActivity(intent);
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        String[] statusOptions = new String[]{
                ALL,
                Konstanta.Status.DITERIMA,
                Konstanta.Status.DIPROSES,
                Konstanta.Status.DITINDAKLANJUTI,
                Konstanta.Status.SELESAI
        };
        String[] categoryOptions = new String[]{
                ALL,
                Konstanta.Category.FISIK,
                Konstanta.Category.VERBAL,
                Konstanta.Category.SOSIAL,
                Konstanta.Category.SIBER
        };

        setupSpinner(spinnerStatus, statusOptions, true);
        setupSpinner(spinnerCategory, categoryOptions, false);

        btnStats.setOnClickListener(v ->
                startActivity(new Intent(BkDashboardActivity.this, StatsActivity.class)));

        btnKonseling.setOnClickListener(v ->
                startActivity(new Intent(
                        BkDashboardActivity.this,
                        CounselingRequestsActivity.class
                )));

        btnKeluar.setOnClickListener(v -> {
            new AuthRepository().logout();
            Intent intent = new Intent(BkDashboardActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    private void setupSpinner(Spinner spinner, String[] labels, boolean isStatus) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(
                    AdapterView<?> parent,
                    View view,
                    int position,
                    long id
            ) {
                String selected = parent.getItemAtPosition(position).toString();

                if (isStatus) {
                    selectedStatus = selected;
                } else {
                    selectedCategory = selected;
                }

                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Tidak melakukan apa-apa
            }
        });
    }

    private void loadReports() {
        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        bkRepo.getAllReports(new Callback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> data) {
                progress.setVisibility(View.GONE);
                allReports.clear();
                allReports.addAll(data);
                applyFilter();
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(BkDashboardActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void applyFilter() {
        visibleReports.clear();
        for (Report r : allReports) {
            boolean statusOk = ALL.equals(selectedStatus) || selectedStatus.equals(r.status);
            boolean categoryOk = ALL.equals(selectedCategory) || selectedCategory.equals(r.category);
            if (statusOk && categoryOk) visibleReports.add(r);
        }

        Collections.sort(visibleReports, (a, b) -> {
            boolean aUrgent = Konstanta.Urgency.MENDESAK.equals(a.urgency);
            boolean bUrgent = Konstanta.Urgency.MENDESAK.equals(b.urgency);
            if (aUrgent != bUrgent) return Boolean.compare(bUrgent, aUrgent);
            return Long.compare(b.createdAt, a.createdAt);
        });

        adapter.notifyDataSetChanged();

        int urgentCount = 0;
        for (Report r : visibleReports) {
            if (Konstanta.Urgency.MENDESAK.equals(r.urgency)) urgentCount++;
        }
        tvSummary.setText(visibleReports.size() + " laporan • " + urgentCount + " mendesak");
        tvEmpty.setVisibility(visibleReports.isEmpty() ? View.VISIBLE : View.GONE);
    }

    interface OnReportClickListener {
        void onReportClick(Report report);
    }

    static class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.VH> {
        private final List<Report> data;
        private final OnReportClickListener listener;

        ReportAdapter(List<Report> data, OnReportClickListener listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_report, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Report r = data.get(position);
            boolean urgent = Konstanta.Urgency.MENDESAK.equals(r.urgency);
            String tanggal = DateFormat.format("dd MMM yyyy", r.createdAt).toString();

            h.title.setText(r.id + " • " + r.location);
            h.category.setText(r.category + " (" + tanggal + ")");

            boolean anonim = r.isAnonymous || r.reporterName == null || r.reporterName.trim().isEmpty();
            String peran = Konstanta.ReporterRole.SAKSI.equals(r.reporterRole) ? "Saksi" : "Korban";
            h.reporter.setText("Pelapor (" + peran + "): " + (anonim ? "Anonim" : r.reporterName));

            h.status.setText(r.status);
            h.urgent.setVisibility(urgent ? View.VISIBLE : View.GONE);

            int accentRes = urgent ? R.color.urgensi_mendesak : R.color.kawan_sage_soft;
            h.accent.setBackgroundColor(ContextCompat.getColor(h.itemView.getContext(), accentRes));

            int badgeColorRes;
            if (Konstanta.Status.DIPROSES.equals(r.status)) {
                badgeColorRes = R.color.status_diproses;
            } else if (Konstanta.Status.DITINDAKLANJUTI.equals(r.status)) {
                badgeColorRes = R.color.status_tindaklanjut;
            } else if (Konstanta.Status.SELESAI.equals(r.status)) {
                badgeColorRes = R.color.status_selesai;
            } else {
                badgeColorRes = R.color.status_diterima;
            }

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(24f);
            bg.setColor(ContextCompat.getColor(h.itemView.getContext(), badgeColorRes));
            h.status.setBackground(bg);

            h.itemView.setOnClickListener(v -> listener.onReportClick(r));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final TextView title, category, status, urgent, reporter;
            final View accent;

            VH(View v) {
                super(v);
                title = v.findViewById(R.id.tvTitle);
                category = v.findViewById(R.id.tvCategory);
                reporter = v.findViewById(R.id.tvReporter);
                status = v.findViewById(R.id.tvStatus);
                urgent = v.findViewById(R.id.tvUrgent);
                accent = v.findViewById(R.id.viewAccent);
            }
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100
                );
            }
        }
    }
}