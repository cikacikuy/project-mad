package com.example.kawan.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.model.CounselingRequest;

import java.util.List;

public class MyCounselingAdapter
        extends RecyclerView.Adapter<MyCounselingAdapter.RequestViewHolder> {

    private List<CounselingRequest> requests;

    public MyCounselingAdapter(List<CounselingRequest> requests) {
        this.requests = requests;
    }

    public void setData(List<CounselingRequest> newRequests) {
        this.requests = newRequests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        Context context = parent.getContext();

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 18), dp(context, 16), dp(context, 18), dp(context, 16));

        // Background kartu putih membulat 20dp + stroke #BFE3CC
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setShape(GradientDrawable.RECTANGLE);
        cardBg.setColor(Color.WHITE);
        cardBg.setCornerRadius(dp(context, 20));
        cardBg.setStroke(dp(context, 1), Color.parseColor("#BFE3CC"));
        card.setBackground(cardBg);

        RecyclerView.LayoutParams params =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(context, 12);
        card.setLayoutParams(params);

        return new RequestViewHolder(card);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RequestViewHolder holder, int position) {

        Context context = holder.container.getContext();
        CounselingRequest request = requests.get(position);

        holder.container.removeAllViews();

        // 1. HEADER: BADGE STATUS DI ATAS
        String statusText = (request.status == null || request.status.trim().isEmpty())
                ? "Menunggu Konfirmasi"
                : request.status;

        TextView badgeStatus = new TextView(context);
        badgeStatus.setText(statusText);
        badgeStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badgeStatus.setTypeface(null, Typeface.BOLD);
        badgeStatus.setTextColor(getStatusTextColor(statusText));
        badgeStatus.setPadding(dp(context, 12), dp(context, 4), dp(context, 12), dp(context, 4));

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.RECTANGLE);
        badgeBg.setColor(getStatusBgColor(statusText));
        badgeBg.setCornerRadius(dp(context, 12));
        badgeStatus.setBackground(badgeBg);

        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        badgeParams.bottomMargin = dp(context, 10);
        badgeStatus.setLayoutParams(badgeParams);
        holder.container.addView(badgeStatus);

        // 2. TOPIK KONSELING
        TextView tvTopic = addText(
                holder,
                request.topic != null ? request.topic : "Konseling",
                true,
                16,
                "#14532D"
        );
        tvTopic.setPadding(0, 0, 0, dp(context, 4));

        // 3. DESKRIPSI
        if (request.description != null && !request.description.trim().isEmpty()) {
            TextView tvDesc = addText(holder, request.description, false, 13, "#4B6B58");
            tvDesc.setLineSpacing(dp(context, 2), 1.0f);
            tvDesc.setPadding(0, 0, 0, dp(context, 10));
        }

        // 4. PREFERENSI WAKTU SISWA
        String prefInfo = "Preferensi: " + safeText(request.preferredDate) + " • " + safeText(request.preferredTime);
        TextView tvPref = addText(holder, prefInfo, false, 12, "#789084");
        tvPref.setPadding(0, 0, 0, dp(context, 4));

        // 5. KOTAK JADWAL TERKONFIRMASI & BALASAN BK (JIKA ADA)
        boolean hasSchedule = (request.scheduledDate != null && !request.scheduledDate.isEmpty())
                || (request.scheduledTime != null && !request.scheduledTime.isEmpty());
        boolean hasResponse = request.bkResponse != null && !request.bkResponse.trim().isEmpty();

        if (hasSchedule || hasResponse) {
            LinearLayout infoBox = new LinearLayout(context);
            infoBox.setOrientation(LinearLayout.VERTICAL);
            infoBox.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));

            GradientDrawable boxBg = new GradientDrawable();
            boxBg.setShape(GradientDrawable.RECTANGLE);
            boxBg.setColor(Color.parseColor("#FFF8EE"));
            boxBg.setCornerRadius(dp(context, 14));
            boxBg.setStroke(dp(context, 1), Color.parseColor("#FCD9B6"));
            infoBox.setBackground(boxBg);

            LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            boxParams.topMargin = dp(context, 8);
            infoBox.setLayoutParams(boxParams);

            if (hasSchedule) {
                TextView tvSched = new TextView(context);
                tvSched.setText("Jadwal Konseling: " + safeText(request.scheduledDate) + " (" + safeText(request.scheduledTime) + ")");
                tvSched.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                tvSched.setTypeface(null, Typeface.BOLD);
                tvSched.setTextColor(Color.parseColor("#7C3F00"));
                infoBox.addView(tvSched);
            }

            if (hasResponse) {
                TextView tvReply = new TextView(context);
                tvReply.setText("Catatan Guru BK: " + request.bkResponse.trim());
                tvReply.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                tvReply.setTextColor(Color.parseColor("#5C4033"));
                if (hasSchedule) {
                    tvReply.setPadding(0, dp(context, 4), 0, 0);
                }
                infoBox.addView(tvReply);
            }

            holder.container.addView(infoBox);
        }
    }

    private TextView addText(
            RequestViewHolder holder,
            String value,
            boolean bold,
            int sizeSp,
            String hexColor) {

        TextView text = new TextView(holder.container.getContext());
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        text.setTextColor(Color.parseColor(hexColor));

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        holder.container.addView(text);
        return text;
    }

    private int getStatusTextColor(String status) {
        if ("Disetujui".equalsIgnoreCase(status)) {
            return Color.parseColor("#1F7A45");
        }
        if ("Ditolak".equalsIgnoreCase(status)) {
            return Color.parseColor("#B93632");
        }
        if ("Dijadwalkan Ulang".equalsIgnoreCase(status)) {
            return Color.parseColor("#C26D18");
        }
        return Color.parseColor("#4B6B58");
    }

    private int getStatusBgColor(String status) {
        if ("Disetujui".equalsIgnoreCase(status)) {
            return Color.parseColor("#E6F4EC");
        }
        if ("Ditolak".equalsIgnoreCase(status)) {
            return Color.parseColor("#FDECEC");
        }
        if ("Dijadwalkan Ulang".equalsIgnoreCase(status)) {
            return Color.parseColor("#FFF4E5");
        }
        return Color.parseColor("#F0F4F2");
    }

    private String safeText(String val) {
        return (val == null || val.trim().isEmpty()) ? "-" : val.trim();
    }

    private int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        );
    }

    @Override
    public int getItemCount() {
        return requests == null ? 0 : requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {

        LinearLayout container;

        public RequestViewHolder(@NonNull LinearLayout itemView) {
            super(itemView);
            container = itemView;
        }
    }
}