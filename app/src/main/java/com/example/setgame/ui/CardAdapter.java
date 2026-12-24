package com.example.setgame.ui;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.setgame.R;
import com.example.setgame.model.Card;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for the SET game board.
 *
 * ViewHolder Pattern: inflate once in onCreateViewHolder, reuse in onBindViewHolder.
 *
 * Animations:
 *   • New card dealt  → fade-in (alpha 0→1). Using alpha instead of scaleX so
 *     touch events are NEVER blocked during animation.
 *   • Selected card   → slight scale-up (1.06x) via setScaleX/Y.
 *   • Hint cards      → gold background tint.
 */
public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {

    public interface OnCardClickListener { void onCardClick(int position); }

    private List<Card>    cards           = new ArrayList<>();
    private List<Card>    previousCards   = new ArrayList<>();
    private List<Integer> selectedIndices = new ArrayList<>();
    private List<Integer> hintIndices     = new ArrayList<>();
    private final OnCardClickListener clickListener;

    public CardAdapter(OnCardClickListener listener) { this.clickListener = listener; }

    public void updateCards(List<Card> newCards) {
        previousCards = new ArrayList<>(cards);
        cards = new ArrayList<>(newCards);
        notifyDataSetChanged();
    }

    public void updateSelection(List<Integer> sel) {
        selectedIndices = new ArrayList<>(sel);
        notifyDataSetChanged();
    }

    public void setHint(List<Integer> indices) {
        hintIndices = new ArrayList<>(indices);
        notifyDataSetChanged();
    }

    public void clearHint() {
        if (!hintIndices.isEmpty()) { hintIndices.clear(); notifyDataSetChanged(); }
    }

    @NonNull @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_card, parent, false);
        return new CardViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder h, int pos) {
        if (pos >= cards.size()) return;
        Card card    = cards.get(pos);
        boolean sel  = selectedIndices.contains(pos);
        boolean hint = hintIndices.contains(pos);

        // Always reset transform first — prevents stale animation state
        h.itemView.setScaleX(1f);
        h.itemView.setScaleY(1f);
        h.itemView.setAlpha(1f);

        // Load image
        boolean isNew = pos >= previousCards.size()
                || !previousCards.get(pos).getImageFileName().equals(card.getImageFileName());
        h.loadImage(card.getImageFileName());

        // Fade-in for newly dealt cards (alpha animation — never blocks touches)
        if (isNew) {
            h.itemView.setAlpha(0f);
            h.itemView.animate().alpha(1f).setDuration(250).start();
        }

        // Selection: slight scale-up + blue tint
        if (sel) {
            h.itemView.setScaleX(1.06f);
            h.itemView.setScaleY(1.06f);
            h.itemView.setBackgroundColor(0xFF90CAF9); // light blue
        } else if (hint) {
            h.itemView.setBackgroundColor(0xFFFFD700); // gold
        } else {
            h.itemView.setBackgroundColor(0x00000000); // transparent
        }

        h.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onCardClick(h.getAdapterPosition());
        });
    }

    @Override public int getItemCount() { return cards.size(); }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    static class CardViewHolder extends RecyclerView.ViewHolder {
        final ImageView img;

        CardViewHolder(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.card_image);
        }

        void loadImage(String fileName) {
            Context ctx = itemView.getContext();
            try (InputStream is = ctx.getAssets().open("cards/" + fileName)) {
                img.setImageBitmap(BitmapFactory.decodeStream(is));
            } catch (IOException e) {
                img.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }
}
