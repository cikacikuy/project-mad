package com.example.kawan.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.model.AppUser;
import com.example.kawan.model.Konstanta;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddBkAccountActivity extends AppCompatActivity {

    private EditText etNamaBk, etEmailBk, etPasswordBk;
    private MaterialButton btnBuatAkunBk, btnKembali;

    private FirebaseAuth creatorAuth;
    private FirebaseFirestore db;

    private static final String CREATOR_APP_NAME = "BK_ACCOUNT_CREATOR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bk_account);

        etNamaBk = findViewById(R.id.etNamaBk);
        etEmailBk = findViewById(R.id.etEmailBk);
        etPasswordBk = findViewById(R.id.etPasswordBk);

        btnBuatAkunBk = findViewById(R.id.btnBuatAkunBk);
        btnKembali = findViewById(R.id.btnKembali);

        db = FirebaseFirestore.getInstance();

        // Firebase Authentication terpisah agar sesi Admin tetap aman.
        try {
            FirebaseApp secondaryApp =
                    FirebaseApp.getInstance(CREATOR_APP_NAME);

            creatorAuth = FirebaseAuth.getInstance(secondaryApp);

        } catch (IllegalStateException e) {
            FirebaseApp secondaryApp = FirebaseApp.initializeApp(
                    this,
                    FirebaseApp.getInstance().getOptions(),
                    CREATOR_APP_NAME
            );

            creatorAuth = FirebaseAuth.getInstance(secondaryApp);
        }

        btnKembali.setOnClickListener(v -> finish());

        btnBuatAkunBk.setOnClickListener(v -> buatAkunBk());
    }

    private void buatAkunBk() {

        String nama = etNamaBk.getText().toString().trim();
        String email = etEmailBk.getText().toString().trim();
        String password = etPasswordBk.getText().toString();

        if (TextUtils.isEmpty(nama)) {
            etNamaBk.setError("Nama wajib diisi.");
            etNamaBk.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmailBk.setError("Email wajib diisi.");
            etEmailBk.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailBk.setError("Format email tidak valid.");
            etEmailBk.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPasswordBk.setError("Password wajib diisi.");
            etPasswordBk.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPasswordBk.setError("Password minimal 6 karakter.");
            etPasswordBk.requestFocus();
            return;
        }

        setLoading(true);

        creatorAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {

                    FirebaseUser firebaseUser = result.getUser();

                    if (firebaseUser == null) {
                        creatorAuth.signOut();
                        setLoading(false);
                        tampilkanPesan("Gagal membuat akun Guru BK.");
                        return;
                    }

                    AppUser bkUser = new AppUser();
                    bkUser.uid = firebaseUser.getUid();
                    bkUser.name = nama;
                    bkUser.kelas = "";
                    bkUser.role = Konstanta.Role.BK;
                    bkUser.schoolId = Konstanta.SCHOOL_ID;

                    // Firestore menggunakan sesi Admin dari aplikasi utama.
                    db.collection("users")
                            .document(bkUser.uid)
                            .set(bkUser)
                            .addOnSuccessListener(unused -> {

                                creatorAuth.signOut();
                                setLoading(false);

                                tampilkanPesan(
                                        "Akun Guru BK berhasil dibuat!"
                                );

                                finish();
                            })
                            .addOnFailureListener(error -> {

                                // Hapus akun Auth jika profil Firestore gagal dibuat.
                                firebaseUser.delete()
                                        .addOnCompleteListener(task -> {

                                            creatorAuth.signOut();
                                            setLoading(false);

                                            if (!task.isSuccessful()) {
                                                tampilkanPesan(
                                                        "Profil gagal disimpan dan akun Auth belum berhasil dihapus. Periksa Firebase Authentication."
                                                );
                                            } else {
                                                tampilkanPesan(
                                                        "Gagal menyimpan profil Guru BK. Periksa koneksi dan Firestore Rules."
                                                );
                                            }
                                        });
                            });
                })
                .addOnFailureListener(error -> {

                    creatorAuth.signOut();
                    setLoading(false);

                    tampilkanPesan(pesanError(error));
                });
    }

    private void setLoading(boolean loading) {
        btnBuatAkunBk.setEnabled(!loading);
        btnKembali.setEnabled(!loading);

        btnBuatAkunBk.setText(
                loading ? "Sedang membuat akun..." : "Buat Akun Guru BK"
        );
    }

    private String pesanError(Exception e) {

        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Email sudah terdaftar.";
        }

        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password terlalu lemah. Minimal 6 karakter.";
        }

        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Format email tidak valid.";
        }

        return "Gagal membuat akun. Periksa koneksi internet.";
    }

    private void tampilkanPesan(String pesan) {
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show();
    }
}
