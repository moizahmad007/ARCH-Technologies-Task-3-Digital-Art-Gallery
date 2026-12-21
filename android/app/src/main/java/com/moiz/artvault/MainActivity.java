package com.moiz.artvault;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.chip.Chip;
import com.moiz.artvault.databinding.ActivityMainBinding;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Explore + Saved screens (same layout, "saved" flag switches the list). */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding b;
    private ArtworkAdapter adapter;
    private boolean savedMode = false;
    private String category = "All";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        savedMode = getIntent().getBooleanExtra("saved", false);
        updateTitle();

        adapter = new ArtworkAdapter(a -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("id", a.id);
            startActivity(i);
        });
        b.rv.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        b.rv.setAdapter(adapter);

        b.chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            Chip chip = group.findViewById(ids.get(0));
            category = chip.getText().toString();
            load();
        });

        b.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable e) {
                if (searchRunnable != null) handler.removeCallbacks(searchRunnable);
                searchRunnable = () -> load();
                handler.postDelayed(searchRunnable, 300);
            }
        });

        // select first, then attach listener (so no navigation fires on start)
        b.bottomNav.setSelectedItemId(savedMode ? R.id.nav_saved : R.id.nav_explore);
        b.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_explore) {
                savedMode = false;
                updateTitle();
                load();
                return true;
            } else if (id == R.id.nav_saved) {
                savedMode = true;
                updateTitle();
                load();
                return true;
            } else if (id == R.id.nav_upload) {
                startActivity(new Intent(this, UploadActivity.class));
                return false;
            } else {
                Toast.makeText(this, "Profile coming soon", Toast.LENGTH_SHORT).show();
                return false;
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        boolean wantSaved = intent.getBooleanExtra("saved", false);
        b.bottomNav.setSelectedItemId(wantSaved ? R.id.nav_saved : R.id.nav_explore);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void updateTitle() {
        b.tvSub.setText(savedMode ? "Saved artworks" : "Digital Art Gallery");
    }

    private void load() {
        String q = b.etSearch.getText().toString().trim();
        ApiClient.get()
                .list(category.equals("All") ? null : category, q.isEmpty() ? null : q, savedMode ? 1 : null)
                .enqueue(new Callback<List<Artwork>>() {
                    @Override
                    public void onResponse(Call<List<Artwork>> call, Response<List<Artwork>> r) {
                        if (r.isSuccessful() && r.body() != null) {
                            adapter.setItems(r.body());
                            boolean empty = r.body().isEmpty();
                            b.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                            b.tvEmpty.setText(savedMode ? "No saved artworks yet" : "No artworks found");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Artwork>> call, Throwable t) {
                        b.tvEmpty.setVisibility(View.VISIBLE);
                        b.tvEmpty.setText("Could not load artworks.\nIs the server running?");
                    }
                });
    }
}
