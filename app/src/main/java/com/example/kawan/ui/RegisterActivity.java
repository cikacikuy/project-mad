package com.example.kawan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kawan.R;
import com.example.kawan.data.AuthRepository;
import com.example.kawan.data.Callback;
import com.example.kawan.model.AppUser;
import com.example.kawan.model.Konstanta;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etNama, etEmail, etPassword;
    private Spinner spKelas;
    private CheckBox cbSetuju;
    private Button btnDaftar;
    private ProgressBar progress;
    private final AuthRepository authRepo = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spKelas = findViewById(R.id.spKelas);
        cbSetuju = findViewById(R.id.cbSetuju);
        btnDaftar = findViewById(R.id.btnDaftar);
        progress = findViewById(R.id.progress);
        TextView tvKeLogin = findViewById(R.id.tvKeLogin);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                R.layout.item_spinner_kawan, Konstanta.KELAS);
        adapter.setDropDownViewResource(R.layout.item_spinner_kawan);
        spKelas.setAdapter(adapter);

        btnDaftar.setOnClickListener(v -> daftar());
        tvKeLogin.setOnClickListener(v -> finish());   // kembali ke layar login
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void daftar() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (nama.isEmpty()) {
            etNama.setError("Nama wajib diisi");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email belum benar");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
            return;
        }
        if (spKelas.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Pilih kelas dulu ya", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!cbSetuju.isChecked()) {
            Toast.makeText(this, "Centang persetujuan dulu ya", Toast.LENGTH_SHORT).show();
            return;
        }

        String kelas = spKelas.getSelectedItem().toString();
        setLoading(true);
        authRepo.register(nama, email, password, kelas, new Callback<AppUser>() {
            @Override
            public void onSuccess(AppUser user) {
                Intent intent = new Intent(RegisterActivity.this, SiswaHomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnDaftar.setEnabled(!loading);
    }
}