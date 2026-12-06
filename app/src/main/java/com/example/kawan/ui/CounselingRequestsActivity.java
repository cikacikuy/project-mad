package com.example.kawan.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.app.AlertDialog;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.Callback;
import com.example.kawan.data.CounselingRepository;
import com.example.kawan.model.CounselingRequest;

import java.util.ArrayList;
import java.util.List;

public class CounselingRequestsActivity extends AppCompatActivity {
    private static final String EXTRA_COUNSELING_REQUEST_ID =
            "EXTRA_COUNSELING_REQUEST_ID";

    private String targetRequestId = "";

    private final CounselingRepository repository =
            new CounselingRepository();

    private final List<CounselingRequest> requests =
            new ArrayList<>();

    private RequestAdapter adapter;

    private TextView tvSummary;
    private TextView tvEmpty;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counseling_requests);
        targetRequestId = getIntent().getStringExtra(
                EXTRA_COUNSELING_REQUEST_ID
        );

        if (targetRequestId == null) {
            targetRequestId = "";
        }

        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvCounseling);

        findViewById(R.id.btnBack).setOnClickListener(v ->
                finish());

        adapter = new RequestAdapter(requests, this::showRequestActions);

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        loadRequests();
    }

    private void loadRequests() {
        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        repository.getAllRequests(
                new Callback<List<CounselingRequest>>() {

                    @Override
                    public void onSuccess(List<CounselingRequest> data) {
                        progress.setVisibility(View.GONE);

                        requests.clear();
                        requests.addAll(data);

                        adapter.notifyDataSetChanged();

// Cari permintaan yang dibuka dari notifikasi
                        if (!targetRequestId.isEmpty()) {

                            boolean found = false;

                            for (CounselingRequest request : requests) {

                                if (targetRequestId.equals(request.id)) {
                                    found = true;

                                    targetRequestId = "";

                                    if ("Menunggu".equals(request.status)) {

                                        showRequestActions(request);

                                    } else {

                                        Toast.makeText(
                                                CounselingRequestsActivity.this,
                                                "Permintaan ini sudah diproses dengan status: "
                                                        + request.status,
                                                Toast.LENGTH_LONG
                                        ).show();
                                    }
                                    break;
                                }
                            }

                            if (!found) {
                                targetRequestId = "";

                                Toast.makeText(
                                        CounselingRequestsActivity.this,
                                        "Permintaan konseling tidak ditemukan.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        int waitingCount = 0;

                        for (CounselingRequest request : requests) {
                            if ("Menunggu".equals(request.status)) {
                                waitingCount++;
                            }
                        }

                        tvSummary.setText(
                                requests.size() + " permintaan • "
                                        + waitingCount + " menunggu"
                        );

                        tvEmpty.setVisibility(
                                requests.isEmpty() ? View.VISIBLE : View.GONE
                        );
                    }

                    @Override
                    public void onError(String message) {
                        progress.setVisibility(View.GONE);

                        Toast.makeText(
                                CounselingRequestsActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();

                        tvSummary.setText("Gagal memuat permintaan");
                        tvEmpty.setVisibility(View.VISIBLE);
                    }
                });
    }

    static class RequestAdapter
            extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

        private final List<CounselingRequest> data;
        private final OnRequestClickListener listener;

        interface OnRequestClickListener {
            void onClick(CounselingRequest request);
        }

        RequestAdapter(
                List<CounselingRequest> data,
                OnRequestClickListener listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType) {

            LinearLayout container = new LinearLayout(
                    parent.getContext()
            );

            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(40, 32, 40, 32);
            container.setBackgroundColor(
                    parent.getContext().getColor(R.color.kawan_white)
            );

            RecyclerView.LayoutParams params =
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = 24;
            container.setLayoutParams(params);

            TextView content = new TextView(parent.getContext());
            content.setTextColor(
                    parent.getContext().getColor(R.color.kawan_text)
            );
            content.setTextSize(14);
            container.addView(content);

            return new ViewHolder(container, content);
        }

        @Override
        public void onBindViewHolder(
                @NonNull ViewHolder holder,
                int position) {

            CounselingRequest request = data.get(position);

            String text =
                    request.studentName
                            + "\n\nTopik: " + request.topic
                            + "\nTanggal pilihan: " + request.preferredDate
                            + "\nWaktu pilihan: " + request.preferredTime
                            + "\nStatus: " + request.status
                            + "\n\nDeskripsi:\n" + request.description;

            holder.content.setText(text);
            holder.itemView.setOnClickListener(v ->
                    listener.onClick(request));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {

            TextView content;

            ViewHolder(View itemView, TextView content) {
                super(itemView);
                this.content = content;
            }
        }
    }

    private void showRequestActions(CounselingRequest request) {

        String[] actions = {
                "Setujui Permintaan",
                "Tolak Permintaan",
                "Jadwalkan Ulang"
        };

        new AlertDialog.Builder(this)
                .setTitle("Permintaan dari " + request.studentName)
                .setItems(actions, (dialog, which) -> {

                    if (which == 0) {
                        showUpdateDialog(request, "Disetujui");
                    } else if (which == 1) {
                        showUpdateDialog(request, "Ditolak");
                    } else {
                        showUpdateDialog(request, "Dijadwalkan Ulang");
                    }

                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showUpdateDialog(
            CounselingRequest request,
            String newStatus) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 16, 48, 8);

        EditText etResponse = new EditText(this);
        etResponse.setHint("Respons atau alasan untuk siswa");
        etResponse.setMinLines(2);
        etResponse.setGravity(android.view.Gravity.TOP);
        layout.addView(etResponse);

        EditText etDate = null;
        EditText etTime = null;

        if (!"Ditolak".equals(newStatus)) {

            etDate = new EditText(this);
            etDate.setHint("Tanggal (contoh: 10 Desember 2026)");
            etDate.setSingleLine(true);

            etTime = new EditText(this);
            etTime.setHint("Waktu (contoh: 13:00)");
            etTime.setSingleLine(true);

            if ("Disetujui".equals(newStatus)) {
                etDate.setText(request.preferredDate);
                etTime.setText(request.preferredTime);
            }

            layout.addView(etDate);
            layout.addView(etTime);
        }

        EditText finalDate = etDate;
        EditText finalTime = etTime;

        new AlertDialog.Builder(this)
                .setTitle(newStatus)
                .setView(layout)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (dialog, which) -> {

                    String response = etResponse.getText().toString().trim();

                    String date = finalDate == null
                            ? "" : finalDate.getText().toString().trim();

                    String time = finalTime == null
                            ? "" : finalTime.getText().toString().trim();

                    if (response.isEmpty()) {
                        Toast.makeText(this,
                                "Isi respons untuk siswa terlebih dahulu.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!"Ditolak".equals(newStatus)
                            && (date.isEmpty() || time.isEmpty())) {
                        Toast.makeText(this,
                                "Tanggal dan waktu harus diisi.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    repository.updateRequest(
                            request.id,
                            newStatus,
                            response,
                            date,
                            time,
                            new Callback<Void>() {

                                @Override
                                public void onSuccess(Void result) {
                                    Toast.makeText(
                                            CounselingRequestsActivity.this,
                                            "Permintaan berhasil diperbarui.",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadRequests();
                                }

                                @Override
                                public void onError(String message) {
                                    Toast.makeText(
                                            CounselingRequestsActivity.this,
                                            message,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );
                })
                .show();
    }
}
