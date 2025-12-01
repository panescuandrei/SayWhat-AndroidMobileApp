package es.udc.psi.saywhat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.SeekBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import es.udc.psi.saywhat.databinding.ActivityFourthBinding;

public class FourthActivity extends AppCompatActivity {

    private ActivityFourthBinding binding;
    private SharedPreferences sharedPrefs;

    public static final String PREFS_NAME = "GameSettings";
//    public static final String KEY_MUSIC_VOLUME = "music_volume";
    public static final String KEY_SOUND_VOLUME = "sound_volume";
    public static final String ACTION_SETTINGS_CHANGED = "es.udc.psi.saywhat.SETTINGS_CHANGED";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityFourthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadSettings();
        setupListeners();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadSettings() {
//        int musicVolume = sharedPrefs.getInt(KEY_MUSIC_VOLUME, 80);
//        binding.musicVolumeSlider.setProgress(musicVolume);
//        binding.musicVolumeSlider.setEnabled(true);

        int soundVolume = sharedPrefs.getInt(KEY_SOUND_VOLUME, 100);
        binding.soundVolumeSlider.setProgress(soundVolume);
        binding.soundVolumeSlider.setEnabled(true);
    }

    private void setupListeners() {
        SharedPreferences.Editor editor = sharedPrefs.edit();

//        binding.musicVolumeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                if (fromUser) {
//                    editor.putInt(KEY_MUSIC_VOLUME, progress);
//                    editor.apply();
//                    sendSettingsChangeBroadcast();
//                }
//            }
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {}
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {}
//        });

        binding.soundVolumeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    editor.putInt(KEY_SOUND_VOLUME, progress);
                    editor.apply();
                    sendSettingsChangeBroadcast();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }
    private void sendSettingsChangeBroadcast() {
        Intent intent = new Intent(ACTION_SETTINGS_CHANGED);
        sendBroadcast(intent);
    }
}
