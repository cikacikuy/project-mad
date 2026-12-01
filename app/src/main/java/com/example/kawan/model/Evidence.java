package com.example.kawan.model;

import com.google.firebase.firestore.Exclude;

public class Evidence {
    @Exclude public String id = "";
    public String imageBase64 = "";
    public long createdAt = System.currentTimeMillis();
}