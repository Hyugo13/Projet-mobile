package com.example.calcul_mental;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ScoreDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "calcul_mental.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_SCORES = "scores";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_PSEUDO = "pseudo";
    private static final String COLUMN_SCORE = "score";

    public ScoreDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_SCORES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_PSEUDO + " TEXT NOT NULL, "
                + COLUMN_SCORE + " INTEGER NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);
        onCreate(db);
    }

    public void insertScore(String pseudo, int score) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PSEUDO, pseudo);
        values.put(COLUMN_SCORE, score);
        db.insert(TABLE_SCORES, null, values);
        db.close();
    }

    public List<ScoreEntry> getTopScores(int limit) {
        List<ScoreEntry> scores = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT " + COLUMN_PSEUDO + ", " + COLUMN_SCORE
                + " FROM " + TABLE_SCORES
                + " ORDER BY " + COLUMN_SCORE + " DESC"
                + " LIMIT " + limit;
        Cursor cursor = db.rawQuery(query, null);

        while (cursor.moveToNext()) {
            String pseudo = cursor.getString(0);
            int score = cursor.getInt(1);
            scores.add(new ScoreEntry(pseudo, score));
        }

        cursor.close();
        db.close();
        return scores;
    }

    public static class ScoreEntry {
        public final String pseudo;
        public final int score;

        public ScoreEntry(String pseudo, int score) {
            this.pseudo = pseudo;
            this.score = score;
        }
    }
}
