package com.example.kawan.data;

import com.example.kawan.model.Evidence;
import com.example.kawan.model.Note;
import com.example.kawan.model.Report;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.example.kawan.model.Konstanta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BkRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private String normalizeTicket(String ticket) {
        return ticket == null ? "" : ticket.trim().toUpperCase();
    }



    public void getAllReports(Callback<List<Report>> callback) {
        db.collection("reports")
                .whereEqualTo("schoolId", Konstanta.SCHOOL_ID)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Report> out = new ArrayList<>();

                    for (QueryDocumentSnapshot d : snap) {
                        Report r = d.toObject(Report.class);
                        r.id = d.getId();
                        out.add(r);
                    }

                    // Urutkan laporan terbaru di Java.
                    out.sort((a, b) ->
                            Long.compare(b.createdAt, a.createdAt));

                    callback.onSuccess(out);
                })
                .addOnFailureListener(e ->
                        callback.onError("Gagal memuat laporan: " + e.getMessage()));
    }

    public void updateStatus(String ticket, String newStatus,
                             String message, Callback<Void> callback) {
        FirebaseUser bk = FirebaseAuth.getInstance().getCurrentUser();

        if (bk == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        String id = normalizeTicket(ticket);
        if (id.isEmpty()) {
            callback.onError("Kode tiket tidak valid.");
            return;
        }

        long now = System.currentTimeMillis();
        DocumentReference ref = db.collection("reports").document(id);

        Map<String, Object> upd = new HashMap<>();
        upd.put("status", newStatus);
        upd.put("message", message == null ? "" : message);
        upd.put("byUid", bk.getUid());
        upd.put("createdAt", now);

        WriteBatch b = db.batch();
        b.update(ref, "status", newStatus);
        b.set(ref.collection("updates").document(), upd);

        b.commit()
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e ->
                        callback.onError("Gagal mengubah status: " + e.getMessage()));
    }

    public void addNote(String ticket, String text, Callback<Void> callback) {
        FirebaseUser bk = FirebaseAuth.getInstance().getCurrentUser();

        if (bk == null) {
            callback.onError("Kamu belum login.");
            return;
        }

        String id = normalizeTicket(ticket);
        if (id.isEmpty()) {
            callback.onError("Kode tiket tidak valid.");
            return;
        }

        Map<String, Object> n = new HashMap<>();
        n.put("text", text);
        n.put("byUid", bk.getUid());
        n.put("createdAt", System.currentTimeMillis());

        db.collection("reports").document(id).collection("notes").add(n)
                .addOnSuccessListener(r -> callback.onSuccess(null))
                .addOnFailureListener(e ->
                        callback.onError("Gagal menyimpan catatan: " + e.getMessage()));
    }

    public void getNotes(String ticket, Callback<List<Note>> callback) {
        String id = normalizeTicket(ticket);

        if (id.isEmpty()) {
            callback.onError("Kode tiket tidak valid.");
            return;
        }

        db.collection("reports").document(id).collection("notes")
                .orderBy("createdAt").get()
                .addOnSuccessListener(snap -> {
                    List<Note> out = new ArrayList<>();
                    for (QueryDocumentSnapshot d : snap) {
                        Note n = d.toObject(Note.class);
                        n.id = d.getId();
                        out.add(n);
                    }
                    callback.onSuccess(out);
                })
                .addOnFailureListener(e ->
                        callback.onError("Gagal memuat catatan: " + e.getMessage()));
    }

    public void getEvidence(String ticket, Callback<List<Evidence>> callback) {
        String id = normalizeTicket(ticket);

        if (id.isEmpty()) {
            callback.onError("Kode tiket tidak valid.");
            return;
        }

        db.collection("reports").document(id).collection("evidence")
                .orderBy("createdAt").get()
                .addOnSuccessListener(snap -> {
                    List<Evidence> out = new ArrayList<>();
                    for (QueryDocumentSnapshot d : snap) {
                        Evidence ev = d.toObject(Evidence.class);
                        ev.id = d.getId();
                        out.add(ev);
                    }
                    callback.onSuccess(out);
                })
                .addOnFailureListener(e ->
                        callback.onError("Gagal memuat foto: " + e.getMessage()));
    }
}
