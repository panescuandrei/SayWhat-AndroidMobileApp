package es.udc.psi.saywhat;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import es.udc.psi.saywhat.databinding.ActivityGameBinding;
import es.udc.psi.saywhat.game.Game;

public class GameActivity extends AppCompatActivity {

    private ActivityGameBinding binding;
    private Button[] gameButtons = new Button[8];

    // online data
    private FirebaseFirestore db;
    private ListenerRegistration gameListener;
    private String gameId;
    private int myPlayerIndex = -1;
    private boolean isHost = false;

    // local GameState (from db)
    private List<Integer> sequence = new ArrayList<>();
    private List<Integer> activePlayers = new ArrayList<>();
    private int currentPlayerIndex = 0;
    private int currentInputIndex = 0;
    private int buttonsUnlocked = 4;
    private boolean isUserTurn = false;

    private Handler handler = new Handler();
    private Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        initViews();

        int playerCount = getIntent().getIntExtra("PLAYER_COUNT", 2);
        gameId = getIntent().getStringExtra("GAME_ID");
        myPlayerIndex = getIntent().getIntExtra("MY_PLAYER_INDEX", -1);

        binding.tvPlayerCount.setText(getString(R.string.game_players_count, playerCount));

        if (myPlayerIndex == 0) {
            isHost = true;
            initializeOnlineGame(playerCount);
        }

        listenForGameUpdates();
    }

    private void initViews() {
        gameButtons[0] = binding.button1;
        gameButtons[1] = binding.button2;
        gameButtons[2] = binding.button3;
        gameButtons[3] = binding.button4;
        gameButtons[4] = binding.button5;
        gameButtons[5] = binding.button6;
        gameButtons[6] = binding.button7;
        gameButtons[7] = binding.button8;

        for (int i = 0; i < gameButtons.length; i++) {
            final int buttonIndex = i;
            gameButtons[i].setOnClickListener(v -> handlePlayerInput(buttonIndex));
        }
    }

    private void initializeOnlineGame(int count) {
        List<Integer> initialPlayers = new ArrayList<>();
        for (int i = 1; i <= count; i++) initialPlayers.add(i);

        List<Integer> initialSequence = new ArrayList<>();
        initialSequence.add(random.nextInt(4));

        db.collection("games").document(gameId)
                .update(
                        "activePlayerIds", initialPlayers,
                        "sequence", initialSequence,
                        "currentPlayerIndex", 0,
                        "sequence", initialSequence,
                        "buttonsUnlocked", 4,
                        "lastUpdateTimestamp", System.currentTimeMillis()
                );
    }

    private void listenForGameUpdates() {
        gameListener = db.collection("games").document(gameId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null || !snapshot.exists()) return;

                    Game game = snapshot.toObject(Game.class);
                    if (game == null) return;

                    syncGameState(game);
                });
    }

    private void syncGameState(Game game) {
        this.activePlayers = game.getActivePlayerIds();
        this.currentPlayerIndex = game.getCurrentPlayerIndex();
        this.buttonsUnlocked = game.getButtonsUnlocked();

        updateButtonVisibility();

        if (game.getSequence().size() > this.sequence.size()) {
            this.sequence = game.getSequence();
            startTurnVideo();
        } else {
            updateTurnUI();
        }
    }

    private void updateButtonVisibility() {
        for (int i = 0; i < 8; i++) {
            if (i < buttonsUnlocked) {
                gameButtons[i].setVisibility(View.VISIBLE);
                gameButtons[i].setAlpha(1.0f);
                gameButtons[i].setEnabled(true);
            } else {
                gameButtons[i].setVisibility(View.GONE);
            }
        }
    }

    private void startTurnVideo() {
        isUserTurn = false;
        currentInputIndex = 0;

        if (!activePlayers.isEmpty()) {
            int playerId = activePlayers.get(currentPlayerIndex);
            binding.tvPlayerTurn.setText(getString(R.string.game_player_watch, playerId));
            binding.tvPlayerTurn.setVisibility(View.VISIBLE);
        }

        handler.postDelayed(() -> {
            binding.tvPlayerTurn.setVisibility(View.GONE);
            playSequence();
        }, 1500);
    }

    private void playSequence() {
        long delay = 0;

        for (int colorIndex : sequence) {
            handler.postDelayed(() -> flashButton(colorIndex), delay);
            delay += 800;
        }

        handler.postDelayed(this::updateTurnUI, delay);
    }

    private void updateTurnUI() {
        if (activePlayers.isEmpty()) return;

        if (currentPlayerIndex >= activePlayers.size()) currentPlayerIndex = 0;

        int currentTurnPlayerId = activePlayers.get(currentPlayerIndex);

        binding.tvPlayerCount.setText(getString(R.string.game_player_playing, currentTurnPlayerId));

        if (currentTurnPlayerId == (myPlayerIndex + 1)) {
            isUserTurn = true;
            currentInputIndex = 0;
            Toast.makeText(this, R.string.your_turn, Toast.LENGTH_SHORT).show();
        } else {
            isUserTurn = false;
        }

//        if (isHost && currentPlayerIndex == 0 && currentInputIndex == 0) {
//
//        }
    }

    private void flashButton(int index) {
        Button btn = gameButtons[index];
        btn.setAlpha(0.5f);
        handler.postDelayed(() -> btn.setAlpha(1.0f), 400);
    }

    private void handlePlayerInput(int index) {
        int currentTurnPlayerId = activePlayers.get(currentPlayerIndex);
        if (currentTurnPlayerId != (myPlayerIndex + 1)) {
            Toast.makeText(this, R.string.not_your_turn, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isUserTurn) return;

        flashButton(index);

        if (index == sequence.get(currentInputIndex)) {
            currentInputIndex++;
            if (currentInputIndex == sequence.size()) {
                finishTurn(true);
            }
        } else {
            finishTurn(false);
        }
    }

    private void finishTurn(boolean success) {
        isUserTurn = false;

        if (success) {
            int nextIndex = currentPlayerIndex + 1;
            boolean newRound = false;

            if (nextIndex >= activePlayers.size()) {
                nextIndex = 0;
                newRound = true;
            }

            updateFirestoreTurn(nextIndex, newRound);

        } else {
            eliminateMyself();
        }
    }

    private void updateFirestoreTurn(int nextIndex, boolean isNewRound) {
        List<Integer> newSequence = new ArrayList<>(sequence);

        if (buttonsUnlocked > 0) {
            newSequence.add(random.nextInt(buttonsUnlocked));
        }

        int newUnlocked = buttonsUnlocked;
        if (isNewRound && buttonsUnlocked < 8) {
            newUnlocked++;
        }

        if (isNewRound) {
            db.collection("games").document(gameId)
                    .update("currentPlayerIndex", 0,
                            "sequence", newSequence,
                            "buttonsUnlocked", newUnlocked);
        } else {
            db.collection("games").document(gameId)
                    .update("currentPlayerIndex", nextIndex,
                            "sequence", newSequence);
        }
    }

    private void eliminateMyself() {
        activePlayers.remove((Integer)(myPlayerIndex + 1));

        int nextIndex = currentPlayerIndex;
        if (nextIndex >= activePlayers.size()) nextIndex = 0;

        if (activePlayers.size() == 1) {
            Toast.makeText(this, getString(R.string.game_over), Toast.LENGTH_LONG).show();
        }

        db.collection("games").document(gameId)
                .update("activePlayerIds", activePlayers,
                        "currentPlayerIndex", nextIndex);

        binding.tvPlayerTurn.setText(R.string.eliminated);
        binding.tvPlayerTurn.setVisibility(View.VISIBLE);
    }
}