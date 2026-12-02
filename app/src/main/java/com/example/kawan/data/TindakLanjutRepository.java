
package com.example.kawan.data;

import com.example.kawan.model.TindakLanjut;
import com.google.firebase.firestore.FirebaseFirestore;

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

        db.collection("reports")
                .document(reportId)
                .collection("actions")
                .add(data)
                .addOnSuccessListener(documentReference ->
                        callback.onSuccess(null))
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage()));
    }
}
