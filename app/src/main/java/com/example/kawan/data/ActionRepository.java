package com.example.kawan.data;

import com.example.kawan.model.ActionRecord;
import java.util.List;

public class ActionRepository {

    public void addAction(String ticket, ActionRecord action, Callback<Void> callback) {
        callback.onError("Belum dikerjakan (D)");
    }

    public void getActions(String ticket, Callback<List<ActionRecord>> callback) {
        callback.onError("Belum dikerjakan (D)");
    }
}