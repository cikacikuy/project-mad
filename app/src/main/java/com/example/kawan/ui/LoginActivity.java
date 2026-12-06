package com.example.kawan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.AppUser;
import com.example.kawan.model.Konstanta;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnMasuk;
    private ProgressBar progress;
    private final AuthRepository authRepo = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnMasuk = findViewById(R.id.btnMasuk);
        progress = findViewById(R.id.progress);
        TextView tvKeRegister = findViewById(R.id.tvKeRegister);

        btnMasuk.setOnClickListener(v -> masuk());
        tvKeRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // Kalau masih login dari sebelumnya, langsung arahkan ke beranda
        setLoading(true);
        authRepo.getCurrentUser(new Callback<AppUser>() {
            @Override
            public void onSuccess(AppUser user) {
                if (user == null) {
                    setLoading(false);       // belum login, tampilkan form
                } else {
                    arahkanSesuaiRole(user);
                }
            }

            @Override
            public void onError(String message) {
                authRepo.logout();
                setLoading(false);
            }
        });
    }

    private void masuk() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email belum benar");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password wajib diisi");
            return;
        }

        setLoading(true);
        authRepo.login(email, password, new Callback<AppUser>() {
            @Override
            public void onSuccess(AppUser user) {
                arahkanSesuaiRole(user);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }


    private void arahkanSesuaiRole(AppUser user) {

        Class<?> tujuan;

        if (Konstanta.Role.ADMIN.equals(user.role)) {
            tujuan = AdminDashboardActivity.class;

        } else if (Konstanta.Role.BK.equals(user.role)) {
            tujuan = BkDashboardActivity.class;

        } else if (Konstanta.Role.SISWA.equals(user.role)) {
            tujuan = SiswaHomeActivity.class;

        } else {
            authRepo.logout();
            setLoading(false);

            Toast.makeText(
                    this,
                    "Role akun tidak dikenali.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Intent intent = new Intent(this, tujuan);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
    }


    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnMasuk.setEnabled(!loading);
    }
}