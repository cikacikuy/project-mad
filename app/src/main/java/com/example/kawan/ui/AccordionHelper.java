package com.example.kawan.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.kawan.R;

public class AccordionHelper {

    public static void addItem(Context ctx, LinearLayout container,
                               String title, String body) {
        View item = LayoutInflater.from(ctx)
                .inflate(R.layout.item_accordion, container, false);
        TextView tvTitle = item.findViewById(R.id.tvTitle);
        TextView tvBody = item.findViewById(R.id.tvBody);
        TextView tvArrow = item.findViewById(R.id.tvArrow);

        tvTitle.setText(title);
        tvBody.setText(body);

        item.setOnClickListener(v -> {
            boolean terbuka = tvBody.getVisibility() == View.VISIBLE;
            tvBody.setVisibility(terbuka ? View.GONE : View.VISIBLE);
            tvArrow.setText(terbuka ? "▼" : "▲");
        });

        container.addView(item);
    }
}