package com.example.kawan.model;

import com.google.firebase.firestore.Exclude;

public class ActionRecord {
    @Exclude public String id = "";
    public String respondentName = "";
    public boolean verified = false;
    public String actionType = "";
    public String note = "";
    public String byUid = "";
    public long createdAt = System.currentTimeMillis();
}