package com.example.setgame.logic;

import com.example.setgame.model.Card;
import java.util.List;

/**
 * Bridge between GameController and the UI (Observer/Delegate pattern).
 * GameController never imports any View class — this interface enforces that.
 * All callbacks are delivered on the main thread.
 */
public interface GameControllerListener {
    void onBoardChanged(List<Card> boardCards);
    void onSelectionChanged(List<Integer> selectedIndices);
    void onValidSetFound(List<Integer> matchedIndices, int newScore);
    void onInvalidSetSelected(List<Integer> selectedIndices, int newScore);
    void onGameOver(int finalScore, int setsFoundByPlayer, int setsFoundByAi, long elapsedMs);
    void onScoreChanged(int score, int remainingInDeck, int setsFound);
    void onHintAvailable(int[] hintIndices);
    void onNoSetOnBoard();
    /** AI found and played a Set (only in vs-AI mode). */
    void onAiFoundSet(List<Integer> aiIndices, int aiScore);
}
