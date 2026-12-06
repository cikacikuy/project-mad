package com.example.kawan.model;

public class CounselingRequest {

    public String id = "";

    // Identitas siswa
    public String studentUid = "";
    public String studentName = "";
    public String schoolId = Konstanta.SCHOOL_ID;

    // Informasi permintaan konseling
    public String topic = "";
    public String description = "";
    public String preferredDate = "";
    public String preferredTime = "";

    // Status permintaan
    public String status = "Menunggu";

    // Informasi penanganan Guru BK
    public String bkUid = "";
    public String bkResponse = "";
    public String scheduledDate = "";
    public String scheduledTime = "";

    // Waktu pembuatan dan perubahan
    public long createdAt = 0;
    public long updatedAt = 0;

    // Constructor kosong untuk Firestore
    public CounselingRequest() {
    }
}
