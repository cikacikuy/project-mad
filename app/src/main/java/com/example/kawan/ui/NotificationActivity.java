package com.example.kawan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.Callback;
import com.example.kawan.data.NotificationRepository;
import com.example.kawan.model.AppNotification;
import com.example.kawan.model.Konstanta;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView rvNotifications;
    private TextView tvEmptyNotification;
    private TextView tvNotificationSubtitle;

    private NotificationAdapter adapter;
    private NotificationRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        findViewById(R.id.btnBackNotification).setOnClickListener(v -> finish());

        rvNotifications = findViewById(R.id.rvNotifications);
        tvEmptyNotification = findViewById(R.id.tvEmptyNotification);
        tvNotificationSubtitle = findViewById(R.id.tvNotificationSubtitle);

        setupSubtitleByRole();

        repository = new NotificationRepository();

        adapter = new NotificationAdapter(notification -> {

            // Tandai notifikasi sudah dibaca
            if (!notification.isRead) {
                repository.markAsRead(
                        notification.id,
                        new Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                // Status diperbarui melalui listener Firestore.
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(
                                        NotificationActivity.this,
                                        error,
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                );
            }

            // Navigasi berdasarkan jenis notifikasi
            if ("report".equals(notification.type)) {

                if (notification.relatedId == null ||
                        notification.relatedId.trim().isEmpty()) {
                    Toast.makeText(
                            NotificationActivity.this,
                            "Kode tiket laporan tidak ditemukan.",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                Intent intent = new Intent(
                        NotificationActivity.this,
                        ReportDetailActivity.class
                );

                intent.putExtra(
                        Konstanta.Extras.TICKET,
                        notification.relatedId
                );

                startActivity(intent);

            } else if ("counseling".equals(notification.type)) {

                // Notifikasi untuk Guru BK
                if ("bk".equals(notification.recipientRole)) {

                    if (notification.relatedId == null ||
                            notification.relatedId.trim().isEmpty()) {

                        Toast.makeText(
                                NotificationActivity.this,
                                "ID permintaan konseling tidak ditemukan.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    Intent intent = new Intent(
                            NotificationActivity.this,
                            CounselingRequestsActivity.class
                    );

                    intent.putExtra(
                            "EXTRA_COUNSELING_REQUEST_ID",
                            notification.relatedId
                    );

                    startActivity(intent);

                    // Notifikasi untuk Siswa
                } else if ("siswa".equals(notification.recipientRole)) {

                    Intent intent = new Intent(
                            NotificationActivity.this,
                            MyCounselingActivity.class
                    );

                    startActivity(intent);

                } else {

                    Toast.makeText(
                            NotificationActivity.this,
                            "Jenis penerima notifikasi tidak valid.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });

        rvNotifications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvNotifications.setAdapter(adapter);

        loadNotifications();
    }

    private void setupSubtitleByRole() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        String role = doc.getString("role");
                        if (Konstanta.Role.BK.equals(role)) {
                            tvNotificationSubtitle.setText(
                                    "Pantau laporan baru dan pengajuan konseling dari siswa."
                            );
                        } else {
                            tvNotificationSubtitle.setText(
                                    "Kabar terbaru soal laporan dan jadwal konselingmu ada di sini~"
                            );
                        }
                    }
                });
    }

    private void loadNotifications() {

        repository.listenForMyNotifications(
                new Callback<List<AppNotification>>() {

                    @Override
                    public void onSuccess(List<AppNotification> notifications) {

                        adapter.setNotifications(notifications);

                        if (notifications == null || notifications.isEmpty()) {
                            tvEmptyNotification.setVisibility(View.VISIBLE);
                            rvNotifications.setVisibility(View.GONE);
                        } else {
                            tvEmptyNotification.setVisibility(View.GONE);
                            rvNotifications.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(
                                NotificationActivity.this,
                                error,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (repository != null) {
            repository.stopListening();
        }
    }
}