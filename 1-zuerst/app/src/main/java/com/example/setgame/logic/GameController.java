package com.example.setgame.logic;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import com.example.setgame.model.Card;
import com.example.setgame.model.Deck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The brain of the SET game — all game logic lives here, zero View knowledge.
 *
 * Implements the state machine described in the GameController document:
 *   IDLE → SELECTING (1 card) → SELECTING (2 cards) → VALIDATING → ANIMATING → IDLE
 *
 * Supports two game modes:
 *   • Single-player  — user races against the clock (optional CountDownTimer).
 *   • vs-AI          — user races against the AiOpponent.
 *
 * Handler.postDelayed() drives all deferred work (animation completion, AI moves).
 */
public class GameController {

    // ── Constants ─────────────────────────────────────────────────────────────
    private static final int  INITIAL_DEAL       = 12;
    private static final long ANIMATION_DELAY_MS = 900;
    private static final int  REWARD             = 3;
    private static final int  PENALTY            = 1;

    // ── State ─────────────────────────────────────────────────────────────────
    private Deck             deck;
    private final List<Card>    boardCards      = new ArrayList<>();
    private final List<Integer> selectedIndices = new ArrayList<>();
    private GameState        state             = GameState.IDLE;

    private int  playerScore  = 0;
    private int  aiScore      = 0;
    private int  playerSets   = 0;
    private int  aiSets       = 0;
    private long startTimeMs  = 0;

    // ── Collaborators ─────────────────────────────────────────────────────────
    private final GameControllerListener listener;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AiOpponent aiOpponent;
    private boolean vsAi = false;

    public GameController(GameControllerListener listener) {
        this.listener = listener;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Start a new single-player game.
     */
    public void startNewGame() {
        startNewGame(false, AiOpponent.Difficulty.MEDIUM);
    }

    /**
     * Start a new game.
     * @param vsAiMode  true = vs AI opponent
     * @param difficulty AI difficulty (ignored in single-player)
     */
    public void startNewGame(boolean vsAiMode, AiOpponent.Difficulty difficulty) {
        this.vsAi = vsAiMode;

        // Stop old AI if any
        if (aiOpponent != null) aiOpponent.pause();

        deck = new Deck();
        boardCards.clear();
        selectedIndices.clear();
        playerScore = 0; aiScore = 0;
        playerSets  = 0; aiSets  = 0;
        state = GameState.IDLE;
        startTimeMs = SystemClock.elapsedRealtime();

        boardCards.addAll(deck.deal(INITIAL_DEAL));
        ensureSetOnBoard();

        if (vsAi) {
            aiOpponent = new AiOpponent(difficulty, this::onAiPlay);
            aiOpponent.start();
            aiOpponent.onBoardChanged(new ArrayList<>(boardCards));
        }

        notifyBoard();
        notifyScore();
    }

    /**
     * Called when the player taps a card at the given board index.
     */
    public void cardTapped(int index) {
        if (state == GameState.ANIMATING || state == GameState.VALIDATING) return;
        if (index < 0 || index >= boardCards.size()) return;

        if (selectedIndices.contains(index)) {
            selectedIndices.remove(Integer.valueOf(index));
            state = selectedIndices.isEmpty() ? GameState.IDLE : GameState.SELECTING;
        } else {
            selectedIndices.add(index);
            if (selectedIndices.size() < 3) {
                state = GameState.SELECTING;
            } else {
                // Show 3rd card as selected BEFORE validating
                listener.onSelectionChanged(new ArrayList<>(selectedIndices));
                state = GameState.VALIDATING;
                validatePlayerSelection();
                return;
            }
        }
        listener.onSelectionChanged(new ArrayList<>(selectedIndices));
    }

    /** Reveal one valid Set as a hint (clears selection first). */
    public void requestHint() {
        if (state == GameState.ANIMATING) return;
        int[] hint = SetValidator.findAnySet(boardCards);
        if (hint != null) listener.onHintAvailable(hint);
    }

    /** Manually deal 3 more cards (allowed even if Sets exist). */
    public void dealThreeMore() {
        if (deck.isEmpty()) return;
        boardCards.addAll(deck.deal(3));
        notifyBoard();
        notifyScore();
        if (vsAi && aiOpponent != null) aiOpponent.onBoardChanged(new ArrayList<>(boardCards));
    }

    // ── Read-only properties ──────────────────────────────────────────────────

    public List<Card> getBoardCards()      { return Collections.unmodifiableList(boardCards); }
    public List<Integer> getSelectedIndices() { return Collections.unmodifiableList(selectedIndices); }
    public int  getPlayerScore()           { return playerScore; }
    public int  getAiScore()               { return aiScore; }
    public int  getRemainingInDeck()       { return deck != null ? deck.remaining() : 0; }
    public int  getPlayerSets()            { return playerSets; }

    // ── Player validation ─────────────────────────────────────────────────────

    private void validatePlayerSelection() {
        List<Integer> snap = new ArrayList<>(selectedIndices);
        boolean valid = isValidTriple(snap);

        if (valid) {
            playerScore += REWARD;
            playerSets++;
            listener.onValidSetFound(new ArrayList<>(snap), playerScore);
        } else {
            playerScore = Math.max(0, playerScore - PENALTY);
            listener.onInvalidSetSelected(new ArrayList<>(snap), playerScore);
        }

        state = GameState.ANIMATING;
        handler.postDelayed(() -> {
            if (valid) replaceOrRemove(snap, true);
            selectedIndices.clear();
            state = GameState.IDLE;
            listener.onSelectionChanged(new ArrayList<>());  // clear visual selection
            notifyBoard();
            notifyScore();
            checkGameOver();
        }, ANIMATION_DELAY_MS);
    }

    // ── AI play ───────────────────────────────────────────────────────────────

    /**
     * AI has decided to play indices. Called on the main thread.
     * Ignored if the board has changed (indices out of range).
     */
    private void onAiPlay(int[] indices) {
        if (state == GameState.ANIMATING || state == GameState.VALIDATING) return;
        if (indices[0] >= boardCards.size() || indices[1] >= boardCards.size() || indices[2] >= boardCards.size())
            return;

        List<Integer> aiIdx = new ArrayList<>();
        aiIdx.add(indices[0]); aiIdx.add(indices[1]); aiIdx.add(indices[2]);

        if (!isValidTriple(aiIdx)) return; // board changed, skip

        aiScore += REWARD;
        aiSets++;

        listener.onAiFoundSet(new ArrayList<>(aiIdx), aiScore);

        state = GameState.ANIMATING;
        handler.postDelayed(() -> {
            replaceOrRemove(aiIdx, false);
            state = GameState.IDLE;
            notifyBoard();
            notifyScore();
            if (aiOpponent != null) aiOpponent.onBoardChanged(new ArrayList<>(boardCards));
            checkGameOver();
        }, ANIMATION_DELAY_MS);
    }

    // ── Board management ──────────────────────────────────────────────────────

    private boolean isValidTriple(List<Integer> idx) {
        return SetValidator.isValidSet(
            boardCards.get(idx.get(0)),
            boardCards.get(idx.get(1)),
            boardCards.get(idx.get(2)));
    }

    /**
     * Remove/replace matched cards.
     * Sort indices descending so earlier indices are not shifted during removal.
     */
    private void replaceOrRemove(List<Integer> indices, boolean notifyAi) {
        List<Integer> sorted = new ArrayList<>(indices);
        sorted.sort(Collections.reverseOrder());

        if (!deck.isEmpty() && boardCards.size() <= INITIAL_DEAL) {
            for (int idx : sorted) {
                Card next = deck.deal();
                if (next != null) boardCards.set(idx, next);
                else              boardCards.remove(idx);
            }
        } else {
            for (int idx : sorted) boardCards.remove(idx);
        }

        ensureSetOnBoard();
        if (notifyAi && vsAi && aiOpponent != null)
            aiOpponent.onBoardChanged(new ArrayList<>(boardCards));
    }

    /** Keep dealing 3 cards until a Set exists on the board (or deck runs out). */
    private void ensureSetOnBoard() {
        while (SetValidator.findAnySet(boardCards) == null && !deck.isEmpty()) {
            boardCards.addAll(deck.deal(3));
            listener.onNoSetOnBoard();
        }
    }

    private void checkGameOver() {
        if (deck.isEmpty() && SetValidator.findAnySet(boardCards) == null) {
            if (aiOpponent != null) aiOpponent.pause();
            long elapsed = SystemClock.elapsedRealtime() - startTimeMs;
            listener.onGameOver(playerScore, playerSets, aiSets, elapsed);
        }
    }

    private void notifyBoard() {
        listener.onBoardChanged(new ArrayList<>(boardCards));
    }

    private void notifyScore() {
        listener.onScoreChanged(playerScore, deck != null ? deck.remaining() : 0, playerSets);
    }
}
