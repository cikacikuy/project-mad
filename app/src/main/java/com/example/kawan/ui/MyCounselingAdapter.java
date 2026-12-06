
package com.example.kawan.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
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

        LinearLayout card = new LinearLayout(parent.getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 18, 20, 18);
        card.setBackgroundColor(Color.WHITE);

        RecyclerView.LayoutParams params =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = 16;
        card.setLayoutParams(params);

        return new RequestViewHolder(card);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RequestViewHolder holder, int position) {

        CounselingRequest request = requests.get(position);

        holder.container.removeAllViews();

        addText(holder, "Topik: " + request.topic, true, 17);

        addText(holder, "Deskripsi: " + request.description, false, 14);

        addText(
                holder,
                "Tanggal pilihan: " + request.preferredDate,
                false,
                14
        );

        addText(
                holder,
                "Waktu pilihan: " + request.preferredTime,
                false,
                14
        );

        TextView status = addText(
                holder,
                "Status: " + request.status,
                true,
                15
        );

        status.setTextColor(getStatusColor(request.status));

        if (request.scheduledDate != null
                && !request.scheduledDate.isEmpty()) {

            addText(
                    holder,
                    "Tanggal jadwal: " + request.scheduledDate,
                    true,
                    14
            );
        }

        if (request.scheduledTime != null
                && !request.scheduledTime.isEmpty()) {

            addText(
                    holder,
                    "Waktu jadwal: " + request.scheduledTime,
                    true,
                    14
            );
        }

        if (request.bkResponse != null
                && !request.bkResponse.trim().isEmpty()) {

            addText(
                    holder,
                    "Balasan Guru BK: " + request.bkResponse,
                    false,
                    14
            );
        }
    }

    private TextView addText(
            RequestViewHolder holder,
            String value,
            boolean bold,
            int size) {

        TextView text = new TextView(holder.container.getContext());

        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.rgb(52, 35, 95));

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        text.setPadding(0, 4, 0, 8);

        holder.container.addView(text);

        return text;
    }

    private int getStatusColor(String status) {

        if ("Disetujui".equals(status)) {
            return Color.rgb(39, 128, 79);
        }

        if ("Ditolak".equals(status)) {
            return Color.rgb(190, 55, 55);
        }

        if ("Dijadwalkan Ulang".equals(status)) {
            return Color.rgb(190, 125, 25);
        }

        return Color.rgb(100, 100, 100);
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
