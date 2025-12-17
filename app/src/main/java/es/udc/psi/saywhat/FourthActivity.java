package es.udc.psi.saywhat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import es.udc.psi.saywhat.databinding.ActivityFourthBinding;
import es.udc.psi.saywhat.user.User;

public class FourthActivity extends AppCompatActivity {

    private ActivityFourthBinding binding;
    private SharedPreferences sharedPrefs;
    private FirebaseFirestore db;
    private String localUserId;

    public static final String PREFS_NAME = "GameSettings";
    private static final String KEY_LOCAL_USER_ID = "local_user_id";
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

        db = FirebaseFirestore.getInstance();
        localUserId = sharedPrefs.getString(KEY_LOCAL_USER_ID, null);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadSettings();
        setupListeners();

        setupAccountUi();
        setupAccountButton();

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

    private void setupAccountUi(){
        if(localUserId == null){
            binding.createAccountTv.setText(R.string.create_account);
            binding.createButton.setText(R.string.create_account);
        } else {
            binding.createAccountTv.setText(R.string.account_details_text);
            binding.createButton.setText(R.string.change_details_text);

            db.collection("users")
                    .document(localUserId)
                    .get()
                    .addOnSuccessListener(doc ->{
                        if(doc.exists()){
                            User user = doc.toObject(User.class);
                            if(user!=null){
                                binding.usernameInput.setText(user.getName());
                                binding.emailInput.setText(user.getEmail());
                            }
                        }
                    })
                    .addOnFailureListener( e ->
                        Toast.makeText(this, getText(R.string.account_error).toString(), Toast.LENGTH_SHORT)
                                .show());
        }
    }

    private void setupAccountButton(){
        binding.createButton.setOnClickListener(v->{
            String username = binding.usernameInput.getText().toString().trim();
            String email = binding.emailInput.getText().toString().trim();

            if(username.isEmpty()){
                binding.usernameInput.setError(getText(R.string.name_required).toString());
            }

            if(email.isEmpty()){
                binding.emailInput.setError(getText(R.string.email_required).toString());
            }

            if (localUserId != null) {
                db.collection("users")
                        .document(localUserId)
                        .update("name", username, "email", email)
                        .addOnSuccessListener(s -> {
                            Toast.makeText(this, getText(R.string.details_saved), Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, getText(R.string.account_saving_error), Toast.LENGTH_SHORT).show());
            }

            else {

                db.collection("users")
                        .whereEqualTo("email", email)
                        .get()
                        .addOnSuccessListener(queryDocumentSnapshots -> {
                            if (!queryDocumentSnapshots.isEmpty()) {

                                User existingUser = queryDocumentSnapshots.getDocuments().get(0).toObject(User.class);

                                if (existingUser != null) {

                                    localUserId = existingUser.getUid();
                                    sharedPrefs.edit().putString(KEY_LOCAL_USER_ID, localUserId).apply();
                                    db.collection("users").document(localUserId).update("name", username);

                                    binding.createAccountTv.setText(R.string.account_details_text);
                                    binding.createButton.setText(R.string.change_details_text);

                                    Toast.makeText(this, getString(R.string.welcome_back_options) + username, Toast.LENGTH_SHORT).show();
                                }
                            } else {

                                localUserId = db.collection("users").document().getId();
                                sharedPrefs.edit().putString(KEY_LOCAL_USER_ID, localUserId).apply();

                                User newUser = new User(username, email, localUserId);

                                db.collection("users")
                                        .document(localUserId)
                                        .set(newUser)
                                        .addOnSuccessListener(s -> {
                                            Toast.makeText(this, getText(R.string.details_saved), Toast.LENGTH_SHORT).show();

                                            binding.createAccountTv.setText(R.string.account_details_text);
                                            binding.createButton.setText(R.string.change_details_text);
                                        })
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this, getText(R.string.account_saving_error), Toast.LENGTH_SHORT).show());
                            }
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, getString(R.string.error_checking_account) + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });

        binding.btnLogout.setOnClickListener(v -> {

            sharedPrefs.edit().remove(KEY_LOCAL_USER_ID).apply();
            localUserId = null;


            binding.usernameInput.setText("");
            binding.emailInput.setText("");


            binding.createAccountTv.setText(R.string.create_account);
            binding.createButton.setText(R.string.create_account);

            Toast.makeText(this, R.string.logged_out, Toast.LENGTH_SHORT).show();
        });
    }
}
