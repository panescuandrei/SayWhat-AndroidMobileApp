package es.udc.psi.saywhat;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.*;

import java.util.*;

import es.udc.psi.saywhat.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private ActivityMainBinding binding;

    //for sounds
    private MediaPlayer clickPlayer;
    private SharedPreferences sharedPrefs;

    @Override
    protected void onResume() {
        super.onResume();

        if (sharedPrefs == null) {
            sharedPrefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);
        }
        applyVolumeSettings();

//        startService(new Intent(this, MusicService.class));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        //release MediaPlayer resources
        if (clickPlayer != null) {
            clickPlayer.release();
            clickPlayer = null;
        }
    }

    @SuppressLint("RestrictedApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPrefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //sounds
        initializeSoundPlayer();
        applyVolumeSettings();

        //animation for stars
        List<ImageView> starViews = Arrays.asList(
                binding.star1,
                binding.star2,
                binding.star3,
                binding.star4,
                binding.star5,
                binding.star6,
                binding.star7,
                binding.star8
        );
        startStarRotations(starViews);

        //buttons
        setupButtonListeners();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }


    //star animation
    private void startStarRotations(List<ImageView> stars) {
        long duration = 45000;

        for (int i = 0; i < stars.size(); i++) {
            ImageView star = stars.get(i);
            long starDuration = duration + (i * 500);
            float rotationDegrees = 3600f;

            star.animate()
                    .rotationBy(rotationDegrees)
                    .setDuration(starDuration)
                    .setStartDelay(i * 100)
                    .withEndAction(() -> {
                        star.setRotation(0f);
                        startRotation(star, starDuration);
                    })
                    .start();
        }
    }
    private void startRotation(ImageView star, long duration) {
        star.animate()
                .rotationBy(3600f)
                .setDuration(duration)
                .withEndAction(() -> {
                    star.setRotation(0f);
                    startRotation(star, duration);
                })
                .start();
    }

    //sounds player
    private void initializeSoundPlayer(){
        try {
            clickPlayer = MediaPlayer.create(this, R.raw.duck);
            if (clickPlayer == null) {
                Log.e(TAG, "Failed to create clickPlayer.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception creating clickPlayer: " + e.getMessage());
            clickPlayer = null;
        }
    }
    private void applyVolumeSettings() {
        if (sharedPrefs == null) return;

        int soundVolumeProgress = sharedPrefs.getInt(FourthActivity.KEY_SOUND_VOLUME, 100);
        float soundVolume = soundVolumeProgress / 100f;

        if (clickPlayer != null) {
            clickPlayer.setVolume(soundVolume, soundVolume);
        }
    }

    //buttons
    private void setupButtonListeners() {
        binding.buttonSingleplayer.setOnClickListener(v -> {

            //play sound
            if (clickPlayer != null) {
                clickPlayer.start();
            }

            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivity(intent);
        });

        binding.buttonMultiplayer.setOnClickListener(v -> {

            //play sound
            if (clickPlayer != null) {
                clickPlayer.start();
            }

            Intent intent = new Intent(MainActivity.this, ThirdActivity.class);
            startActivity(intent);
        });

        binding.buttonOptions.setOnClickListener(v -> {

            //play sound
            if (clickPlayer != null) {
                clickPlayer.start();
            }

            Intent intent = new Intent(MainActivity.this, FourthActivity.class);
            startActivity(intent);
        });
    }

//    private class SettingsBroadcastReceiver extends BroadcastReceiver {
//        @Override
//        public void onReceive(Context context, Intent intent) {
//            if (intent.getAction() != null && intent.getAction().equals(FourthActivity.ACTION_SETTINGS_CHANGED)) {
//                applyVolumeSettings();
//            }
//        }
//    }
}