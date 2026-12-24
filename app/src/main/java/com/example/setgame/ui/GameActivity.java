package com.example.setgame.ui;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.setgame.R;
import com.example.setgame.logic.AiOpponent;
import com.example.setgame.logic.GameController;
import com.example.setgame.logic.GameControllerListener;
import com.example.setgame.model.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Main game screen — intentionally thin (Week 6 requirement).
 *
 * This Activity only:
 *   1. Wires up Views
 *   2. Translates controller callbacks into adapter calls / text updates
 *   3. Triggers animations and sounds
 *
 * All game logic lives in GameController. All sound logic in SoundManager.
 */
public class GameActivity extends AppCompatActivity implements GameControllerListener {

    // ── Views ─────────────────────────────────────────────────────────────────
    private RecyclerView recycler;
    private TextView  tvScore, tvRemaining, tvSets, tvAiScore, tvTimer;
    private Button    btnHint, btnDealMore, btnNewGame, btnVsAi;
    private Chronometer chronometer;

    // ── Collaborators ─────────────────────────────────────────────────────────
    private GameController controller;
    private CardAdapter    adapter;
    private SoundManager   soundManager;

    // ── Game state ────────────────────────────────────────────────────────────
    private boolean vsAiMode     = false;
    private boolean timerEnabled = false;
    private CountDownTimer countDownTimer;
    private static final long COUNTDOWN_MS = 3 * 60 * 1000L; // 3-minute countdown

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        bindViews();
        setupRecyclerView();

        soundManager = new SoundManager(this);
        controller   = new GameController(this);

        setupButtons();
        startGame(false);
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    private void bindViews() {
        recycler    = findViewById(R.id.recycler_cards);
        tvScore     = findViewById(R.id.tv_score);
        tvRemaining = findViewById(R.id.tv_remaining);
        tvSets      = findViewById(R.id.tv_sets_found);
        tvAiScore   = findViewById(R.id.tv_ai_score);
        tvTimer     = findViewById(R.id.tv_timer);
        chronometer = findViewById(R.id.chronometer);
        btnHint     = findViewById(R.id.btn_hint);
        btnDealMore = findViewById(R.id.btn_deal_more);
        btnNewGame  = findViewById(R.id.btn_new_game);
        btnVsAi     = findViewById(R.id.btn_vs_ai);
    }

    private void setupRecyclerView() {
        // 3-column grid (Week 5 requirement)
        adapter = new CardAdapter(pos -> controller.cardTapped(pos));
        recycler.setLayoutManager(new GridLayoutManager(this, 3));
        recycler.setAdapter(adapter);
    }

    private void setupButtons() {
        btnHint.setOnClickListener(v -> controller.requestHint());
        btnDealMore.setOnClickListener(v -> controller.dealThreeMore());
        btnNewGame.setOnClickListener(v -> startGame(false));
        btnVsAi.setOnClickListener(v -> startGame(true));
    }

    private void startGame(boolean aiMode) {
        this.vsAiMode = aiMode;
        stopTimer();

        SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE);
        timerEnabled = prefs.getBoolean(SettingsActivity.KEY_TIMER, false);
        soundManager.setEnabled(prefs.getBoolean(SettingsActivity.KEY_SOUND, true));

        String diffStr = prefs.getString(SettingsActivity.KEY_DIFFICULTY, "MEDIUM");
        AiOpponent.Difficulty diff = AiOpponent.Difficulty.valueOf(diffStr);

        // Show/hide AI score label
        tvAiScore.setVisibility(aiMode ? View.VISIBLE : View.GONE);
        tvAiScore.setText("AI: 0");

        controller.startNewGame(aiMode, diff);
        startTimer();
    }

    // ── Timer (Week 7 requirement) ────────────────────────────────────────────

    private void startTimer() {
        if (timerEnabled) {
            // Count-down mode: 3 minutes
            chronometer.setVisibility(View.GONE);
            tvTimer.setVisibility(View.VISIBLE);
            countDownTimer = new CountDownTimer(COUNTDOWN_MS, 1000) {
                @Override public void onTick(long ms) {
                    tvTimer.setText(String.format("⏱ %d:%02d",
                            TimeUnit.MILLISECONDS.toMinutes(ms),
                            TimeUnit.MILLISECONDS.toSeconds(ms) % 60));
                }
                @Override public void onFinish() {
                    tvTimer.setText("⏱ 0:00");
                    // Time's up — trigger game over
                    soundManager.playGameOver();
                    showGameOverDialog(controller.getPlayerScore(), controller.getPlayerSets(),
                            0, COUNTDOWN_MS);
                }
            }.start();
        } else {
            // Count-up (Chronometer)
            tvTimer.setVisibility(View.GONE);
            chronometer.setVisibility(View.VISIBLE);
            chronometer.setBase(SystemClock.elapsedRealtime());
            chronometer.start();
        }
    }

    private void stopTimer() {
        chronometer.stop();
        if (countDownTimer != null) { countDownTimer.cancel(); countDownTimer = null; }
    }

    // ── GameControllerListener ────────────────────────────────────────────────

    @Override
    public void onBoardChanged(List<Card> board) {
        adapter.updateCards(board);
        adapter.clearHint();
    }

    @Override
    public void onSelectionChanged(List<Integer> sel) {
        adapter.updateSelection(sel);
    }

    @Override
    public void onValidSetFound(List<Integer> matched, int score) {
        soundManager.playCorrect();
        for (int idx : matched) fadeFlash(getCardView(idx), true);
        Toast.makeText(this, "SET! +" + 3 + " pts", Toast.LENGTH_SHORT).show();
        tvScore.setText("You: " + score);
    }

    @Override
    public void onInvalidSetSelected(List<Integer> sel, int score) {
        soundManager.playWrong();
        for (int idx : sel) shake(getCardView(idx));
        Toast.makeText(this, "Not a SET! -1 pt", Toast.LENGTH_SHORT).show();
        tvScore.setText("You: " + score);
    }

    @Override
    public void onAiFoundSet(List<Integer> aiIndices, int aiScore) {
        for (int idx : aiIndices) fadeFlash(getCardView(idx), false);
        tvAiScore.setText("AI: " + aiScore);
        Toast.makeText(this, "AI found a SET!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onGameOver(int finalScore, int playerSets, int aiSets, long elapsedMs) {
        stopTimer();
        soundManager.playGameOver();
        showGameOverDialog(finalScore, playerSets, aiSets, elapsedMs);
    }

    @Override
    public void onScoreChanged(int score, int remaining, int sets) {
        tvScore.setText("You: " + score);
        tvRemaining.setText("Deck: " + remaining);
        tvSets.setText("Sets: " + sets);
    }

    @Override
    public void onHintAvailable(int[] hint) {
        List<Integer> hintList = new ArrayList<>();
        for (int i : hint) hintList.add(i);
        adapter.setHint(hintList);
        // Auto-clear hint after 3 seconds
        recycler.postDelayed(() -> adapter.clearHint(), 3000);
    }

    @Override
    public void onNoSetOnBoard() {
        Toast.makeText(this, "No SET on board — dealing 3 more...", Toast.LENGTH_SHORT).show();
    }

    // ── End-game dialog (Week 7 requirement) ─────────────────────────────────

    private void showGameOverDialog(int score, int playerSets, int aiSets, long elapsedMs) {
        long secs = elapsedMs / 1000;
        String time = String.format("%d:%02d", secs / 60, secs % 60);

        StringBuilder msg = new StringBuilder();
        msg.append("Your Score:  ").append(score).append("\n");
        msg.append("Sets Found:  ").append(playerSets).append("\n");
        if (vsAiMode) msg.append("AI Sets:     ").append(aiSets).append("\n");
        msg.append("Time:        ").append(time);

        if (vsAiMode) {
            msg.append("\n\n").append(playerSets > aiSets ? "🏆 You Win!" :
                    playerSets < aiSets ? "AI Wins!" : "It's a Tie!");
        }

        new AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage(msg.toString())
                .setPositiveButton("Play Again", (d, w) -> startGame(vsAiMode))
                .setNegativeButton("Menu", (d, w) -> { /* stay on screen */ })
                .show();
    }

    // ── Options menu ──────────────────────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Settings");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ── Animations (Week 11 requirement) ─────────────────────────────────────

    /**
     * Fade in/out flash — green for valid Set, orange for AI Set.
     */
    private void fadeFlash(View v, boolean green) {
        if (v == null) return;
        int color = green
                ? getResources().getColor(android.R.color.holo_green_light, null)
                : getResources().getColor(android.R.color.holo_orange_light, null);
        v.setBackgroundColor(color);
        v.animate().alpha(0.3f).setDuration(350)
                .withEndAction(() -> v.animate().alpha(1f).setDuration(350)
                        .withEndAction(() -> v.setBackground(null)).start())
                .start();
    }

    /**
     * Shake animation — for invalid Set selection (Week 11 requirement).
     */
    private void shake(View v) {
        if (v == null) return;
        ObjectAnimator.ofFloat(v, "translationX",
                0, 18, -18, 12, -12, 6, -6, 0)
                .setDuration(500)
                .start();
    }

    private View getCardView(int pos) {
        RecyclerView.ViewHolder vh = recycler.findViewHolderForAdapterPosition(pos);
        return vh != null ? vh.itemView : null;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        if (soundManager != null) soundManager.release();
    }
}
