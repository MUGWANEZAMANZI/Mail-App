package com.kigaliwebartisans.helloworld;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.kigaliwebartisans.helloworld.FeedReaderContract.*;

public class StudentDbHelper extends SQLiteOpenHelper {
    public static final int DATABASE_VERSION = 3; // Increment version for age and dob
    public static final String DATABASE_NAME = "Student.db";

    private static final String SQL_CREATE_STUDENTS =
            "CREATE TABLE " + StudentEntry.TABLE_NAME + " (" +
                    StudentEntry._ID + " INTEGER PRIMARY KEY," +
                    StudentEntry.COLUMN_NAME_NAME + " TEXT," +
                    StudentEntry.COLUMN_NAME_AGE + " INTEGER," +
                    StudentEntry.COLUMN_NAME_DOB + " TEXT," +
                    StudentEntry.COLUMN_NAME_REG_DATE + " TEXT," +
                    StudentEntry.COLUMN_NAME_DEPARTMENT + " TEXT," +
                    StudentEntry.COLUMN_NAME_IS_FULLTIME + " INTEGER," +
                    StudentEntry.COLUMN_NAME_IMAGE_PATH + " TEXT)";

    private static final String SQL_CREATE_COURSES =
            "CREATE TABLE " + CourseEntry.TABLE_NAME + " (" +
                    CourseEntry._ID + " INTEGER PRIMARY KEY," +
                    CourseEntry.COLUMN_NAME_COURSE_NAME + " TEXT," +
                    CourseEntry.COLUMN_NAME_CREDITS + " INTEGER," +
                    CourseEntry.COLUMN_STUDENT_ID + " INTEGER," +
                    "FOREIGN KEY(" + CourseEntry.COLUMN_STUDENT_ID + ") REFERENCES " +
                    StudentEntry.TABLE_NAME + "(" + StudentEntry._ID + "))";

    public StudentDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_STUDENTS);
        db.execSQL(SQL_CREATE_COURSES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + CourseEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + StudentEntry.TABLE_NAME);
        onCreate(db);
    }
}