package com.example.kawan.model;

import com.google.firebase.firestore.Exclude;

public class AppUser {
    @Exclude public String uid = "";
    public String name = "";
    public String kelas = "";
    public String role = Konstanta.Role.SISWA;
    public String schoolId = Konstanta.SCHOOL_ID;
}
