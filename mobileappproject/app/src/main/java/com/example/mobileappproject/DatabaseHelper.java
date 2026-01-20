package com.example.mobileappproject;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "SchoolDB";
    public static final int DB_VERSION = 1;

    public static final String TABLE_MARKS = "marks";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "student_name";
    public static final String COL_SUBJECT = "subject";
    public static final String COL_MARK = "mark";
    public static final String COL_STUDENT_ID = "student_id"; // Shared Column

    // Student Table
    public static final String TABLE_STUDENTS = "students";
    public static final String COL_STUDENT_NAME = "name";
    public static final String COL_STUDENT_ROLL = "roll_no"; // using this as student_id identifier
    public static final String COL_SECTION = "section"; // New Column for Section

    // User Table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_NAME = "username";
    public static final String COL_USER_PASS = "password";
    public static final String COL_USER_ROLE = "role"; // Authorization: role-based access

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION + 5); // Increment Version for new table
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_MARKS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_NAME + " TEXT, " +
                        COL_SUBJECT + " TEXT, " +
                        COL_MARK + " INTEGER, " +
                        COL_STUDENT_ID + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_STUDENTS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_STUDENT_NAME + " TEXT, " +
                        COL_STUDENT_ROLL + " TEXT, " +
                        COL_SECTION + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USER_NAME + " TEXT UNIQUE, " +
                        COL_USER_PASS + " TEXT, " +
                        COL_USER_ROLE + " TEXT)"
        );
        
        // Seed Initial Data
        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MARKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
    
    // Seed Data
    private void seedData(SQLiteDatabase db) {
        // Seed Users for Auth
        db.execSQL("INSERT INTO " + TABLE_USERS + " (" + COL_USER_NAME + ", " + COL_USER_PASS + ", " + COL_USER_ROLE + ") VALUES ('admin', '12345', 'ADMIN')");
        db.execSQL("INSERT INTO " + TABLE_USERS + " (" + COL_USER_NAME + ", " + COL_USER_PASS + ", " + COL_USER_ROLE + ") VALUES ('teacher', 'password', 'TEACHER')");
    }

    // User Auth Method
    public String checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_USER_ROLE + " FROM " + TABLE_USERS + 
                " WHERE " + COL_USER_NAME + "=? AND " + COL_USER_PASS + "=?", 
                new String[]{username, password});
        
        if (cursor != null && cursor.moveToFirst()) {
            String role = cursor.getString(0);
            cursor.close();
            return role; // Return role if authenticated
        }
        return null; // Null if failed
    }

    // Update Password logic
    public boolean updatePassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASS, newPassword);
        int result = db.update(TABLE_USERS, cv, COL_USER_NAME + "=?", new String[]{username});
        return result > 0;
    }

    // Check if user exists (for reset)
    public boolean userExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_NAME + "=?", new String[]{username});
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    // Insert Student
    public boolean addStudent(String name, String rollNo, String section) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_STUDENT_NAME, name);
        cv.put(COL_STUDENT_ROLL, rollNo);
        cv.put(COL_SECTION, section);
        long result = db.insert(TABLE_STUDENTS, null, cv);
        return result != -1;
    }
    
    // Get All Students
    public Cursor getAllStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_STUDENTS, null);
    }

    // Get Students by Section
    public Cursor getStudentsBySection(String section) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_STUDENTS + " WHERE " + COL_SECTION + "=?", new String[]{section});
    }

    // Search Students
    public Cursor getStudentsBySearch(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_STUDENTS + " WHERE " +
                COL_STUDENT_NAME + " LIKE ? OR " + COL_STUDENT_ROLL + " LIKE ?", 
                new String[]{"%" + query + "%", "%" + query + "%"});
    }

    // Search Students by Section and Query
    public Cursor getStudentsBySectionAndSearch(String section, String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_STUDENTS + " WHERE " + COL_SECTION + "=? AND (" +
                COL_STUDENT_NAME + " LIKE ? OR " + COL_STUDENT_ROLL + " LIKE ?)", 
                new String[]{section, "%" + query + "%", "%" + query + "%"});
    }

    // Insert Mark (Existing)
    public boolean addMark(String name, String subject, int mark, String studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COL_NAME, name);
        cv.put(COL_SUBJECT, subject);
        cv.put(COL_MARK, mark);
        cv.put(COL_STUDENT_ID, studentId);

        long result = db.insert(TABLE_MARKS, null, cv);
        return result != -1;
    }

    // Get All Marks
    public Cursor getAllMarks() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_MARKS, null);
    }

    // Get Marks by Section (Join with Student table)
    public Cursor getMarksBySection(String section) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT m.* FROM " + TABLE_MARKS + " m " +
                "INNER JOIN " + TABLE_STUDENTS + " s ON m." + COL_STUDENT_ID + " = s." + COL_STUDENT_ROLL +
                " WHERE s." + COL_SECTION + "=?";
        return db.rawQuery(query, new String[]{section});
    }

    // Search
    public Cursor getMarksBySearch(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_MARKS + " WHERE " +
                COL_NAME + " LIKE ? OR " + COL_STUDENT_ID + " LIKE ?", 
                new String[]{"%" + query + "%", "%" + query + "%"});
    }

    // Search Marks by Section and Query
    public Cursor getMarksBySectionAndSearch(String section, String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT m.* FROM " + TABLE_MARKS + " m " +
                "INNER JOIN " + TABLE_STUDENTS + " s ON m." + COL_STUDENT_ID + " = s." + COL_STUDENT_ROLL +
                " WHERE s." + COL_SECTION + "=? AND (m." + COL_NAME + " LIKE ? OR m." + COL_STUDENT_ID + " LIKE ?)";
        return db.rawQuery(sql, new String[]{section, "%" + query + "%", "%" + query + "%"});
    }
}

