package com.example.kawan.data;

import com.example.kawan.model.AppUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthRepository {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Daftar akun siswa baru: buat akun login, lalu simpan datanya di koleksi users. */
    public void register(String name, String email, String password, String kelas,
                         Callback<AppUser> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fu = result.getUser();
                    AppUser user = new AppUser();
                    user.uid = fu.getUid();
                    user.name = name;
                    user.kelas = kelas;   // role otomatis "siswa" (sesuai Security Rules)

                    db.collection("users").document(user.uid).set(user)
                            .addOnSuccessListener(v -> callback.onSuccess(user))
                            .addOnFailureListener(e -> {
                                fu.delete();  // batalkan akun setengah jadi supaya bisa daftar ulang
                                callback.onError("Gagal menyimpan data akun. Coba lagi.");
                            });
                })
                .addOnFailureListener(e -> callback.onError(pesanError(e)));
    }

    public void login(String email, String password, Callback<AppUser> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(r -> ambilUser(r.getUser().getUid(), callback))
                .addOnFailureListener(e -> callback.onError(pesanError(e)));
    }

    /** Hasil null (lewat onSuccess) artinya belum ada yang login. */
    public void getCurrentUser(Callback<AppUser> callback) {
        FirebaseUser fu = auth.getCurrentUser();
        if (fu == null) {
            callback.onSuccess(null);
            return;
        }
        ambilUser(fu.getUid(), callback);
    }

    public void logout() {
        auth.signOut();
    }

    private void ambilUser(String uid, Callback<AppUser> callback) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    AppUser user = doc.toObject(AppUser.class);
                    if (user == null) {
                        callback.onError("Data akun tidak ditemukan.");
                        return;
                    }
                    user.uid = uid;
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e ->
                        callback.onError("Gagal mengambil data akun. Cek internet kamu."));
    }

    private String pesanError(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException)
            return "Email sudah terdaftar. Coba masuk saja.";
        if (e instanceof FirebaseAuthWeakPasswordException)
            return "Password terlalu lemah (minimal 6 karakter).";
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException)
            return "Email atau password salah.";
        return "Ada masalah. Cek internet kamu lalu coba lagi.";
    }
}