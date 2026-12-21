package com.moiz.artvault;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.moiz.artvault.databinding.ActivityUploadBinding;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadActivity extends AppCompatActivity {

    private ActivityUploadBinding b;
    private Uri imageUri;

    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    b.ivPreview.setImageURI(uri);
                    b.tvPick.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityUploadBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Digital", "3D", "Photo"});
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        b.spCategory.setAdapter(ad);

        b.pickArea.setOnClickListener(v -> picker.launch("image/*"));
        b.btnPublish.setOnClickListener(v -> publish());

        b.bottomNav.setSelectedItemId(R.id.nav_upload);
        b.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_explore || id == R.id.nav_saved) {
                Intent i = new Intent(this, MainActivity.class);
                i.putExtra("saved", id == R.id.nav_saved);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
                finish();
                return true;
            }
            if (id == R.id.nav_profile) {
                Toast.makeText(this, "Profile coming soon", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        });
    }

    private void publish() {
        String title = b.etTitle.getText().toString().trim();
        String artist = b.etArtist.getText().toString().trim();
        String desc = b.etDesc.getText().toString().trim();
        String category = (String) b.spCategory.getSelectedItem();

        if (imageUri == null) { toast("Please choose an image"); return; }
        if (title.isEmpty()) { b.etTitle.setError("Title is required"); return; }
        if (artist.isEmpty()) { b.etArtist.setError("Artist name is required"); return; }

        b.btnPublish.setEnabled(false);
        b.btnPublish.setText("Publishing...");

        new Thread(() -> {
            try {
                InputStream in = getContentResolver().openInputStream(imageUri);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close();

                String mime = getContentResolver().getType(imageUri);
                if (mime == null) mime = "image/jpeg";
                String ext = mime.endsWith("png") ? ".png" : ".jpg";
                RequestBody imgBody = RequestBody.create(MediaType.parse(mime), out.toByteArray());
                MultipartBody.Part part = MultipartBody.Part.createFormData("image", "upload" + ext, imgBody);

                runOnUiThread(() -> ApiClient.get().upload(
                        text(title), text(artist), text(category), text(desc), part
                ).enqueue(new Callback<Artwork>() {
                    @Override
                    public void onResponse(Call<Artwork> call, Response<Artwork> r) {
                        if (r.isSuccessful()) {
                            toast("Artwork published!");
                            finish(); // Explore reloads in onResume
                        } else {
                            reset("Upload failed (" + r.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<Artwork> call, Throwable t) {
                        reset("Network error. Is the server running?");
                    }
                }));
            } catch (Exception e) {
                runOnUiThread(() -> reset("Could not read image"));
            }
        }).start();
    }

    private RequestBody text(String s) {
        return RequestBody.create(MediaType.parse("text/plain"), s);
    }

    private void reset(String msg) {
        toast(msg);
        b.btnPublish.setEnabled(true);
        b.btnPublish.setText("Publish to Gallery");
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }
}
