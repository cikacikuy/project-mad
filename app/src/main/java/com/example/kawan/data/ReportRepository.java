package com.example.kawan.data;

import com.example.kawan.model.Report;
import com.example.kawan.model.StatusUpdate;
import java.util.List;

public class ReportRepository {

    /** Simpan laporan + report_owners + foto. Hasilnya kode tiket. */
    public void submitReport(Report report, List<String> imagesBase64, Callback<String> callback) {
        callback.onError("Belum dikerjakan (B)");
    }

    /** Ambil satu laporan dari kode tiket (dipakai juga oleh D untuk Cek Status). */
    public void getReportById(String ticket, Callback<Report> callback) {
        callback.onError("Belum dikerjakan (B)");
    }

    /** Riwayat status satu laporan. */
    public void getUpdates(String ticket, Callback<List<StatusUpdate>> callback) {
        callback.onError("Belum dikerjakan (B)");
    }

    /** Daftar laporan milik siswa yang sedang login. */
    public void getMyReports(Callback<List<Report>> callback) {
        callback.onError("Belum dikerjakan (B)");
    }
}