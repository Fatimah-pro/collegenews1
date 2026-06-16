package com.example.collegenews;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper: Manages the SQLite database for storing resources.
 * Handles table creation, initial data seeding, and CRUD operations for resources.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database configuration
    private static final String DATABASE_NAME = "resources.db";
    private static final int DATABASE_VERSION = 2;

    // Table and column names
    private static final String TABLE_RESOURCES = "resources";
    private static final String COLUMN_ID = "resource_id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_URL = "url";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_TYPE = "resource_type";
    private static final String COLUMN_RATING = "average_rating";
    private static final String COLUMN_DATE = "added_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called when the database is created for the first time.
     * Defines the table structure and populates initial data.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_RESOURCES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_URL + " TEXT, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_RATING + " REAL, " +
                COLUMN_DATE + " TEXT)";
        db.execSQL(createTable);
        // Add initial sample resources
        seedData(db);
    }

    /**
     * Populates the database with initial resource entries.
     */
    private void seedData(SQLiteDatabase db) {
        insertResource(db, 1, "FIFA Training Centre", "https://www.fifatrainingcentre.com", "Official FIFA platform offering structured drills, coaching plans, and match preparation exercises for all levels.", "Coaching", 5.0f, "2026-01-10 10:00:00");
        insertResource(db, 2, "MyFitnessPal Nutrition Guide", "https://www.myfitnesspal.com/nutrition", "Comprehensive nutrition tracking and meal planning tool tailored for athletes and active individuals.", "Nutrition", 4.7f, "2026-01-12 11:30:00");
        insertResource(db, 3, "NSCA Strength & Conditioning", "https://www.nsca.com/education/articles", "Evidence-based strength and conditioning articles from the National Strength and Conditioning Association.", "Fitness", 4.1f, "2026-01-14 9:00:00");
        insertResource(db, 4, "Sports Injury Clinic", "https://www.sportsinjuryclinic.net", "Practical guides covering injury prevention, rehabilitation techniques, and safe return-to-sport protocols.", "Sports Science", 1.0f, "2026-01-16 14:00:00");
    }

    /**
     * Helper method to insert a single resource into the database.
     */
    private void insertResource(SQLiteDatabase db, int id, String title, String url, String description, String type, float rating, String date) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, id);
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_URL, url);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_RATING, rating);
        values.put(COLUMN_DATE, date);
        db.insert(TABLE_RESOURCES, null, values);
    }

    /**
     * Handles database upgrades by recreating the tables.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESOURCES);
        onCreate(db);
    }

    /**
     * Retrieves all resource records from the database.
     * @return A list of Resource objects.
     */
    public List<Resource> getAllResources() {
        List<Resource> resources = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_RESOURCES, null);

        if (cursor.moveToFirst()) {
            do {
                Resource resource = new Resource(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_URL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_RATING)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                );
                resources.add(resource);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return resources;
    }

    /**
     * Updates the average rating of a specific resource in the database.
     * @param id The ID of the resource to update.
     * @param rating The new rating value.
     */
    public void updateResourceRating(int id, float rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RATING, rating);
        db.update(TABLE_RESOURCES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
