package com.example.calcul_mental;

import android.content.Context;
import android.media.MediaPlayer;

public class AppMusicManager {
    private static AppMusicManager instance;
    private MediaPlayer mediaPlayer;

    private AppMusicManager() {}

    public static AppMusicManager getInstance() {
        if (instance == null) {
            instance = new AppMusicManager();
        }
        return instance;
    }

    public void startMusic(Context context) {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(context, R.raw.background_music);
            mediaPlayer.setLooping(true);
            mediaPlayer.setVolume(0.2f, 0.2f);
            mediaPlayer.start();
        } else if (!mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    public void stopMusic() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

}
