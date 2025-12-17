package es.udc.psi.saywhat;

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

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import es.udc.psi.saywhat.databinding.ActivityJoinGameBinding;

public class JoinGameActivity extends AppCompatActivity {

    private ActivityJoinGameBinding binding;
    private FirebaseFirestore db;
    private String playerName;
    private String localUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityJoinGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        playerName = getIntent().getStringExtra("player_name");
        SharedPreferences prefs = getSharedPreferences(FourthActivity.PREFS_NAME, Context.MODE_PRIVATE);
        localUserId = prefs.getString("local_user_id", "");

        binding.btnJoin.setOnClickListener(v -> {
            String code = binding.etGameCode.getText().toString().toUpperCase().trim();
            if(code.isEmpty()) {
                binding.etGameCode.setError("Enter code");
                return;
            }
            joinGame(code);
        });
    }

    private void joinGame(String gameId) {
        db.collection("games").document(gameId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        db.collection("games").document(gameId)
                                .update(
                                        "playerNames", FieldValue.arrayUnion(playerName),
                                        "playerIds", FieldValue.arrayUnion(localUserId)
                                )
                                .addOnSuccessListener(aVoid -> {
                                    Intent intent = new Intent(this, LobbyActivity.class);
                                    intent.putExtra("game_id", gameId);
                                    intent.putExtra("is_host", false);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this, R.string.failed_to_join, Toast.LENGTH_SHORT).show());
                    } else {
                        Toast.makeText(this, R.string.game_not_found, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, R.string.network_error, Toast.LENGTH_SHORT).show());
    }
}