package com.example.kawan.data;

import com.example.kawan.model.Konstanta;
import com.example.kawan.model.Report;
import com.example.kawan.model.StatusUpdate;
import com.example.kawan.model.AppNotification;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Simpan laporan + report_owners + riwayat awal + foto (maks 3). Hasilnya kode tiket.
     * Dokumen reports TIDAK menyimpan UID pelapor; UID hanya ada di report_owners.
     */
    public void submitReport(Report report, List<String> imagesBase64, Callback<String> callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { callback.onError("Kamu belum login."); return; }
        if (report == null) { callback.onError("Data laporan kosong."); return; }
        if (imagesBase64 != null && imagesBase64.size() > 3) {
            callback.onError("Maksimal 3 foto."); return;
        }
        if (imagesBase64 != null) {
            for (String img : imagesBase64) {
                if (img.length() > 400000) {
                    callback.onError("Foto terlalu besar. Pilih foto lain.");
                    return;
                }
            }
        }

        final long now = System.currentTimeMillis();
        final String ticket = TicketGenerator.generate();

        report.status = Konstanta.Status.DITERIMA;
        report.createdAt = now;
        report.schoolId = Konstanta.SCHOOL_ID;
        if (report.isAnonymous) report.reporterName = "";   // anonim: nama tidak disimpan

        DocumentReference reportRef = db.collection("reports").document(ticket);
        WriteBatch batch = db.batch();
        batch.set(reportRef, report);

        Map<String, Object> owner = new HashMap<>();
        owner.put("uid", user.getUid());
        owner.put("createdAt", now);
        batch.set(db.collection("report_owners").document(ticket), owner);

        if (imagesBase64 != null) {
            for (String img : imagesBase64) {
                Map<String, Object> ev = new HashMap<>();
                ev.put("imageBase64", img);
                ev.put("createdAt", now);
                batch.set(reportRef.collection("evidence").document(), ev);
            }
        }

        batch.commit()
                .addOnSuccessListener(v -> {

                    AppNotification notification = new AppNotification();

                    notification.title = "Laporan Bullying Baru";
                    notification.message =
                            "Ada laporan bullying baru yang perlu ditinjau.";

                    notification.recipientUid = "";
                    notification.recipientRole = "bk";
                    notification.senderUid = user.getUid();
                    notification.schoolId = report.schoolId;
                    notification.type = "report";
                    notification.relatedId = ticket;
                    notification.isRead = false;

                    new NotificationRepository().createNotification(
                            notification,
                            new Callback<Void>() {
                                @Override
                                public void onSuccess(Void result) {
                                    callback.onSuccess(ticket);
                                }

                                @Override
                                public void onError(String error) {
                                    // Laporan sudah tersimpan.
                                    // Kegagalan notifikasi tidak membatalkan laporan.
                                    callback.onSuccess(ticket);
                                }
                            }
                    );
                })
                .addOnFailureListener(e ->
                        callback.onError(
                                "Gagal mengirim laporan: " + e.getMessage()
                        ));
    }

    /** Ambil satu laporan dari kode tiket (dipakai juga oleh D untuk Cek Status). */
    public void getReportById(String ticket, Callback<Report> callback) {
        if (ticket == null || ticket.trim().isEmpty()) { callback.onError("Kode tiket kosong."); return; }
        final String id = ticket.trim().toUpperCase();
        db.collection("reports").document(id).get()
                .addOnSuccessListener(doc -> {
                    Report r = doc.exists() ? doc.toObject(Report.class) : null;
                    if (r == null) { callback.onError("Laporan tidak ditemukan."); return; }
                    r.id = id;
                    callback.onSuccess(r);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat: " + e.getMessage()));
    }

    /** Riwayat status satu laporan, urut dari yang paling lama. */
    public void getUpdates(String ticket, Callback<List<StatusUpdate>> callback) {
        if (ticket == null || ticket.trim().isEmpty()) { callback.onError("Kode tiket kosong."); return; }
        db.collection("reports").document(ticket.trim().toUpperCase())
                .collection("updates").orderBy("createdAt").get()
                .addOnSuccessListener(snap -> {
                    List<StatusUpdate> out = new ArrayList<>();
                    for (QueryDocumentSnapshot d : snap) {
                        StatusUpdate u = d.toObject(StatusUpdate.class);
                        u.id = d.getId();
                        out.add(u);
                    }
                    callback.onSuccess(out);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat riwayat: " + e.getMessage()));
    }

    /** Daftar laporan milik siswa yang sedang login (lewat report_owners). */
    public void getMyReports(Callback<List<Report>> callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { callback.onError("Kamu belum login."); return; }

        db.collection("report_owners").whereEqualTo("uid", user.getUid()).get()
                .addOnSuccessListener(owners -> {
                    List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
                    for (DocumentSnapshot o : owners.getDocuments()) {
                        tasks.add(db.collection("reports").document(o.getId()).get());
                    }
                    if (tasks.isEmpty()) { callback.onSuccess(new ArrayList<>()); return; }
                    Tasks.<DocumentSnapshot>whenAllSuccess(tasks)
                            .addOnSuccessListener(docs -> {
                                List<Report> out = new ArrayList<>();
                                for (DocumentSnapshot d : docs) {
                                    Report r = d.exists() ? d.toObject(Report.class) : null;
                                    if (r != null) { r.id = d.getId(); out.add(r); }
                                }
                                out.sort((a, b) -> Long.compare(b.createdAt, a.createdAt)); // terbaru dulu
                                callback.onSuccess(out);
                            })
                            .addOnFailureListener(e -> callback.onError("Gagal memuat: " + e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat: " + e.getMessage()));
    }
}