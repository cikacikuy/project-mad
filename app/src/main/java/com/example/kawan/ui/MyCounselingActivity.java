
package com.example.kawan.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kawan.R;
import com.example.kawan.data.Callback;
import com.example.kawan.data.CounselingRepository;
import com.example.kawan.model.CounselingRequest;

import java.util.ArrayList;
import java.util.List;

public class MyCounselingActivity extends AppCompatActivity {

    private CounselingRepository repository;
    private RecyclerView rvMyCounseling;
    private ProgressBar progress;
    private TextView tvEmpty, tvSummary;

    private MyCounselingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_counseling);

        repository = new CounselingRepository();

        rvMyCounseling = findViewById(R.id.rvMyCounseling);
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvSummary = findViewById(R.id.tvSummary);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvMyCounseling.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new MyCounselingAdapter(new ArrayList<>());
        rvMyCounseling.setAdapter(adapter);

        loadMyRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (repository != null) {
            loadMyRequests();
        }
    }

    private void loadMyRequests() {

        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        repository.getMyRequests(new Callback<List<CounselingRequest>>() {

            @Override
            public void onSuccess(List<CounselingRequest> requests) {

                progress.setVisibility(View.GONE);

                adapter.setData(requests);

                int total = requests == null ? 0 : requests.size();

                tvSummary.setText(
                        "Total permintaan konseling: " + total
                );

                tvEmpty.setVisibility(
                        total == 0 ? View.VISIBLE : View.GONE
                );
            }

            @Override
            public void onError(String message) {

                progress.setVisibility(View.GONE);

                Toast.makeText(
                        MyCounselingActivity.this,
                        message,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
