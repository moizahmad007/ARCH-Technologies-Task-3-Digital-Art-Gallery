package com.moiz.artvault;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.moiz.artvault.databinding.ItemArtworkBinding;

import java.util.ArrayList;
import java.util.List;

public class ArtworkAdapter extends RecyclerView.Adapter<ArtworkAdapter.VH> {

    public interface OnClick {
        void on(Artwork artwork);
    }

    private static final int[] HEIGHTS = {200, 140, 170, 220, 150, 190};

    private final List<Artwork> items = new ArrayList<>();
    private final OnClick listener;

    public ArtworkAdapter(OnClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Artwork> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemArtworkBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Artwork a = items.get(position);
        float d = h.itemView.getResources().getDisplayMetrics().density;
        h.itemView.getLayoutParams().height = (int) (HEIGHTS[position % HEIGHTS.length] * d);

        h.b.tvTitle.setText(a.title);
        h.b.tvArtist.setText("by " + a.artist);
        h.b.img.setBackground(ArtUtil.gradient(a));

        Glide.with(h.b.img).clear(h.b.img);
        h.b.img.setImageDrawable(null);
        if (a.imageUrl != null) {
            Glide.with(h.b.img).load(ApiClient.fullUrl(a.imageUrl)).centerCrop().into(h.b.img);
        }
        h.itemView.setOnClickListener(v -> listener.on(a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemArtworkBinding b;

        VH(ItemArtworkBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
