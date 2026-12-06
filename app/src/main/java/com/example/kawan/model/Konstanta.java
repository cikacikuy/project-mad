package com.example.kawan.model;

public final class Konstanta {
    private Konstanta() {}

    public static final String SCHOOL_ID = "sma-bintang-utama";
    public static final String[] KELAS = {"Pilih kelas", "X", "XI", "XII"};

    public static final class Role {
        public static final String SISWA = "siswa";
        public static final String BK = "bk";
        public static final String ADMIN = "admin";
    }

    public static final class Status {
        public static final String DITERIMA = "Diterima";
        public static final String DIPROSES = "Diproses";
        public static final String DITINDAKLANJUTI = "Ditindaklanjuti";
        public static final String SELESAI = "Selesai";
        public static final String[] SEMUA = {DITERIMA, DIPROSES, DITINDAKLANJUTI, SELESAI};
    }

    public static final class Category {
        public static final String FISIK = "Fisik";
        public static final String VERBAL = "Verbal";
        public static final String SOSIAL = "Sosial";
        public static final String SIBER = "Cyberbullying";
        public static final String[] SEMUA = {FISIK, VERBAL, SOSIAL, SIBER};
    }

    public static final class Urgency {
        public static final String RENDAH = "Rendah";
        public static final String SEDANG = "Sedang";
        public static final String MENDESAK = "Mendesak";
        public static final String[] SEMUA = {RENDAH, SEDANG, MENDESAK};
    }

    public static final class ReporterRole {
        public static final String KORBAN = "korban";
        public static final String SAKSI = "saksi";
    }

    // Kunci untuk putExtra / getStringExtra antar Activity
    public static final class Extras {
        public static final String TICKET = "extra_ticket";
    }
}