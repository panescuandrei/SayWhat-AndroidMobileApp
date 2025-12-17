package es.udc.psi.saywhat;

import android.content.Context;
import android.content.SharedPreferences;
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
        }

        listenForUpdates();
    }

    private void listenForUpdates() {
        gameListener = db.collection("games").document(gameId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error loading game", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshot != null && snapshot.exists()) {
                        Game game = snapshot.toObject(Game.class);
                        if (game != null) {
                            updateUI(game);
                        }
                    }
                });
    }

    private void updateUI(Game game) {
        List<String> names = game.getPlayerNames();
        StringBuilder sb = new StringBuilder();
        for (String name : names) {
            sb.append(name).append("\n");
        }
        binding.tvPlayerList.setText(sb.toString());

        if (!isHost && "PLAYING".equals(game.getStatus())) {
            Toast.makeText(this, "Game Started!", Toast.LENGTH_SHORT).show();
            // start the game activity
        }
    }

    private void startGame() {
        db.collection("games").document(gameId)
                .update("status", "PLAYING")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Starting...", Toast.LENGTH_SHORT).show();
                    // start the game activity
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameListener != null) {
            gameListener.remove();
        }
    }
}