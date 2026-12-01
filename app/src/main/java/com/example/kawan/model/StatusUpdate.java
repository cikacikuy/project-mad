package com.example.kawan.model;

import com.google.firebase.firestore.Exclude;

public class StatusUpdate {
    @Exclude public String id = "";
    public String status = "";
    public String message = "";
    public String byUid = "";
    public long createdAt = System.currentTimeMillis();
}
