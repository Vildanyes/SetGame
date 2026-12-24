package com.example.setgame.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.example.setgame.R;

/**
 * Manages game sound effects via SoundPool.
 *
 * SoundPool is preferred over MediaPlayer for short, latency-sensitive
 * game sounds because it pre-loads all clips into memory.
 *
 * Three required sounds:
 *   correct  — played when the player finds a valid Set
 *   wrong    — played on an invalid selection
 *   gameOver — played at the end of the game
 */
public class SoundManager {

    private SoundPool soundPool;
    private int idCorrect, idWrong, idGameOver;
    private boolean enabled = true;
    private boolean loaded  = false;

    public SoundManager(Context ctx) {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attrs)
                .build();

        soundPool.setOnLoadCompleteListener((sp, id, status) -> {
            if (status == 0) loaded = true;
        });

        idCorrect  = soundPool.load(ctx, R.raw.sound_correct,  1);
        idWrong    = soundPool.load(ctx, R.raw.sound_wrong,    1);
        idGameOver = soundPool.load(ctx, R.raw.sound_gameover, 1);
    }

    public void playCorrect()  { play(idCorrect);  }
    public void playWrong()    { play(idWrong);    }
    public void playGameOver() { play(idGameOver); }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    public void release() {
        if (soundPool != null) { soundPool.release(); soundPool = null; }
    }

    private void play(int soundId) {
        if (!enabled || soundPool == null) return;
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f);
    }
}
