
package com.example.kawan.data;

import com.example.kawan.model.CounselingRequest;
import com.example.kawan.model.Konstanta;
import com.example.kawan.model.AppUser;
import com.example.kawan.model.AppNotification;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CounselingRepository {

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    private static final String COLLECTION =
            "counseling_requests";

    // =====================================
    // SISWA: MENGAJUKAN KONSELING
    // =====================================

    public void submitRequest(
            String topic,
            String description,
            String preferredDate,
            String preferredTime,
            Callback<String> callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        if (topic == null || topic.trim().isEmpty()
                || description == null || description.trim().isEmpty()
                || preferredDate == null || preferredDate.trim().isEmpty()
                || preferredTime == null || preferredTime.trim().isEmpty()) {

            callback.onError("Lengkapi semua data konseling.");
            return;
        }

        // Ambil profil siswa dari Firestore
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        callback.onError("Data akun tidak ditemukan.");
                        return;
                    }

                    AppUser appUser =
                            document.toObject(AppUser.class);

                    if (appUser == null
                            || !Konstanta.Role.SISWA.equals(appUser.role)) {
                        callback.onError("Hanya siswa yang dapat mengajukan konseling.");
                        return;
                    }

                    long now = System.currentTimeMillis();

                    Map<String, Object> request =
                            new HashMap<>();

                    request.put("studentUid", user.getUid());
                    request.put("studentName", appUser.name);
                    request.put("schoolId", appUser.schoolId);

                    request.put("topic", topic.trim());
                    request.put("description", description.trim());

                    request.put("preferredDate", preferredDate);
                    request.put("preferredTime", preferredTime);

                    request.put("status", "Menunggu");

                    request.put("bkUid", "");
                    request.put("bkResponse", "");
                    request.put("scheduledDate", "");
                    request.put("scheduledTime", "");

                    request.put("createdAt", now);
                    request.put("updatedAt", now);

                    db.collection(COLLECTION)
                            .add(request)
                            .addOnSuccessListener(ref -> {

                                AppNotification notification =
                                        new AppNotification();

                                notification.title = "Permintaan Konseling Baru";
                                notification.message =
                                        appUser.name + " mengajukan permintaan konseling: "
                                                + topic.trim();

                                notification.recipientUid = "";
                                notification.recipientRole = "bk";
                                notification.senderUid = user.getUid();
                                notification.schoolId = appUser.schoolId;
                                notification.type = "counseling";
                                notification.relatedId = ref.getId();
                                notification.isRead = false;

                                new NotificationRepository().createNotification(
                                        notification,
                                        new Callback<Void>() {
                                            @Override
                                            public void onSuccess(Void result) {
                                                callback.onSuccess(ref.getId());
                                            }

                                            @Override
                                            public void onError(String error) {
                                                // Permintaan konseling sudah tersimpan.
                                                // Kegagalan notifikasi tidak membatalkan booking.
                                                callback.onSuccess(ref.getId());
                                            }
                                        }
                                );
                            })
                            .addOnFailureListener(e ->
                                    callback.onError(
                                            "Gagal mengirim permintaan: "
                                                    + e.getMessage()
                                    ));
                })
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal mengambil data akun: "
                                        + e.getMessage()
                        ));
    }

    // =====================================
    // SISWA: MELIHAT PERMINTAAN SENDIRI
    // =====================================

    public void getMyRequests(
            Callback<List<CounselingRequest>> callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        db.collection(COLLECTION)
                .whereEqualTo("studentUid", user.getUid())
                .get()
                .addOnSuccessListener(snap -> {

                    List<CounselingRequest> result =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot doc : snap) {

                        CounselingRequest request =
                                doc.toObject(CounselingRequest.class);

                        request.id = doc.getId();
                        result.add(request);
                    }

                    result.sort((a, b) ->
                            Long.compare(b.createdAt, a.createdAt));

                    callback.onSuccess(result);
                })
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal memuat permintaan: "
                                        + e.getMessage()
                        ));
    }


    // =====================================
    // GURU BK: MELIHAT SEMUA PERMINTAAN
    // =====================================

    public void getAllRequests(
            Callback<List<CounselingRequest>> callback) {

        db.collection(COLLECTION)
                .whereEqualTo("schoolId", Konstanta.SCHOOL_ID)
                .get()
                .addOnSuccessListener(snap -> {

                    List<CounselingRequest> result =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot doc : snap) {

                        CounselingRequest request =
                                doc.toObject(CounselingRequest.class);

                        request.id = doc.getId();
                        result.add(request);
                    }

                    result.sort((a, b) ->
                            Long.compare(b.createdAt, a.createdAt));

                    callback.onSuccess(result);
                })
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal memuat permintaan konseling: "
                                        + e.getMessage()
                        ));
    }


    // =====================================
    // GURU BK: MEMPERBARUI PERMINTAAN
    // =====================================

    public void updateRequest(
            String requestId,
            String newStatus,
            String response,
            String scheduledDate,
            String scheduledTime,
            Callback<Void> callback) {

        FirebaseUser bk =
                FirebaseAuth.getInstance().getCurrentUser();

        if (bk == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        if (requestId == null || requestId.trim().isEmpty()) {
            callback.onError("Permintaan tidak valid.");
            return;
        }

        if (!newStatus.equals("Disetujui")
                && !newStatus.equals("Ditolak")
                && !newStatus.equals("Dijadwalkan Ulang")) {

            callback.onError("Status tidak valid.");
            return;
        }

        Map<String, Object> updates =
                new HashMap<>();

        updates.put("status", newStatus);
        updates.put("bkUid", bk.getUid());
        updates.put("bkResponse",
                response == null ? "" : response.trim());

        updates.put("scheduledDate",
                scheduledDate == null ? "" : scheduledDate);

        updates.put("scheduledTime",
                scheduledTime == null ? "" : scheduledTime);

        updates.put("updatedAt",
                System.currentTimeMillis());

        db.collection(COLLECTION)
                .document(requestId.trim())
                .get()
                .addOnSuccessListener(requestDoc -> {

                    if (!requestDoc.exists()) {
                        callback.onError("Permintaan konseling tidak ditemukan.");
                        return;
                    }

                    String studentUid = requestDoc.getString("studentUid");
                    String topic = requestDoc.getString("topic");
                    String schoolId = requestDoc.getString("schoolId");

                    db.collection(COLLECTION)
                            .document(requestId.trim())
                            .update(updates)
                            .addOnSuccessListener(v -> {

                                AppNotification notification =
                                        new AppNotification();

                                notification.title = "Pembaruan Permintaan Konseling";
                                notification.message =
                                        "Permintaan konseling kamu (" + topic
                                                + ") telah diperbarui: " + newStatus;

                                notification.recipientUid = studentUid;
                                notification.recipientRole = "siswa";
                                notification.senderUid =
                                        FirebaseAuth.getInstance()
                                                .getCurrentUser().getUid();
                                notification.schoolId = schoolId;
                                notification.type = "counseling";
                                notification.relatedId = requestId.trim();
                                notification.isRead = false;

                                new NotificationRepository().createNotification(
                                        notification,
                                        new Callback<Void>() {
                                            @Override
                                            public void onSuccess(Void result) {
                                                callback.onSuccess(null);
                                            }

                                            @Override
                                            public void onError(String error) {
                                                // Status konseling sudah berhasil diperbarui.
                                                // Kegagalan notifikasi tidak membatalkan perubahan.
                                                callback.onSuccess(null);
                                            }
                                        }
                                );
                            })
                            .addOnFailureListener(e ->
                                    callback.onError(
                                            "Gagal memperbarui permintaan: "
                                                    + e.getMessage()
                                    ));

                })
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal mengambil data permintaan: "
                                        + e.getMessage()
                        ));
    }
}
