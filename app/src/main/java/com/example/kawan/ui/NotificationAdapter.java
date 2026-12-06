package com.example.kawan.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.model.AppNotification;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter
        extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private final List<AppNotification> notifications = new ArrayList<>();

    public interface OnNotificationClickListener {
        void onNotificationClick(AppNotification notification);
    }

    private final OnNotificationClickListener listener;

    public NotificationAdapter(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public void setNotifications(List<AppNotification> newNotifications) {
        notifications.clear();

        if (newNotifications != null) {
            notifications.addAll(newNotifications);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);

        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull NotificationViewHolder holder,
            int position) {

        AppNotification notification = notifications.get(position);

        holder.tvTitle.setText(notification.title);
        holder.tvMessage.setText(notification.message);

        if (notification.isRead) {
            holder.tvUnread.setVisibility(View.GONE);
        } else {
            holder.tvUnread.setVisibility(View.VISIBLE);
        }

        SimpleDateFormat formatter =
                new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

        holder.tvDate.setText(
                formatter.format(new Date(notification.createdAt))
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNotificationClick(notification);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvMessage;
        TextView tvDate;
        TextView tvUnread;

        NotificationViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvNotificationItemTitle);
            tvMessage = itemView.findViewById(R.id.tvNotificationMessage);
            tvDate = itemView.findViewById(R.id.tvNotificationDate);
            tvUnread = itemView.findViewById(R.id.tvNotificationUnread);
        }
    }
}
