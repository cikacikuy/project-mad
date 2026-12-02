package com.example.kawan.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BkDashboardActivity extends AppCompatActivity {

    private static final String ALL = "Semua";
    private static final int ROSE = Color.parseColor("#E8645A");

    private final List<ReportItem> allReports = new ArrayList<>();
    private final List<ReportItem> visibleReports = new ArrayList<>();

    private ReportAdapter adapter;
    private TextView tvSummary, tvEmpty;

    private String selectedStatus = ALL;
    private String selectedCategory = ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bk_dashboard);

        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvLaporan);
        ChipGroup chipStatus = findViewById(R.id.chipGroupStatus);
        ChipGroup chipCategory = findViewById(R.id.chipGroupKategori);
        MaterialButton btnKeluar = findViewById(R.id.btnKeluar);

        adapter = new ReportAdapter(visibleReports);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        setupChips(chipStatus, new String[]{ALL, "Baru", "Diproses", "Selesai"}, true);
        setupChips(chipCategory, new String[]{ALL, "Akademik", "Pribadi", "Sosial", "Perundungan"}, false);

        loadReports();

        findViewById(R.id.btnStats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));
        findViewById(R.id.btnBantuan).setOnClickListener(v ->
                startActivity(new Intent(this, HelpActivity.class)));
        findViewById(R.id.btnEdukasi).setOnClickListener(v ->
                startActivity(new Intent(this, EducationActivity.class)));

        btnKeluar.setOnClickListener(v -> {
            new AuthRepository().logout();
            Intent intent = new Intent(BkDashboardActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void setupChips(ChipGroup group, String[] labels, boolean isStatus) {
        ColorStateList bg = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{ROSE, Color.WHITE});
        ColorStateList text = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.parseColor("#6B5B57")});

        for (int i = 0; i < labels.length; i++) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(labels[i]);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipBackgroundColor(bg);
            chip.setTextColor(text);
            chip.setChecked(i == 0);
            group.addView(chip);
        }
        group.setSelectionRequired(true);

        group.setOnCheckedChangeListener((g, checkedId) -> {
            Chip chip = g.findViewById(checkedId);
            if (chip == null) return;
            if (isStatus) selectedStatus = chip.getText().toString();
            else selectedCategory = chip.getText().toString();
            applyFilter();
        });
    }

    private void loadReports() {
        // TODO: ganti dengan data asli dari BkRepository / ReportRepository
        // Argumen terakhir = nama pelapor. Kosong ("") berarti ditampilkan sebagai Anonim.
        allReports.clear();
        allReports.add(new ReportItem("Teman sering diejek di kelas", "Perundungan", "Baru", true, "Rina Putri"));
        allReports.add(new ReportItem("Nilai turun terus", "Akademik", "Diproses", false, "Dimas Aditya"));
        allReports.add(new ReportItem("Sulit bergaul di sekolah", "Sosial", "Selesai", false, ""));
        allReports.add(new ReportItem("Merasa tertekan karena keluarga", "Pribadi", "Baru", true, "Salsa Nur"));
        applyFilter();
    }

    private void applyFilter() {
        visibleReports.clear();
        for (ReportItem r : allReports) {
            boolean statusOk = ALL.equals(selectedStatus) || r.status.equals(selectedStatus);
            boolean categoryOk = ALL.equals(selectedCategory) || r.category.equals(selectedCategory);
            if (statusOk && categoryOk) visibleReports.add(r);
        }
        Collections.sort(visibleReports, (a, b) -> Boolean.compare(b.urgent, a.urgent));
        adapter.notifyDataSetChanged();

        int urgentCount = 0;
        for (ReportItem r : visibleReports) if (r.urgent) urgentCount++;
        tvSummary.setText(visibleReports.size() + " laporan • " + urgentCount + " mendesak");
        tvEmpty.setVisibility(visibleReports.isEmpty() ? View.VISIBLE : View.GONE);
    }

    static class ReportItem {
        final String title, category, status, reporter;
        final boolean urgent;

        ReportItem(String title, String category, String status, boolean urgent, String reporter) {
            this.title = title;
            this.category = category;
            this.status = status;
            this.urgent = urgent;
            this.reporter = reporter;
        }
    }

    static class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.VH> {
        private final List<ReportItem> data;

        ReportAdapter(List<ReportItem> data) {
            this.data = data;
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
            ReportItem r = data.get(position);
            h.title.setText(r.title);
            h.category.setText(r.category);
            boolean anonim = r.reporter == null || r.reporter.isEmpty();
            h.reporter.setText("Pelapor: " + (anonim ? "Anonim" : r.reporter));
            h.status.setText(r.status);
            h.urgent.setVisibility(r.urgent ? View.VISIBLE : View.GONE);
            h.accent.setBackgroundColor(Color.parseColor(r.urgent ? "#C62828" : "#E6DCD9"));

            String color;
            switch (r.status) {
                case "Diproses": color = "#F2A33A"; break;
                case "Selesai":  color = "#4CAF7D"; break;
                default:         color = "#E8645A"; break;
            }
            h.status.setBackgroundResource(R.drawable.bg_badge);
            h.status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(color)));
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
}