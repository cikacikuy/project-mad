
package com.example.kawan.data;

import com.example.kawan.model.AppNotification;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    private ListenerRegistration listenerRegistration;

    // =====================================
    // MENYIMPAN NOTIFIKASI
    // =====================================

    public void createNotification(
            AppNotification notification,
            Callback<Void> callback) {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        if (notification == null) {
            callback.onError("Data notifikasi tidak valid.");
            return;
        }

        notification.createdAt = System.currentTimeMillis();

        db.collection("notifications")
                .add(notification)
                .addOnSuccessListener(ref ->
                        callback.onSuccess(null))
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal menyimpan notifikasi: "
                                        + e.getMessage()
                        ));
    }

    // =====================================
    // MENDENGARKAN NOTIFIKASI REAL-TIME
    // =====================================

    public void listenForMyNotifications(
            Callback<List<AppNotification>> callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(profile -> {

                    if (!profile.exists()) {
                        callback.onError("Profil akun tidak ditemukan.");
                        return;
                    }

                    String role = profile.getString("role");
                    String schoolId = profile.getString("schoolId");

                    Query query;

                    if ("bk".equals(role)) {

                        if (schoolId == null || schoolId.isEmpty()) {
                            callback.onError("School ID tidak ditemukan.");
                            return;
                        }

                        query = db.collection("notifications")
                                .whereEqualTo("recipientRole", "bk")
                                .whereEqualTo("schoolId", schoolId)
                                .orderBy(
                                        "createdAt",
                                        Query.Direction.DESCENDING
                                );

                    } else if ("siswa".equals(role)) {

                        query = db.collection("notifications")
                                .whereEqualTo(
                                        "recipientUid",
                                        user.getUid()
                                )
                                .orderBy(
                                        "createdAt",
                                        Query.Direction.DESCENDING
                                );

                    } else {
                        callback.onError("Role akun tidak valid.");
                        return;
                    }

                    stopListening();

                    listenerRegistration = query.addSnapshotListener(
                            (snapshot, error) -> {

                                if (error != null) {
                                    callback.onError(
                                            "Gagal memuat notifikasi: "
                                                    + error.getMessage()
                                    );
                                    return;
                                }

                                if (snapshot == null) return;

                                List<AppNotification> result =
                                        new ArrayList<>();

                                snapshot.getDocuments().forEach(doc -> {

                                    AppNotification notification =
                                            doc.toObject(
                                                    AppNotification.class
                                            );

                                    if (notification != null) {
                                        notification.id = doc.getId();
                                        result.add(notification);
                                    }
                                });

                                callback.onSuccess(result);
                            }
                    );
                })
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal mengambil profil: "
                                        + e.getMessage()
                        ));
    }

    // =====================================
    // MENANDAI NOTIFIKASI SUDAH DIBACA
    // =====================================

    public void markAsRead(
            String notificationId,
            Callback<Void> callback) {

        if (notificationId == null ||
                notificationId.trim().isEmpty()) {
            callback.onError("ID notifikasi tidak valid.");
            return;
        }

        db.collection("notifications")
                .document(notificationId)
                .update("isRead", true)
                .addOnSuccessListener(v ->
                        callback.onSuccess(null))
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal memperbarui notifikasi: "
                                        + e.getMessage()
                        ));
    }

    // =====================================
    // MENGHENTIKAN LISTENER
    // =====================================

    public void stopListening() {

        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }
}
