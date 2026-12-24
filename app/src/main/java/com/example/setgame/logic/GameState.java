package com.example.setgame.logic;

/**
 * State machine durumları.
 * ANIMATING sırasında dokunuşlar yoksayılır → "double-tap bug" önlemi.
 */
public enum GameState {
    IDLE,       // ilk dokunuş bekleniyor
    SELECTING,  // 1 veya 2 kart seçildi
    VALIDATING, // 3. kart seçildi, kontrol ediliyor
    ANIMATING   // animasyon oynuyor, dokunuş engelli
}
