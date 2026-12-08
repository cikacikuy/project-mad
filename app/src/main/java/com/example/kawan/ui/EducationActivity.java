package com.example.kawan.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.text.Html;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.google.android.material.button.MaterialButton;

public class EducationActivity extends AppCompatActivity {

    // Accordion materi
    private TextView[] bodies;
    private TextView[] arrows;

    // Quiz
    private TextView tvQuizQuestion;
    private TextView tvQuizScore;
    private TextView tvQuizFeedback;

    private RadioGroup rgQuizOptions;
    private RadioButton[] quizOptions;

    private MaterialButton btnQuizSubmit;
    private MaterialButton btnQuizNext;

    private int currentQuestion = 0;
    private int score = 0;
    private boolean quizFinished = false;

    private final String[][] questions = {
            {
                    "Manakah yang termasuk contoh bullying verbal?",
                    "Memukul teman",
                    "Mengejek dan menghina teman",
                    "Merusak barang teman",
                    "Mendorong teman"
            },
            {
                    "Apa yang sebaiknya dilakukan jika kamu menjadi korban bullying?",
                    "Menyalahkan diri sendiri",
                    "Membalas dengan kekerasan",
                    "Mencari tempat aman dan meminta bantuan",
                    "Diam dan menyimpan semuanya sendiri"
            },
            {
                    "Apa yang sebaiknya dilakukan jika melihat teman mengalami bullying?",
                    "Ikut menertawakan",
                    "Merekam untuk dijadikan konten",
                    "Mengabaikan kejadian",
                    "Memberikan dukungan dan mencari bantuan"
            },
            {
                    "Apa perbedaan laporan keliru dan laporan palsu yang disengaja?",
                    "Keduanya selalu berarti pelapor berbohong",
                    "Laporan keliru bisa terjadi karena kesalahpahaman, sedangkan laporan palsu disengaja dibuat tidak benar",
                    "Laporan keliru selalu harus dihukum",
                    "Tidak ada perbedaan"
            },
            {
                    "Apa yang harus dilakukan ketika belum yakin apakah suatu kejadian termasuk bullying?",
                    "Mengarang informasi agar laporan terlihat lengkap",
                    "Menyebarkan tuduhan ke media sosial",
                    "Menyampaikan fakta yang diketahui dan menjelaskan ketidakpastian",
                    "Membuat bukti sendiri"
            }
    };

    // Indeks jawaban benar untuk setiap pertanyaan
    private final int[] correctAnswers = {1, 2, 3, 1, 2};

    private final String[] explanations = {
            "Mengejek dan menghina termasuk bullying verbal karena menggunakan kata-kata untuk menyakiti orang lain.",
            "Korban berhak mendapatkan perlindungan. Mencari tempat aman dan meminta bantuan adalah langkah yang tepat.",
            "Saksi dapat membantu dengan memberikan dukungan dan mencari bantuan dari orang dewasa yang dipercaya.",
            "Laporan keliru dapat terjadi tanpa niat berbohong, sedangkan laporan palsu yang disengaja dibuat dengan sadar untuk memberikan informasi tidak benar.",
            "Sampaikan apa yang benar-benar diketahui. Jika belum yakin, jelaskan bahwa informasinya belum pasti."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_education);

        // Tombol kembali
        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        setupAccordion();
        setupQuiz();
    }

    // =========================================
    // ACCORDION MATERI
    // =========================================

    private void setupAccordion() {

        LinearLayout[] headers = new LinearLayout[]{
                findViewById(R.id.headerQ1),
                findViewById(R.id.headerQ2),
                findViewById(R.id.headerQ3),
                findViewById(R.id.headerQ4),
                findViewById(R.id.headerQ5),
                findViewById(R.id.headerQ6)
        };

        bodies = new TextView[]{
                findViewById(R.id.bodyQ1),
                findViewById(R.id.bodyQ2),
                findViewById(R.id.bodyQ3),
                findViewById(R.id.bodyQ4),
                findViewById(R.id.bodyQ5),
                findViewById(R.id.bodyQ6)
        };

        arrows = new TextView[]{
                findViewById(R.id.arrowQ1),
                findViewById(R.id.arrowQ2),
                findViewById(R.id.arrowQ3),
                findViewById(R.id.arrowQ4),
                findViewById(R.id.arrowQ5),
                findViewById(R.id.arrowQ6)
        };

        for (int i = 0; i < headers.length; i++) {

            final int index = i;

            headers[i].setOnClickListener(v ->
                    toggleAccordion(index)
            );
        }

        // Materi pertama terbuka secara default
        toggleAccordion(0);
    }

    private void toggleAccordion(int selectedIndex) {

        boolean isAlreadyOpen =
                bodies[selectedIndex].getVisibility() == View.VISIBLE;

        // Tutup semua materi
        for (int i = 0; i < bodies.length; i++) {
            bodies[i].setVisibility(View.GONE);
            arrows[i].setText("▼");
        }

        // Buka materi yang dipilih
        if (!isAlreadyOpen) {
            bodies[selectedIndex].setVisibility(View.VISIBLE);
            arrows[selectedIndex].setText("▲");
        }
    }

    // =========================================
    // QUIZ
    // =========================================

    private void setupQuiz() {

        tvQuizQuestion = findViewById(R.id.tvQuizQuestion);
        tvQuizScore = findViewById(R.id.tvQuizScore);
        tvQuizFeedback = findViewById(R.id.tvQuizFeedback);

        rgQuizOptions = findViewById(R.id.rgQuizOptions);

        quizOptions = new RadioButton[]{
                findViewById(R.id.rbQuiz1),
                findViewById(R.id.rbQuiz2),
                findViewById(R.id.rbQuiz3),
                findViewById(R.id.rbQuiz4)
        };

        btnQuizSubmit = findViewById(R.id.btnQuizSubmit);
        btnQuizNext = findViewById(R.id.btnQuizNext);

        btnQuizSubmit.setOnClickListener(v -> checkAnswer());

        btnQuizNext.setOnClickListener(v -> nextQuestion());

        showQuestion();
    }

    private void showQuestion() {

        rgQuizOptions.setVisibility(View.VISIBLE);

        tvQuizScore.setText(
                "Pertanyaan " + (currentQuestion + 1)
                        + " dari " + questions.length
        );

        tvQuizQuestion.setText(questions[currentQuestion][0]);

        // Tampilkan empat pilihan jawaban
        for (int i = 0; i < quizOptions.length; i++) {

            quizOptions[i].setText(questions[currentQuestion][i + 1]);
            quizOptions[i].setEnabled(true);
        }

        rgQuizOptions.clearCheck();

        tvQuizFeedback.setText("");

        btnQuizSubmit.setVisibility(View.VISIBLE);
        btnQuizNext.setVisibility(View.GONE);

        btnQuizNext.setText("Lanjut");
    }

    private void checkAnswer() {

        int selectedId = rgQuizOptions.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(
                    this,
                    "Pilih salah satu jawaban terlebih dahulu!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        RadioButton selectedOption = findViewById(selectedId);

        int selectedIndex = rgQuizOptions.indexOfChild(selectedOption);

        boolean isCorrect =
                selectedIndex == correctAnswers[currentQuestion];

        String feedbackHtml;
        if (isCorrect) {

            score++;

            feedbackHtml = "<font color='#1F7A45'><b>Benar!</b></font><br><br>"
                    + "<font color='#334155'>" + explanations[currentQuestion] + "</font>";

        } else {

            int correctIndex = correctAnswers[currentQuestion];
            String jawabanBenar = questions[currentQuestion][correctIndex + 1];

            feedbackHtml = "<font color='#C5392F'><b>Belum tepat.</b></font><br>"
                    + "<font color='#14532D'><b>Jawaban yang benar: " + jawabanBenar + "</b></font><br><br>"
                    + "<font color='#334155'><b>Penjelasan:</b> " + explanations[currentQuestion] + "</font>";
        }

        tvQuizFeedback.setText(Html.fromHtml(feedbackHtml, Html.FROM_HTML_MODE_LEGACY));

        // Kunci pilihan setelah jawaban diperiksa
        for (RadioButton option : quizOptions) {
            option.setEnabled(false);
        }

        btnQuizSubmit.setVisibility(View.GONE);
        btnQuizNext.setVisibility(View.VISIBLE);

        if (currentQuestion == questions.length - 1) {
            btnQuizNext.setText("Lihat Hasil");
        }
    }

    private void nextQuestion() {

        if (quizFinished) {
            restartQuiz();
            return;
        }

        if (currentQuestion < questions.length - 1) {

            currentQuestion++;
            showQuestion();

        } else {

            showQuizResult();
        }
    }

    private void showQuizResult() {

        quizFinished = true;

        tvQuizScore.setText(
                "Quiz selesai! Skor kamu: " + score + "/" + questions.length
        );

        tvQuizQuestion.setText("Terima kasih sudah mengikuti quiz! 🎉");

        rgQuizOptions.setVisibility(View.GONE);
        btnQuizSubmit.setVisibility(View.GONE);

        if (score == questions.length) {

            tvQuizFeedback.setText(
                    "Sempurna! Kamu berhasil menjawab semua pertanyaan dengan benar. Pertahankan kepedulianmu terhadap lingkungan sekolah!"
            );

        } else if (score >= 3) {

            tvQuizFeedback.setText(
                    "Bagus! Kamu sudah memahami sebagian besar materi. Yuk, pelajari kembali bagian yang masih belum kamu kuasai."
            );

        } else {

            tvQuizFeedback.setText(
                    "Tidak apa-apa! Kamu bisa membaca kembali materi Pojok Edukasi dan mencoba quiz sekali lagi."
            );
        }

        btnQuizNext.setText("Ulangi Quiz");
        btnQuizNext.setVisibility(View.VISIBLE);
    }

    private void restartQuiz() {

        currentQuestion = 0;
        score = 0;
        quizFinished = false;

        showQuestion();
    }
}
