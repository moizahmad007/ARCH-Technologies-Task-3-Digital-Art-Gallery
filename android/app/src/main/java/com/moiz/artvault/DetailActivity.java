package com.moiz.artvault;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.moiz.artvault.databinding.ActivityDetailBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    private ActivityDetailBinding b;
    private int id;
    private Artwork art;

    private final Callback<Artwork> artCallback = new Callback<Artwork>() {
        @Override
        public void onResponse(Call<Artwork> call, Response<Artwork> r) {
            if (r.isSuccessful() && r.body() != null) bind(r.body());
        }

        @Override
        public void onFailure(Call<Artwork> call, Throwable t) {
            Toast.makeText(DetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        id = getIntent().getIntExtra("id", 0);
        b.btnBack.setOnClickListener(v -> finish());
        b.btnLike.setOnClickListener(v -> ApiClient.get().like(id).enqueue(artCallback));
        b.btnSave.setOnClickListener(v -> ApiClient.get().toggleSave(id).enqueue(artCallback));
        b.btnContact.setOnClickListener(v -> {
            if (art == null) return;
            Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            i.putExtra(Intent.EXTRA_SUBJECT, "About your artwork: " + art.title);
            try {
                startActivity(i);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });

        ApiClient.get().get(id).enqueue(artCallback);
    }

    private void bind(Artwork a) {
        art = a;
        b.ivHero.setBackground(ArtUtil.gradient(a));
        if (a.imageUrl != null) {
            Glide.with(this).load(ApiClient.fullUrl(a.imageUrl)).centerCrop().into(b.ivHero);
        }
        b.tvTitle.setText(a.title);
        b.tvMeta.setText("by " + a.artist + " · " + a.category + " · " + a.year);
        b.tvDesc.setText(a.description == null || a.description.isEmpty() ? "No description." : a.description);
        b.tvStats.setText(a.likes + " likes · " + a.saves + " saves · " + a.comments + " comments");
        b.btnSave.setText(a.saved ? "Saved" : "Save");

        b.tagContainer.removeAllViews();
        if (a.tags != null && !a.tags.isEmpty()) {
            float d = getResources().getDisplayMetrics().density;
            for (String t : a.tags.split(",")) {
                TextView tv = new TextView(this);
                tv.setText("#" + t.trim());
                tv.setTextColor(getColor(R.color.text));
                tv.setTextSize(13);
                tv.setBackgroundResource(R.drawable.bg_tag);
                tv.setPadding((int) (12 * d), (int) (6 * d), (int) (12 * d), (int) (6 * d));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd((int) (8 * d));
                b.tagContainer.addView(tv, lp);
            }
        }
    }
}
