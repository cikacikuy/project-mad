package com.example.kawan.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.BkRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.data.FcmTokenManager;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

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
        TextView tvGreeting = findViewById(R.id.tvGreeting);
        loadNamaGuru(tvGreeting);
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
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Keluar dari Akun?")
                    .setMessage("Anda perlu masuk kembali untuk memantau laporan dan jadwal konseling siswa.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Keluar", (dialog, which) -> {
                        new AuthRepository().logout();
                        Intent intent = new Intent(BkDashboardActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    private void setupSpinner(Spinner spinner, String[] labels, boolean isStatus) {
        spinner.setPopupBackgroundResource(R.drawable.bg_popup_dropdown);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        ) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                if (v instanceof TextView) {
                    TextView tv = (TextView) v;
                    tv.setTextColor(Color.parseColor("#14532D"));
                    tv.setTextSize(14);
                    tv.setTypeface(tv.getTypeface(), Typeface.NORMAL);
                }
                return v;
            }

            @Override
            public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = getLayoutInflater().inflate(R.layout.item_spinner_dropdown, parent, false);
                View dot = v.findViewById(R.id.viewDot);
                TextView tv = v.findViewById(R.id.tvItemText);

                String item = labels[position];
                tv.setText(item);

                String key = item == null ? "" : item.toLowerCase();
                String hex;
                if (key.equals("semua")) {
                    hex = "#1F7A45"; // Hijau utama
                } else if (isStatus) {
                    if (key.contains("diterima")) {
                        hex = "#0284C7"; // Biru
                    } else if (key.contains("diproses")) {
                        hex = "#D97706"; // Amber
                    } else if (key.contains("ditindaklanjuti")) {
                        hex = "#7C3AED"; // Ungu
                    } else {
                        hex = "#16A34A"; // Hijau (Selesai)
                    }
                } else {
                    if (key.contains("fisik")) {
                        hex = "#E11D48"; // Coral
                    } else if (key.contains("verbal")) {
                        hex = "#EA580C"; // Oranye
                    } else if (key.contains("sosial")) {
                        hex = "#0D9488"; // Toska
                    } else if (key.contains("cyber") || key.contains("siber")) {
                        hex = "#4F46E5"; // Indigo
                    } else {
                        hex = "#DB2777"; // Pink
                    }
                }

                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(Color.parseColor(hex));
                dot.setBackground(circle);

                if (spinner.getSelectedItemPosition() == position) {
                    v.setBackgroundColor(Color.parseColor("#ECFDF5"));
                    tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                } else {
                    v.setBackgroundColor(Color.TRANSPARENT);
                    tv.setTypeface(tv.getTypeface(), Typeface.NORMAL);
                }

                return v;
            }
        };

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

    private void loadNamaGuru(TextView tvGreeting) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        if (user.getDisplayName() != null && !user.getDisplayName().trim().isEmpty()) {
            tvGreeting.setText("Halo, " + user.getDisplayName().trim() + "!");
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String nama = doc.getString("name");
                        if (nama == null || nama.trim().isEmpty()) {
                            nama = doc.getString("nama");
                        }
                        if (nama != null && !nama.trim().isEmpty()) {
                            tvGreeting.setText("Halo, " + nama.trim() + "!");
                        }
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
            float density = h.itemView.getContext().getResources().getDisplayMetrics().density;
            String tanggal = DateFormat.format("dd MMM yyyy", r.createdAt).toString();

            h.title.setText(r.id + " • " + r.location);
            h.category.setText(r.category + " (" + tanggal + ")");

            boolean anonim = r.isAnonymous || r.reporterName == null || r.reporterName.trim().isEmpty();
            String peran = Konstanta.ReporterRole.SAKSI.equals(r.reporterRole) ? "Saksi" : "Korban";
            h.reporter.setText("Pelapor (" + peran + "): " + (anonim ? "Anonim" : r.reporterName));

            String urgensi = (r.urgency != null && !r.urgency.trim().isEmpty())
                    ? r.urgency.trim()
                    : "Normal";
            h.urgent.setVisibility(View.VISIBLE);
            h.urgent.setText(urgensi.toUpperCase());

            GradientDrawable urgentBg = new GradientDrawable();
            urgentBg.setCornerRadius(10 * density);

            if (Konstanta.Urgency.MENDESAK.equalsIgnoreCase(urgensi) || "Tinggi".equalsIgnoreCase(urgensi)) {
                h.accent.setBackgroundColor(Color.parseColor("#DC2626"));
                urgentBg.setColor(Color.parseColor("#FEE2E2"));
                urgentBg.setStroke((int) (1 * density), Color.parseColor("#FCA5A5"));
                h.urgent.setTextColor(Color.parseColor("#B91C1C"));
            } else if ("Sedang".equalsIgnoreCase(urgensi)) {
                h.accent.setBackgroundColor(Color.parseColor("#F59E0B"));
                urgentBg.setColor(Color.parseColor("#FEF3C7"));
                urgentBg.setStroke((int) (1 * density), Color.parseColor("#FCD34D"));
                h.urgent.setTextColor(Color.parseColor("#B45309"));
            } else {
                h.accent.setBackgroundColor(Color.parseColor("#0284C7"));
                urgentBg.setColor(Color.parseColor("#E0F2FE"));
                urgentBg.setStroke((int) (1 * density), Color.parseColor("#93C5FD"));
                h.urgent.setTextColor(Color.parseColor("#0369A1"));
            }
            h.urgent.setBackground(urgentBg);

            String statusText = (r.status != null) ? r.status : Konstanta.Status.DITERIMA;
            h.status.setText(statusText);

            GradientDrawable statusBg = new GradientDrawable();
            statusBg.setCornerRadius(12 * density);

            if (Konstanta.Status.DIPROSES.equals(statusText)) {
                statusBg.setColor(Color.parseColor("#FEF3C7"));
                statusBg.setStroke((int) (1 * density), Color.parseColor("#FCD34D"));
                h.status.setTextColor(Color.parseColor("#B45309"));
            } else if (Konstanta.Status.DITINDAKLANJUTI.equals(statusText)) {
                statusBg.setColor(Color.parseColor("#EDE9FE"));
                statusBg.setStroke((int) (1 * density), Color.parseColor("#C4B5FD"));
                h.status.setTextColor(Color.parseColor("#6D28D9"));
            } else if (Konstanta.Status.SELESAI.equals(statusText)) {
                statusBg.setColor(Color.parseColor("#DCFCE7"));
                statusBg.setStroke((int) (1 * density), Color.parseColor("#86EFAC"));
                h.status.setTextColor(Color.parseColor("#15803D"));
            } else {
                statusBg.setColor(Color.parseColor("#E0F2FE"));
                statusBg.setStroke((int) (1 * density), Color.parseColor("#7DD3FC"));
                h.status.setTextColor(Color.parseColor("#0369A1"));
            }
            h.status.setBackground(statusBg);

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