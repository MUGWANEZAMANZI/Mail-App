package com.kigaliwebartisans.helloworld;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.kigaliwebartisans.helloworld.FeedReaderContract.CourseEntry;
import com.kigaliwebartisans.helloworld.FeedReaderContract.StudentEntry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Activity3 extends AppCompatActivity 
        implements AddStudentFragment.OnStudentAddedListener, StudentAdapter.OnStudentClickListener {

    private StudentAdapter adapter;
    private StudentDbHelper dbHelper;
    private List<Student> studentList;
    
    // Use your laptop's IP address. Make sure Laravel is running with: php artisan serve --host=0.0.0.0
    private static final String BASE_URL = "http://10.0.2.2:8000/api/students";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler_view);

        dbHelper = new StudentDbHelper(this);
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        studentList = getAllStudentsFromLocal();
        adapter = new StudentAdapter(this, studentList, this);
        recyclerView.setAdapter(adapter);

        fetchStudentsFromServer();

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> {
            AddStudentFragment fragment = new AddStudentFragment();
            fragment.setOnStudentAddedListener(this);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    private List<Student> getAllStudentsFromLocal() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(StudentEntry.TABLE_NAME, null, null, null, null, null, StudentEntry._ID + " DESC");

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(StudentEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_NAME));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_AGE));
            String dob = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_DOB));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_REG_DATE));
            String department = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_DEPARTMENT));
            int isFullTime = cursor.getInt(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_IS_FULLTIME));
            String image = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_IMAGE_PATH));
            
            // Fixed: Now providing all 8 required arguments to match Student class
            students.add(new Student(id, name, age, dob, date, department, isFullTime, image));
        }
        cursor.close();
        return students;
    }

    private void fetchStudentsFromServer() {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, BASE_URL, null,
                response -> {
                    syncServerDataWithLocal(response);
                    studentList = getAllStudentsFromLocal();
                    adapter.updateData(studentList);
                },
                error -> Log.e("Volley", "Sync failed: " + error.getMessage())
        );
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void syncServerDataWithLocal(JSONArray serverData) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            for (int i = 0; i < serverData.length(); i++) {
                JSONObject obj = serverData.getJSONObject(i);
                
                long id = obj.getLong("id");
                String name = obj.getString("name");
                int age = obj.optInt("age", 20); 
                String dob = obj.optString("dob", ""); 
                String regDate = obj.getString("reg_date"); // JSON: reg_date
                String department = obj.getString("department");
                int isFullTime = obj.getInt("is_fulltime"); // JSON: is_fulltime
                String imagePath = obj.isNull("image_path") ? "p1" : obj.getString("image_path");

                ContentValues values = new ContentValues();
                values.put(StudentEntry._ID, id);
                values.put(StudentEntry.COLUMN_NAME_NAME, name);
                values.put(StudentEntry.COLUMN_NAME_AGE, age);
                values.put(StudentEntry.COLUMN_NAME_DOB, dob);
                values.put(StudentEntry.COLUMN_NAME_REG_DATE, regDate);
                values.put(StudentEntry.COLUMN_NAME_DEPARTMENT, department);
                values.put(StudentEntry.COLUMN_NAME_IS_FULLTIME, isFullTime);
                values.put(StudentEntry.COLUMN_NAME_IMAGE_PATH, imagePath);

                db.replace(StudentEntry.TABLE_NAME, null, values);

                if (obj.has("courses")) {
                    JSONArray courses = obj.getJSONArray("courses");
                    db.delete(CourseEntry.TABLE_NAME, CourseEntry.COLUMN_STUDENT_ID + " = ?", new String[]{String.valueOf(id)});
                    for (int j = 0; j < courses.length(); j++) {
                        JSONObject cObj = courses.getJSONObject(j);
                        ContentValues cValues = new ContentValues();
                        cValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, cObj.getString("course_name"));
                        cValues.put(CourseEntry.COLUMN_NAME_CREDITS, cObj.getInt("credits"));
                        cValues.put(CourseEntry.COLUMN_STUDENT_ID, id);
                        db.insert(CourseEntry.TABLE_NAME, null, cValues);
                    }
                }
            }
        } catch (JSONException e) {
            Log.e("Volley", "JSON Error: " + e.getMessage());
        }
    }

    @Override
    public void onStudentAdded() {
        fetchStudentsFromServer();
    }

    @Override
    public void onStudentClick(Student student) {
        AddStudentFragment fragment = AddStudentFragment.newInstance(student.getId());
        fragment.setOnStudentAddedListener(this);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}