package es.udc.psi.saywhat;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import es.udc.psi.saywhat.databinding.ActivitySecondBinding;

public class SecondActivity extends AppCompatActivity {

    private ActivitySecondBinding binding;

    private int currentRound = 0;
    private int currentStep = 0;
    private int numberOfRounds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySecondBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Right now this is static for testing, and making sure the click registration works properly

        numberOfRounds = 4;

        int[][] sequence = {
                {1},
                {1, 3},
                {1, 3, 4},
                {1, 3, 4, 2}
        };

        View.OnClickListener buttonClickListener = v -> {
            int buttonPressed = 0;

            if (v == binding.button1) buttonPressed = 1;
            else if (v == binding.button2) buttonPressed = 2;
            else if (v == binding.button3) buttonPressed = 3;
            else if (v == binding.button4) buttonPressed = 4;

            if (buttonPressed == sequence[currentRound][currentStep]) {
                currentStep++;

                if (currentStep == sequence[currentRound].length) {
                    currentRound++;
                    currentStep = 0;

                    if (currentRound == numberOfRounds) {
                        Toast.makeText(this, getText(R.string.you_won_text), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, getText(R.string.next_round), Toast.LENGTH_SHORT).show();
                        // TODO: Here we need to do the new sequence (need to make this algorithm)
                    }
                }
            } else {
                Toast.makeText(this, getText(R.string.wrong_button_text), Toast.LENGTH_SHORT).show();
                currentRound = 0;
                currentStep = 0;
                // TODO: Here we can restart game animation
            }
        };


        binding.button1.setOnClickListener(buttonClickListener);
        binding.button2.setOnClickListener(buttonClickListener);
        binding.button3.setOnClickListener(buttonClickListener);
        binding.button4.setOnClickListener(buttonClickListener);

    }
}