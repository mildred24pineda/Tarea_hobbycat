package com.example.hobbycat.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.hobbycat.models.Hobby;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "hobbies.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla Hobbies
    public static final String TABLE_HOBBIES = "hobbies";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOMBRE = "nombre";
    public static final String COLUMN_DIFICULTAD = "dificultad";

    private static final String CREATE_TABLE_HOBBIES =
            "CREATE TABLE " + TABLE_HOBBIES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NOMBRE + " TEXT NOT NULL, " +
                    COLUMN_DIFICULTAD + " TEXT NOT NULL)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_HOBBIES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOBBIES);
        onCreate(db);
    }

    // Insertar un hobby
    public void insertHobby(Hobby hobby) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, hobby.getNombre());
        values.put(COLUMN_DIFICULTAD, hobby.getDificultad());
        db.insert(TABLE_HOBBIES, null, values);
        db.close();
    }

    // Obtener todos los hobbies
    public List<Hobby> getAllHobbies() {
        List<Hobby> hobbiesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.query(TABLE_HOBBIES, null, null, null, null, null, null)) {
            if (cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
                int nombreIndex = cursor.getColumnIndexOrThrow(COLUMN_NOMBRE);
                int dificultadIndex = cursor.getColumnIndexOrThrow(COLUMN_DIFICULTAD);

                do {
                    Hobby hobby = new Hobby();
                    hobby.setId(cursor.getInt(idIndex));
                    hobby.setNombre(cursor.getString(nombreIndex));
                    hobby.setDificultad(cursor.getString(dificultadIndex));
                    hobbiesList.add(hobby);
                } while (cursor.moveToNext());
            }
        }

        db.close();
        return hobbiesList;
    }

    // Actualizar un hobby
    public void updateHobby(Hobby hobby) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, hobby.getNombre());
        values.put(COLUMN_DIFICULTAD, hobby.getDificultad());
        db.update(TABLE_HOBBIES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(hobby.getId())});
        db.close();
    }

    // Eliminar un hobby
    public void deleteHobby(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HOBBIES, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
    }
}
