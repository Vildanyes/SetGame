package com.example.setgame.logic;

import android.os.Handler;
import android.os.Looper;

import com.example.setgame.model.Card;

import java.util.List;
import java.util.Random;

/**
 * Computer AI opponent for vs-AI game mode.
 *
 * After each board change the AI schedules a "find Set" attempt
 * after a difficulty-dependent random delay:
 *   Easy   → 5–10 seconds
 *   Medium → 2–5 seconds
 *   Hard   → 0.3–1 second
 *
 * The AI uses Handler.postDelayed() — runs on the main thread, no threading issues.
 */
public class AiOpponent {

    public enum Difficulty { EASY, MEDIUM, HARD }

    public interface AiListener {
        /** AI has decided to play these 3 board indices as a Set. */
        void onAiPlay(int[] indices);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random  random  = new Random();
    private Difficulty difficulty;
    private AiListener listener;
    private Runnable pending;
    private boolean active = false;

    public AiOpponent(Difficulty difficulty, AiListener listener) {
        this.difficulty = difficulty;
        this.listener   = listener;
    }

    /** Call after every board change so the AI can schedule its next move. */
    public void onBoardChanged(List<Card> board) {
        cancel();
        if (!active) return;

        int[] hint = SetValidator.findAnySet(board);
        if (hint == null) return;

        long delay = pickDelay();
        // Capture snapshot of indices (board may change before delay fires)
        final int[] snap = hint.clone();
        pending = () -> {
            if (active) listener.onAiPlay(snap);
        };
        handler.postDelayed(pending, delay);
    }

    public void start() { active = true; }

    public void pause() { active = false; cancel(); }

    public void resume() { active = true; }

    public void setDifficulty(Difficulty d) { this.difficulty = d; }

    private void cancel() {
        if (pending != null) { handler.removeCallbacks(pending); pending = null; }
    }

    private long pickDelay() {
        switch (difficulty) {
            case EASY:   return 5000 + random.nextInt(5000);   // 5–10 s
            case MEDIUM: return 2000 + random.nextInt(3000);   // 2–5 s
            case HARD:   return 300  + random.nextInt(700);    // 0.3–1 s
            default:     return 5000;
        }
    }
}
