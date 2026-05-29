package com.example.calcul_mental;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UsernameActivity extends AppCompatActivity {

    private EditText pseudoInput;
    private Button confirmButton;
    private TextView finalScoreText;

    private int finalScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_username);

        pseudoInput = findViewById(R.id.editPseudo);
        confirmButton = findViewById(R.id.buttonConfirm);
        finalScoreText = findViewById(R.id.textFinalScore);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("score")) {
            finalScore = intent.getIntExtra("score", 0);
        }

        finalScoreText.setText(getString(R.string.score) + " : " + finalScore);

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pseudo = pseudoInput.getText().toString().trim();
                if (pseudo.isEmpty()) {
                    Toast.makeText(UsernameActivity.this, "Veuillez entrer un pseudo", Toast.LENGTH_SHORT).show();
                    return;
                }

                ScoreDbHelper dbHelper = new ScoreDbHelper(UsernameActivity.this);
                dbHelper.insertScore(pseudo, finalScore);

                Toast.makeText(UsernameActivity.this, "Merci " + pseudo + " !", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}