package com.example.kawan.data;

import com.example.kawan.model.Konstanta;
import com.example.kawan.model.StatusUpdate;
import com.example.kawan.model.TindakLanjut;
import com.example.kawan.model.AppNotification;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public class TindakLanjutRepository {

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    public void simpanTindakLanjut(
            String reportId,
            TindakLanjut data,
            Callback<Void> callback) {

        if (reportId == null || reportId.trim().isEmpty()) {
            callback.onError("Kode laporan tidak valid.");
            return;
        }

        if (data == null) {
            callback.onError("Data tindak lanjut tidak valid.");
            return;
        }

        final String ticket = reportId.trim().toUpperCase();
        final long now = System.currentTimeMillis();
        data.createdAt = now;

        final DocumentReference reportRef = db.collection("reports").document(ticket);

        reportRef.get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        callback.onError("Laporan tidak ditemukan.");
                        return;
                    }

                    String statusSekarang = doc.getString("status");
                    boolean bolehUbahStatus =
                            Konstanta.Status.DITERIMA.equals(statusSekarang)
                                    || Konstanta.Status.DIPROSES.equals(statusSekarang);

                    WriteBatch batch = db.batch();

                    // Catatan tindakan selalu tersimpan tanpa memaksa ubah status jika sudah Ditindaklanjuti/Selesai
                    batch.set(reportRef.collection("actions").document(), data);

                    if (bolehUbahStatus) {
                        StatusUpdate statusUpdate = new StatusUpdate();
                        statusUpdate.status = Konstanta.Status.DITINDAKLANJUTI;
                        statusUpdate.message = "Laporan telah ditindaklanjuti oleh guru BK.";
                        statusUpdate.byUid = data.byUid;
                        statusUpdate.createdAt = now;

                        batch.update(reportRef, "status", Konstanta.Status.DITINDAKLANJUTI);
                        batch.set(reportRef.collection("updates").document(), statusUpdate);
                    }

                    batch.commit()
                            .addOnSuccessListener(unused -> {

                                db.collection("report_owners")
                                        .document(ticket)
                                        .get()
                                        .addOnSuccessListener(ownerDoc -> {

                                            if (!ownerDoc.exists()) {
                                                callback.onSuccess(null);
                                                return;
                                            }

                                            String studentUid = ownerDoc.getString("uid");

                                            if (studentUid == null || studentUid.isEmpty()) {
                                                callback.onSuccess(null);
                                                return;
                                            }

                                            AppNotification notification =
                                                    new AppNotification();

                                            notification.title = "Pembaruan Laporan";
                                            notification.message =
                                                    "Ada pembaruan tindak lanjut untuk laporan "
                                                            + ticket + ".";

                                            notification.recipientUid = studentUid;
                                            notification.recipientRole = "siswa";
                                            notification.senderUid = data.byUid;
                                            notification.schoolId = Konstanta.SCHOOL_ID;
                                            notification.type = "report";
                                            notification.relatedId = ticket;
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
                                                            // Tindak lanjut sudah tersimpan.
                                                            callback.onSuccess(null);
                                                        }
                                                    }
                                            );
                                        })
                                        .addOnFailureListener(e -> {
                                            // Tindak lanjut sudah tersimpan.
                                            callback.onSuccess(null);
                                        });
                            })
                            .addOnFailureListener(e ->
                                    callback.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void ambilRiwayatTindakLanjut(
            String reportId,
            Callback<List<TindakLanjut>> callback) {

        if (reportId == null || reportId.trim().isEmpty()) {
            callback.onError("Kode laporan tidak valid.");
            return;
        }

        String ticket = reportId.trim().toUpperCase();

        db.collection("reports")
                .document(ticket)
                .collection("actions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<TindakLanjut> riwayat = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        TindakLanjut data = doc.toObject(TindakLanjut.class);
                        if (data != null) {
                            riwayat.add(data);
                        }
                    }
                    callback.onSuccess(riwayat);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
}