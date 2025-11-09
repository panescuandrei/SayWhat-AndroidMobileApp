package es.udc.psi.saywhat;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.*;

import java.util.*;

import es.udc.psi.saywhat.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());

        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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

    //buttons
    private void setupButtonListeners() {
        binding.buttonSingleplayer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivity(intent);
        });

        binding.buttonMultiplayer.setOnClickListener(v -> {
            //multiplayer
        });

        binding.buttonOptions.setOnClickListener(v -> {
            //options (sound setting, more themes, etc.)
        });

    }
}