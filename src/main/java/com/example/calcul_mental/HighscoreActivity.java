package com.example.calcul_mental;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class HighscoreActivity extends AppCompatActivity {

    private static final int TOP_LIMIT = 10;

    private LinearLayout scoresContainer;
    private TextView highscoreTitle;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_highscore);

        highscoreTitle = findViewById(R.id.textHighscoreTitle);
        scoresContainer = findViewById(R.id.scoresContainer);
        backButton = findViewById(R.id.buttonBack);

        backButton.setOnClickListener(v -> finish());

        displayScores();
    }

    private void displayScores() {
        ScoreDbHelper dbHelper = new ScoreDbHelper(this);
        List<ScoreDbHelper.ScoreEntry> scores = dbHelper.getTopScores(TOP_LIMIT);

        scoresContainer.removeAllViews();

        if (scores.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText(getString(R.string.no_scores));
            emptyText.setTextSize(18);
            emptyText.setGravity(Gravity.CENTER);
            scoresContainer.addView(emptyText);
            return;
        }

        for (int i = 0; i < scores.size(); i++) {
            ScoreDbHelper.ScoreEntry entry = scores.get(i);
            TextView row = new TextView(this);
            String line = (i + 1) + ". " + entry.pseudo + " — " + entry.score;
            row.setText(line);
            row.setTextSize(20);
            row.setPadding(0, 12, 0, 12);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            row.setLayoutParams(params);

            scoresContainer.addView(row);
        }
    }
}
