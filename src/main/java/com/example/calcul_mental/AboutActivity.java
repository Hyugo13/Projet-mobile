package com.example.calcul_mental;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private TextView teamTextView;
    private TextView featuresTextView;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        backButton = findViewById(R.id.buttonBack);
        backButton.setOnClickListener(v -> finish());

        teamTextView = findViewById(R.id.textTeamMembers);
        featuresTextView = findViewById(R.id.textFeatures);

        teamTextView.setText(getString(R.string.team_members));
        featuresTextView.setText(getString(R.string.features));
    }
}