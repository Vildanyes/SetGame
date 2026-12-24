package com.example.setgame.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

import com.example.setgame.R;

/**
 * Settings screen — persists user preferences via SharedPreferences.
 *
 * Configurable options (Week 10 requirement):
 *   • Timer on/off
 *   • Sound on/off
 *   • AI Difficulty: Easy / Medium / Hard
 *
 * SharedPreferences are read in GameActivity on every game start,
 * so changes take effect on the next new game.
 */
public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS         = "set_game_prefs";
    public static final String KEY_TIMER     = "timer_enabled";
    public static final String KEY_SOUND     = "sound_enabled";
    public static final String KEY_DIFFICULTY = "difficulty"; // "EASY" / "MEDIUM" / "HARD"

    private SharedPreferences prefs;
    private Switch  switchTimer, switchSound;
    private RadioGroup rgDifficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Settings");

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        switchTimer     = findViewById(R.id.switch_timer);
        switchSound     = findViewById(R.id.switch_sound);
        rgDifficulty    = findViewById(R.id.rg_difficulty);

        // Load saved values
        switchTimer.setChecked(prefs.getBoolean(KEY_TIMER, false));
        switchSound.setChecked(prefs.getBoolean(KEY_SOUND, true));

        String diff = prefs.getString(KEY_DIFFICULTY, "MEDIUM");
        switch (diff) {
            case "EASY":   ((RadioButton) findViewById(R.id.rb_easy)).setChecked(true);   break;
            case "HARD":   ((RadioButton) findViewById(R.id.rb_hard)).setChecked(true);   break;
            default:       ((RadioButton) findViewById(R.id.rb_medium)).setChecked(true); break;
        }

        // Auto-save on every change
        switchTimer.setOnCheckedChangeListener((b, on) ->
                prefs.edit().putBoolean(KEY_TIMER, on).apply());

        switchSound.setOnCheckedChangeListener((b, on) ->
                prefs.edit().putBoolean(KEY_SOUND, on).apply());

        rgDifficulty.setOnCheckedChangeListener((g, id) -> {
            String d = "MEDIUM";
            if (id == R.id.rb_easy) d = "EASY";
            else if (id == R.id.rb_hard) d = "HARD";
            prefs.edit().putString(KEY_DIFFICULTY, d).apply();
        });
    }
}
