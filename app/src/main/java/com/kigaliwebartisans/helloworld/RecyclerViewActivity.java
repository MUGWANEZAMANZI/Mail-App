package com.kigaliwebartisans.helloworld;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.kigaliwebartisans.helloworld.FeedReaderContract.StudentEntry;

import java.util.ArrayList;
import java.util.List;

public class RecyclerViewActivity extends AppCompatActivity 
        implements AddStudentFragment.OnStudentAddedListener, StudentAdapter.OnStudentClickListener {

    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private StudentDbHelper dbHelper;
    private List<Student> studentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler_view);

        dbHelper = new StudentDbHelper(this);
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        studentList = getAllStudents();
        adapter = new StudentAdapter(this, studentList, this);
        recyclerView.setAdapter(adapter);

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

    private List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                StudentEntry.TABLE_NAME,
                null, null, null, null, null,
                StudentEntry._ID + " DESC"
        );

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(StudentEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_NAME));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_REG_DATE));
            String image = cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_IMAGE_PATH));
            students.add(new Student(id, name, date, image));
        }
        cursor.close();
        return students;
    }

    @Override
    public void onStudentAdded() {
        // Update the list immediately
        studentList = getAllStudents();
        adapter.updateData(studentList);
    }

    @Override
    public void onStudentClick(Student student) {
        // Open fragment in Edit mode
        AddStudentFragment fragment = AddStudentFragment.newInstance(student.getId());
        fragment.setOnStudentAddedListener(this);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}