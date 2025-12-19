package es.udc.psi.saywhat.Multiplayer;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

import com.google.firebase.firestore.FirebaseFirestore;

import es.udc.psi.saywhat.FourthActivity;
import es.udc.psi.saywhat.R;
import es.udc.psi.saywhat.databinding.ActivityThirdBinding;
import es.udc.psi.saywhat.game.Game;

public class ThirdActivity extends AppCompatActivity {

    private ActivityThirdBinding binding;
    private FirebaseFirestore db;
    private String localUserId;
    private String playerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityThirdBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        playerName = getIntent().getStringExtra("player_name");
        if (playerName != null && !playerName.isEmpty()) {
            binding.tvWelcomePlayer.setText(String.format("%s%s", getString(R.string.welcome), playerName));
        }

        SharedPreferences prefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);
        localUserId = prefs.getString("local_user_id", "unknown_user");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if(getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        binding.btnCreateMatch.setOnClickListener(v -> createMatch());

        binding.btnJoinMatch.setOnClickListener(v -> {
            Intent intent = new Intent(ThirdActivity.this, JoinGameActivity.class);
            intent.putExtra("player_name", playerName);
            startActivity(intent);
        });
    }

    private void createMatch() {
        binding.btnCreateMatch.setEnabled(false);
        Toast.makeText(this, R.string.creating, Toast.LENGTH_SHORT).show();

        // generate a random 4-digit code
        int randomCode = new Random().nextInt(9000) + 1000;
        String gameId = String.valueOf(randomCode);

        Game newGame = new Game(gameId, localUserId);
        newGame.setStatus("WAITING");

        Game.PlayerInfo hostInfo = new Game.PlayerInfo(playerName, "ACTIVE", System.currentTimeMillis());
        newGame.getPlayers().put(localUserId,hostInfo);

        newGame.getTurnOrder().add(localUserId);
        newGame.setCurrentTurnUid(localUserId);

        db.collection("games").document(gameId)
                .set(newGame)
                .addOnSuccessListener(aVoid -> {
                    Intent intent = new Intent(ThirdActivity.this, LobbyActivity.class);
                    intent.putExtra("game_id", gameId);
                    intent.putExtra("is_host", true);
                    startActivity(intent);
                    binding.btnCreateMatch.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, R.string.error_creating_game, Toast.LENGTH_SHORT).show();
                    binding.btnCreateMatch.setEnabled(true);
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}