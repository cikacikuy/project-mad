package com.example.kawan.data;

import com.example.kawan.model.Evidence;
import com.example.kawan.model.Note;
import com.example.kawan.model.Report;
import java.util.List;

public class BkRepository {

    public void getAllReports(Callback<List<Report>> callback) {
        callback.onError("Belum dikerjakan (C)");
    }

    public void updateStatus(String ticket, String newStatus, String message, Callback<Void> callback) {
        callback.onError("Belum dikerjakan (C)");
    }

    public void addNote(String ticket, String text, Callback<Void> callback) {
        callback.onError("Belum dikerjakan (C)");
    }

    public void getNotes(String ticket, Callback<List<Note>> callback) {
        callback.onError("Belum dikerjakan (C)");
    }

    public void getEvidence(String ticket, Callback<List<Evidence>> callback) {
        callback.onError("Belum dikerjakan (C)");
    }
}