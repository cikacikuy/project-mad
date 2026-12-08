package com.example.kawan.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.Callback;
import com.example.kawan.data.CounselingRepository;
import com.example.kawan.model.CounselingRequest;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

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

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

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
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_counseling_request, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(
                @NonNull ViewHolder h,
                int position) {

            CounselingRequest request = data.get(position);
            float density = h.itemView.getContext().getResources().getDisplayMetrics().density;

            h.tvStudentName.setText(request.studentName);
            h.tvTopic.setText("Topik: " + request.topic);
            h.tvSchedule.setText("Jadwal pilihan: " + request.preferredDate + " • " + request.preferredTime);
            h.tvDescription.setText(
                    (request.description != null && !request.description.trim().isEmpty())
                            ? request.description
                            : "Tidak ada deskripsi tambahan."
            );

            String statusText = (request.status != null && !request.status.trim().isEmpty())
                    ? request.status
                    : "Menunggu";
            h.tvStatus.setText(statusText);

            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(12 * density);

            if ("Disetujui".equalsIgnoreCase(statusText)) {
                h.viewAccent.setBackgroundColor(Color.parseColor("#16A34A")); // Hijau
                badgeBg.setColor(Color.parseColor("#DCFCE7"));
                badgeBg.setStroke((int) (1 * density), Color.parseColor("#86EFAC"));
                h.tvStatus.setTextColor(Color.parseColor("#15803D"));
            } else if ("Ditolak".equalsIgnoreCase(statusText)) {
                h.viewAccent.setBackgroundColor(Color.parseColor("#DC2626")); // Merah
                badgeBg.setColor(Color.parseColor("#FEE2E2"));
                badgeBg.setStroke((int) (1 * density), Color.parseColor("#FCA5A5"));
                h.tvStatus.setTextColor(Color.parseColor("#B91C1C"));
            } else if ("Dijadwalkan Ulang".equalsIgnoreCase(statusText)) {
                h.viewAccent.setBackgroundColor(Color.parseColor("#0284C7")); // Biru
                badgeBg.setColor(Color.parseColor("#E0F2FE"));
                badgeBg.setStroke((int) (1 * density), Color.parseColor("#7DD3FC"));
                h.tvStatus.setTextColor(Color.parseColor("#0369A1"));
            } else {
                h.viewAccent.setBackgroundColor(Color.parseColor("#F59E0B")); // Kuning-amber (Menunggu)
                badgeBg.setColor(Color.parseColor("#FEF3C7"));
                badgeBg.setStroke((int) (1 * density), Color.parseColor("#FCD34D"));
                h.tvStatus.setTextColor(Color.parseColor("#B45309"));
            }
            h.tvStatus.setBackground(badgeBg);

            h.itemView.setOnClickListener(v -> listener.onClick(request));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final View viewAccent;
            final TextView tvStudentName, tvStatus, tvTopic, tvSchedule, tvDescription;

            ViewHolder(View v) {
                super(v);
                viewAccent = v.findViewById(R.id.viewAccent);
                tvStudentName = v.findViewById(R.id.tvStudentName);
                tvStatus = v.findViewById(R.id.tvStatus);
                tvTopic = v.findViewById(R.id.tvTopic);
                tvSchedule = v.findViewById(R.id.tvSchedule);
                tvDescription = v.findViewById(R.id.tvDescription);
            }
        }
    }

    private void showRequestActions(CounselingRequest request) {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) (22 * d), (int) (14 * d), (int) (22 * d), (int) (24 * d));
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setColor(Color.parseColor("#FFFFFF"));
        rootBg.setCornerRadii(new float[]{24 * d, 24 * d, 24 * d, 24 * d, 0, 0, 0, 0});
        root.setBackground(rootBg);

        // Handle bar atas
        View handle = new View(this);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams((int) (40 * d), (int) (4 * d));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = (int) (16 * d);
        handle.setLayoutParams(handleLp);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(Color.parseColor("#D1D5DB"));
        handleBg.setCornerRadius(2 * d);
        handle.setBackground(handleBg);
        root.addView(handle);

        // Judul & Subjudul
        TextView tvTitle = new TextView(this);
        tvTitle.setText("Tindak Lanjuti Permintaan");
        tvTitle.setTextColor(Color.parseColor("#14532D"));
        tvTitle.setTextSize(19);
        tvTitle.setTypeface(null, Typeface.BOLD);
        root.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText("Siswa: " + request.studentName + " • Topik: " + request.topic);
        tvSub.setTextColor(Color.parseColor("#4B6B58"));
        tvSub.setTextSize(13);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = (int) (4 * d);
        subLp.bottomMargin = (int) (16 * d);
        tvSub.setLayoutParams(subLp);
        root.addView(tvSub);

        // 3 Pilihan Aksi Berwarna Lembut
        root.addView(createActionOption(
                "✓  Setujui Permintaan",
                "Konfirmasi jadwal konseling sesuai pilihan siswa",
                "#DCFCE7", "#86EFAC", "#15803D", d,
                () -> {
                    sheet.dismiss();
                    showUpdateDialog(request, "Disetujui");
                }
        ));

        root.addView(createActionOption(
                "↻  Jadwalkan Ulang",
                "Ajukan tanggal atau jam pertemuan baru",
                "#E0F2FE", "#7DD3FC", "#0369A1", d,
                () -> {
                    sheet.dismiss();
                    showUpdateDialog(request, "Dijadwalkan Ulang");
                }
        ));

        root.addView(createActionOption(
                "✕  Tolak Permintaan",
                "Berikan alasan penolakan kepada siswa",
                "#FEE2E2", "#FCA5A5", "#B91C1C", d,
                () -> {
                    sheet.dismiss();
                    showUpdateDialog(request, "Ditolak");
                }
        ));

        // Tombol Batal
        MaterialButton btnCancel = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnCancel.setText("Batal");
        btnCancel.setAllCaps(false);
        btnCancel.setTextColor(Color.parseColor("#4B6B58"));
        btnCancel.setCornerRadius((int) (14 * d));
        btnCancel.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#BFE3CC")));
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * d));
        cancelLp.topMargin = (int) (6 * d);
        btnCancel.setLayoutParams(cancelLp);
        btnCancel.setOnClickListener(v -> sheet.dismiss());
        root.addView(btnCancel);

        sheet.setContentView(root);
        sheet.show();
    }

    private View createActionOption(String title, String subtitle, String bgHex, String strokeHex,
                                    String textHex, float d, Runnable onClick) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * d);
        card.setLayoutParams(lp);
        card.setCardBackgroundColor(Color.parseColor(bgHex));
        card.setStrokeColor(Color.parseColor(strokeHex));
        card.setStrokeWidth((int) (1.2f * d));
        card.setRadius(16 * d);
        card.setCardElevation(0f);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> onClick.run());

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding((int) (16 * d), (int) (12 * d), (int) (16 * d), (int) (12 * d));

        TextView tvMain = new TextView(this);
        tvMain.setText(title);
        tvMain.setTextColor(Color.parseColor(textHex));
        tvMain.setTextSize(15);
        tvMain.setTypeface(null, Typeface.BOLD);
        inner.addView(tvMain);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(subtitle);
        tvDesc.setTextColor(Color.parseColor(textHex));
        tvDesc.setAlpha(0.85f);
        tvDesc.setTextSize(12);
        inner.addView(tvDesc);

        card.addView(inner);
        return card;
    }

    private void showUpdateDialog(CounselingRequest request, String newStatus) {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) (24 * d), (int) (18 * d), (int) (24 * d), (int) (24 * d));
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setColor(Color.parseColor("#FFFFFF"));
        rootBg.setCornerRadii(new float[]{24 * d, 24 * d, 24 * d, 24 * d, 0, 0, 0, 0});
        root.setBackground(rootBg);

        // Header Status
        TextView tvTitle = new TextView(this);
        tvTitle.setText(newStatus);
        tvTitle.setTextSize(20);
        tvTitle.setTypeface(null, Typeface.BOLD);
        if ("Ditolak".equals(newStatus)) {
            tvTitle.setTextColor(Color.parseColor("#B91C1C"));
        } else if ("Dijadwalkan Ulang".equals(newStatus)) {
            tvTitle.setTextColor(Color.parseColor("#0369A1"));
        } else {
            tvTitle.setTextColor(Color.parseColor("#15803D"));
        }
        root.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText("Lengkapi pesan untuk " + request.studentName);
        tvSub.setTextColor(Color.parseColor("#4B6B58"));
        tvSub.setTextSize(13);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = (int) (4 * d);
        subLp.bottomMargin = (int) (16 * d);
        tvSub.setLayoutParams(subLp);
        root.addView(tvSub);

        // Input Respons
        TextInputLayout tilResponse = createStyledInputLayout("Respons atau alasan untuk siswa", d);
        TextInputEditText etResponse = new TextInputEditText(tilResponse.getContext());
        etResponse.setMinLines(2);
        etResponse.setGravity(Gravity.TOP);
        tilResponse.addView(etResponse);
        root.addView(tilResponse);

        TextInputEditText etDate = null;
        TextInputEditText etTime = null;

        if (!"Ditolak".equals(newStatus)) {
            // Input Tanggal (Otomatis buka Kalender saat diklik)
            TextInputLayout tilDate = createStyledInputLayout("Pilih Tanggal Konseling", d);
            etDate = new TextInputEditText(tilDate.getContext());
            etDate.setSingleLine(true);
            etDate.setFocusable(false);
            etDate.setClickable(true);
            etDate.setCursorVisible(false);
            TextInputEditText dateField = etDate;
            etDate.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                DatePickerDialog dp = new DatePickerDialog(
                        this,
                        (view, year, month, dayOfMonth) -> {
                            String formatted = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                                    dayOfMonth, month + 1, year);
                            dateField.setText(formatted);
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                );
                dp.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                dp.show();
            });
            tilDate.addView(etDate);
            root.addView(tilDate);

            // Input Waktu (Otomatis buka TimePicker saat diklik)
            TextInputLayout tilTime = createStyledInputLayout("Pilih Waktu Konseling", d);
            etTime = new TextInputEditText(tilTime.getContext());
            etTime.setSingleLine(true);
            etTime.setFocusable(false);
            etTime.setClickable(true);
            etTime.setCursorVisible(false);
            TextInputEditText timeField = etTime;
            etTime.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                new TimePickerDialog(
                        this,
                        (view, hourOfDay, minute) -> {
                            String formatted = String.format(Locale.getDefault(), "%02d:%02d",
                                    hourOfDay, minute);
                            timeField.setText(formatted);
                        },
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        true
                ).show();
            });
            tilTime.addView(etTime);
            root.addView(tilTime);

            if ("Disetujui".equals(newStatus)) {
                etDate.setText(request.preferredDate);
                etTime.setText(request.preferredTime);
            }
        }

        TextInputEditText finalDate = etDate;
        TextInputEditText finalTime = etTime;

        // Baris Tombol Simpan & Batal
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = (int) (10 * d);
        btnRow.setLayoutParams(rowLp);

        MaterialButton btnCancel = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnCancel.setText("Batal");
        btnCancel.setAllCaps(false);
        btnCancel.setTextColor(Color.parseColor("#4B6B58"));
        btnCancel.setCornerRadius((int) (14 * d));
        btnCancel.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#BFE3CC")));
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, (int) (48 * d), 1f);
        cancelLp.rightMargin = (int) (8 * d);
        btnCancel.setLayoutParams(cancelLp);
        btnCancel.setOnClickListener(v -> sheet.dismiss());
        btnRow.addView(btnCancel);

        MaterialButton btnSave = new MaterialButton(this);
        btnSave.setText("Simpan");
        btnSave.setAllCaps(false);
        btnSave.setTextColor(Color.WHITE);
        btnSave.setCornerRadius((int) (14 * d));
        btnSave.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor("Ditolak".equals(newStatus) ? "#DC2626" : "#1F7A45")
        ));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, (int) (48 * d), 1.3f);
        btnSave.setLayoutParams(saveLp);

        btnSave.setOnClickListener(v -> {
            String response = String.valueOf(etResponse.getText()).trim();
            String date = finalDate == null ? "" : String.valueOf(finalDate.getText()).trim();
            String time = finalTime == null ? "" : String.valueOf(finalTime.getText()).trim();

            if (response.isEmpty()) {
                tilResponse.setError("Isi respons untuk siswa terlebih dahulu");
                return;
            }
            tilResponse.setError(null);

            if (!"Ditolak".equals(newStatus) && (date.isEmpty() || time.isEmpty())) {
                Toast.makeText(this, "Pilih tanggal dan waktu terlebih dahulu.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSave.setEnabled(false);
            repository.updateRequest(
                    request.id,
                    newStatus,
                    response,
                    date,
                    time,
                    new Callback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            sheet.dismiss();
                            Toast.makeText(
                                    CounselingRequestsActivity.this,
                                    "Permintaan berhasil diperbarui.",
                                    Toast.LENGTH_SHORT
                            ).show();
                            loadRequests();
                        }

                        @Override
                        public void onError(String message) {
                            btnSave.setEnabled(true);
                            Toast.makeText(
                                    CounselingRequestsActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );
        });
        btnRow.addView(btnSave);
        root.addView(btnRow);

        sheet.setContentView(root);
        sheet.show();
    }

    private TextInputLayout createStyledInputLayout(String hint, float d) {
        TextInputLayout til = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        til.setHint(hint);
        til.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        til.setBoxCornerRadii(14 * d, 14 * d, 14 * d, 14 * d);
        til.setBoxStrokeColor(Color.parseColor("#1F7A45"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * d);
        til.setLayoutParams(lp);
        return til;
    }
}