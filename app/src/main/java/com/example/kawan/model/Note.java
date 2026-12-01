package com.example.kawan.model;

import com.google.firebase.firestore.Exclude;

public class Note {
    @Exclude public String id = "";
    public String text = "";
    public String byUid = "";
    public long createdAt = System.currentTimeMillis();
}