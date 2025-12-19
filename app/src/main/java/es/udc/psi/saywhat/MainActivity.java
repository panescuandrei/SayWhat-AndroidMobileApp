package es.udc.psi.saywhat;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.*;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

import es.udc.psi.saywhat.Multiplayer.ThirdActivity;
import es.udc.psi.saywhat.Singleplayer.SecondActivity;
import es.udc.psi.saywhat.databinding.ActivityMainBinding;
import es.udc.psi.saywhat.user.User;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private ActivityMainBinding binding;

    //for sounds
    private MediaPlayer clickPlayer;
    private SharedPreferences sharedPrefs;

    private String currentLanguageCode;



    @Override
    protected void onResume() {
        super.onResume();

        if (sharedPrefs == null) {
            sharedPrefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);
        }
        applyVolumeSettings();
        checkLocaleChange();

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

        sharedPrefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);
        loadLocale();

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

    private void loadLocale() {
        //get saved language (default to english)
        String langCode = sharedPrefs.getString(FourthActivity.KEY_LANGUAGE, "en");
        currentLanguageCode = langCode;
        setLocale(langCode);
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    private void checkLocaleChange() {

        String savedLang = sharedPrefs.getString(FourthActivity.KEY_LANGUAGE, "en");

        if (!savedLang.equals(currentLanguageCode)) {
            setLocale(savedLang);
            recreate();
        }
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

            animateButton(v, () -> {
                Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                startActivity(intent);
            });

        });

        binding.buttonMultiplayer.setOnClickListener(v -> {

            //play sound
            if (clickPlayer != null) {
                clickPlayer.start();
            }

            animateButton(v, () -> {

                String localUserId = sharedPrefs.getString("local_user_id", null);

                if (localUserId == null) {
                    showGuestNamePopUp();
                    return;
                }

                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("users")
                        .document(localUserId)
                        .get()
                        .addOnSuccessListener(doc -> {
                            if (doc.exists()) {
                                User user = doc.toObject(User.class);
                                if (user != null && user.getName() != null && !user.getName().isEmpty()) {
                                    goToMultiplayer(user.getName());
                                } else {
                                    showGuestNamePopUp();
                                }
                            } else {
                                showGuestNamePopUp();
                            }
                        })
                        .addOnFailureListener(e -> showGuestNamePopUp());
            });
        });

        binding.buttonOptions.setOnClickListener(v -> {

            //play sound
            if (clickPlayer != null) {
                clickPlayer.start();
            }

            animateButton(v, () -> {

                Intent intent = new Intent(MainActivity.this, FourthActivity.class);
                startActivity(intent);

            });
        });

        binding.buttonSingleplayer.setOnClickListener(v -> {
            if (clickPlayer != null) {
                clickPlayer.start();
            }

            animateButton(v, () -> {

                int[] buttonCounts = {4, 5, 6, 7, 8};

                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(R.string.select_difficulty_title);

                builder.setItems(R.array.difficulty_levels, (dialog, which) -> {
                    int selectedButtons = buttonCounts[which];

                    Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                    intent.putExtra(getString(R.string.button_count), selectedButtons);
                    startActivity(intent);
                });
                builder.show();
            });
        });


    }

    public void goToMultiplayer(String playerName){
        Intent intent = new Intent(MainActivity.this, ThirdActivity.class);
        intent.putExtra("player_name", playerName);
        startActivity(intent);
    }

    private void showGuestNamePopUp(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.multiplayer_access_title);
        builder.setMessage(R.string.multiplayer_access_message);

        //Create Account
        builder.setPositiveButton(R.string.create_account, (dialog, which) -> {
            Intent intent = new Intent(MainActivity.this, FourthActivity.class);
            startActivity(intent);
        });

        //Guest
        builder.setNegativeButton(R.string.play_as_guest, (dialog, which) -> {
            String newId = java.util.UUID.randomUUID().toString();

            getSharedPreferences("GameSettings", MODE_PRIVATE)
                    .edit()
                    .putString("local_user_id", newId)
                    .apply();

            int randomNum = new Random().nextInt(9999);
            String guestName = "Guest_" + randomNum;
            goToMultiplayer(guestName);
        });

        //Cancel
        builder.setNeutralButton(R.string.cancel, (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

//    private class SettingsBroadcastReceiver extends BroadcastReceiver {
//        @Override
//        public void onReceive(Context context, Intent intent) {
//            if (intent.getAction() != null && intent.getAction().equals(FourthActivity.ACTION_SETTINGS_CHANGED)) {
//                applyVolumeSettings();
//            }
//        }
//    }


    private void animateButton(android.view.View view, Runnable action) {

        view.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(100)
                .withEndAction(() -> {

                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setInterpolator(new android.view.animation.OvershootInterpolator())
                            .setDuration(300)
                            .start();
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(action, 200);
                })
                .start();

    }
}