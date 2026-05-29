package com.example.calcul_mental;

import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private static final long QUESTION_TIME = 10000;

    private View flashView;
    private Menu gameMenu;
    private TextView questionTextView, timerTextView, scoreTextView, livesTextView, comboTextView;
    private EditText answerEditText;

    private CountDownTimer countDownTimer;
    private long timeLeftMillis;

    private int comboCount = 0;
    private int correctAnswer;
    private int score = 0;
    private int lives = 3;

    private SoundPool soundPool;
    private int correctSoundId;
    private int wrongSoundId;

    private Random random = new Random();

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_game, menu);
        gameMenu = menu;
        updateGameMenu();
        return true;
    }

    private void updateGameMenu() {
        if (gameMenu == null) return;

        MenuItem scoreItem = gameMenu.findItem(R.id.textScore);
        MenuItem livesItem = gameMenu.findItem(R.id.textLives);
        MenuItem timerItem = gameMenu.findItem(R.id.textTimer);

        if (scoreItem != null) {
            scoreItem.setTitle("Score: " + score);
        }
        if (livesItem != null) {
            livesItem.setTitle("Vies: " + lives);
        }
        if (timerItem != null) {
            double secondsLeft = timeLeftMillis / 1000.0;
            timerItem.setTitle(String.format("Temps: %.1fs", secondsLeft));
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(audioAttributes)
                .build();

        correctSoundId = soundPool.load(this, R.raw.good_sound, 1);
        wrongSoundId = soundPool.load(this, R.raw.wrong_sound, 1);

        flashView = findViewById(R.id.flashView);
        questionTextView = findViewById(R.id.textQuestion);
        answerEditText = findViewById(R.id.editAnswer);
        comboTextView = findViewById(R.id.textCombo);

        updateGameMenu();

        startNewQuestion();
    }

    private void animateCombo() {
        comboTextView.setScaleX(0f);
        comboTextView.setScaleY(0f);
        comboTextView.setAlpha(0f);
        comboTextView.setVisibility(View.VISIBLE);
        comboTextView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(300)
                .start();
    }

    private void updateComboText() {
        if (comboCount > 1) {
            comboTextView.setText("Combo : x" + comboCount + " !");
            animateCombo();
        } else {
            comboTextView.setVisibility(View.GONE);
        }
    }

    private void startNewQuestion() {
        generateQuestion();
        timeLeftMillis = QUESTION_TIME;
        startTimer();
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(timeLeftMillis, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateGameMenu();
            }

            @Override
            public void onFinish() {
                comboCount = 0;
                updateComboText();
                timeLeftMillis = 0;
                lives--;
                updateGameMenu();

                if (lives <= 0) {
                    endGame();
                } else {
                    answerEditText.setText("");
                    startNewQuestion();
                }
            }
        }.start();
    }

    private void flashColor(int color) {
        flashView.setBackgroundColor(color);
        flashView.setAlpha(1f);
        flashView.animate().alpha(0f).setDuration(800).start();
    }

    public void onSubmitAnswer(View view) {
        String answerStr = answerEditText.getText().toString().trim();

        if (answerStr.isEmpty()) {
            return;
        }

        int userAnswer;
        try {
            userAnswer = Integer.parseInt(answerStr);
        } catch (NumberFormatException e) {
            return;
        }

        if (userAnswer == correctAnswer) {
            int baseScore = 10;
            int bonus = (int) (timeLeftMillis / 100);
            flashColor(Color.parseColor("#00FF00"));
            soundPool.play(correctSoundId, 1, 1, 0, 0, 1);

            comboCount++;
            int comboMultiplier = comboCount > 1 ? comboCount/2 : 1;

            score += (baseScore + bonus) * comboMultiplier;
            updateGameMenu();
            updateComboText();

            answerEditText.setText("");
            startNewQuestion();
        } else {
            comboCount = 0;
            flashColor(Color.parseColor("#FF0000"));
            soundPool.play(wrongSoundId, 1, 1, 0, 0, 1);
            updateComboText();
            lives--;
            updateGameMenu();

            answerEditText.setText("");

            if (lives <= 0) {
                endGame();
            } else {
                startNewQuestion();
            }
        }
    }

    private void generateQuestion() {
        int a = random.nextInt(20) + 1;
        int b = random.nextInt(20) + 1;
        int operation = random.nextInt(4);

        String questionText;
        switch (operation) {
            case 0:
                correctAnswer = a + b;
                questionText = a + " + " + b + " = ?";
                break;
            case 1:
                if (b > a) {
                    int temp = a;
                    a = b;
                    b = temp;
                }
                correctAnswer = a - b;
                questionText = a + " - " + b + " = ?";
                break;
            case 2:
                correctAnswer = a * b;
                questionText = a + " × " + b + " = ?";
                break;
            case 3:
                correctAnswer = a;
                int product = a * b;
                questionText = product + " ÷ " + b + " = ?";
                break;
            default:
                correctAnswer = 0;
                questionText = "";
                break;
        }

        questionTextView.setText(questionText);
    }

    private void endGame() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Intent intent = new Intent(this, UsernameActivity.class);
        intent.putExtra("score", score);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

}
