package com.example.kawan.model;

import com.google.firebase.firestore.Exclude;

public class Report {
    @Exclude public String id = "";          // = kode tiket
    public String schoolId = Konstanta.SCHOOL_ID;
    public String category = "";
    public String location = "";
    public long incidentDate = 0L;
    public String description = "";
    public String urgency = Konstanta.Urgency.SEDANG;
    public String reporterRole = Konstanta.ReporterRole.KORBAN;
    public boolean isAnonymous = true;
    public String reporterName = "";         // diisi HANYA kalau tidak anonim
    public String respondentInfo = "";       // nama/ciri-ciri terlapor (opsional)
    public String status = Konstanta.Status.DITERIMA;
    public long createdAt = System.currentTimeMillis();
}