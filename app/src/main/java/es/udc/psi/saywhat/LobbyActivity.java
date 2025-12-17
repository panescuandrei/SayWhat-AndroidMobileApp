package es.udc.psi.saywhat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

import es.udc.psi.saywhat.databinding.ActivityLobbyBinding;
import es.udc.psi.saywhat.game.Game;

public class LobbyActivity extends AppCompatActivity {

    private ActivityLobbyBinding binding;
    private FirebaseFirestore db;
    private ListenerRegistration gameListener;
    private String gameId;
    private String localUserId;
    private boolean isHost = false;
    private boolean isFirstLoad = true;
    private Game currentGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLobbyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        gameId = getIntent().getStringExtra("game_id");
        isHost = getIntent().getBooleanExtra("is_host", false);

        SharedPreferences prefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);
        localUserId = prefs.getString("local_user_id", "");

        binding.tvGameCode.setText(gameId);

        if (isHost) {
            binding.btnStart.setVisibility(View.VISIBLE);
            binding.btnStart.setOnClickListener(v -> startGame());

            binding.btnStart.setEnabled(false);
            binding.btnStart.setAlpha(0.5f);
        }

        setupStartButton();
        listenForUpdates();
    }

    private void setupStartButton() {
        if (isHost) {
            binding.btnStart.setText(R.string.start);
            binding.btnStart.setOnClickListener(v -> startGame());

            binding.btnStart.setEnabled(false);
            binding.btnStart.setAlpha(0.5f);
        } else {
            binding.btnStart.setText(R.string.waiting_for_host);
            binding.btnStart.setEnabled(false);
            binding.btnStart.setAlpha(1.0f);
            binding.btnStart.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
        }
    }

    private void listenForUpdates() {
        gameListener = db.collection("games").document(gameId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(this, R.string.error_loading_game, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshot != null && snapshot.exists()) {
                        Game game = snapshot.toObject(Game.class);
                        if (game != null) {
                            if (isFirstLoad) {
                                if ("PLAYING".equals(game.getStatus())) {
                                    Toast.makeText(this, R.string.game_already_in_progress, Toast.LENGTH_LONG).show();
                                    finish();
                                    return;
                                }
                                isFirstLoad = false;
                            }
                            updateUI(game);
                        }
                    }
                });
    }

    private void updateUI(Game game) {
        this.currentGame = game;

        List<String> names = game.getPlayerNames();
        StringBuilder sb = new StringBuilder();
        for (String name : names) {
            sb.append(name).append("\n");
        }
        binding.tvPlayerList.setText(sb.toString());

        if (isHost) {
            if (names.size() >= 2) {
                binding.btnStart.setEnabled(true);
                binding.btnStart.setAlpha(1.0f);
            } else {
                binding.btnStart.setEnabled(false);
                binding.btnStart.setAlpha(0.5f);
            }
        }

        if (!isHost && "PLAYING".equals(game.getStatus())) {
            navigateToGame(names.size());
        }
    }

    private void startGame() {
        db.collection("games").document(gameId)
                .update("status", "PLAYING")
                .addOnSuccessListener(aVoid -> {
                    navigateToGame(currentGame.getPlayerNames().size());
                    Toast.makeText(this, R.string.starting, Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToGame(int playerCount) {
        if (isFinishing()) return;

        String myId = getSharedPreferences("GameSettings", MODE_PRIVATE).getString("local_user_id", null);
        List<String> validIds = currentGame != null ? currentGame.getPlayerIds() : null;

        int myIndex = -1;
        if (validIds != null && myId != null) {
            myIndex = validIds.indexOf(myId);
        }

        if (myIndex == -1 && isHost) {
            myIndex = 0;
        }

        Intent intent = new Intent(LobbyActivity.this, GameActivity.class);
        intent.putExtra("PLAYER_COUNT", playerCount);
        intent.putExtra("GAME_ID", gameId);
        intent.putExtra("MY_PLAYER_INDEX", myIndex);

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameListener != null) {
            gameListener.remove();
        }
    }
}