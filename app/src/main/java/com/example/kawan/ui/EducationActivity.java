package com.example.kawan.ui;

import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;

public class EducationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_education);

        LinearLayout edu = findViewById(R.id.eduContainer);

        AccordionHelper.addItem(this, edu,
                "Apa itu bullying?",
                "Bullying adalah perilaku menyakiti orang lain secara berulang, "
                        + "baik dengan tubuh, kata-kata, maupun lewat media sosial, "
                        + "karena adanya ketimpangan kekuatan antara pelaku dan korban.");

        AccordionHelper.addItem(this, edu,
                "Jenis-jenis bullying",
                "1. Fisik: memukul, mendorong, merusak barang.\n"
                        + "2. Verbal: mengejek, menghina, mengancam.\n"
                        + "3. Sosial: mengucilkan, menyebar gosip.\n"
                        + "4. Siber: menghina atau menyebar foto lewat media sosial dan chat.");

        AccordionHelper.addItem(this, edu,
                "Tanda-tanda seseorang menjadi korban",
                "Sering menyendiri, takut ke sekolah, nilai menurun, barang sering "
                        + "hilang atau rusak, mudah cemas atau murung, dan ada luka yang "
                        + "tidak bisa dijelaskan.");

        AccordionHelper.addItem(this, edu,
                "Jika aku menjadi korban",
                "1. Ingat, ini bukan salahmu.\n"
                        + "2. Ceritakan pada orang yang kamu percaya.\n"
                        + "3. Simpan bukti seperti foto atau tangkapan layar.\n"
                        + "4. Buat laporan lewat aplikasi ini.");

        AccordionHelper.addItem(this, edu,
                "Jika aku melihat temanku dibully",
                "Jangan ikut menertawakan. Dekati korban dan temani dia, "
                        + "ajak dia bercerita, dan bantu dia melapor. Jika tidak aman "
                        + "untuk menegur pelaku, panggil guru.");

        AccordionHelper.addItem(this, edu,
                "Dampak bullying",
                "Korban bisa mengalami stres, sulit berkonsentrasi, enggan "
                        + "bersekolah, dan menurunnya kepercayaan diri. Karena itu "
                        + "melapor lebih awal sangat penting.");

        AccordionHelper.addItem(this, edu,
                "Apa yang dilakukan sekolah setelah laporan masuk?",
                "Laporan diperiksa terlebih dahulu dan belum dianggap terbukti. "
                        + "Pihak yang dilaporkan diberi kesempatan klarifikasi. Tindak lanjut "
                        + "ditentukan oleh Guru BK, tim sekolah, atau kepala sekolah lewat "
                        + "prosedur yang adil, bukan oleh aplikasi.");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}