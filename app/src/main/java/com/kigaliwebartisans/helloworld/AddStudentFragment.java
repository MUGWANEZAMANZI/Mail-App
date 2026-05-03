package com.kigaliwebartisans.helloworld;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.kigaliwebartisans.helloworld.FeedReaderContract.CourseEntry;
import com.kigaliwebartisans.helloworld.FeedReaderContract.StudentEntry;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

public class AddStudentFragment extends Fragment {

    private static final String ARG_STUDENT_ID = "student_id";
    // Replace with your computer's IP address (e.g., 192.168.1.10) for tethering
    private static final String BASE_URL = "http://192.168.1.1:8000/api/students"; 
    
    private StudentDbHelper dbHelper;
    private OnStudentAddedListener listener;
    private long studentId = -1;

    private EditText etName, etDate, etCourse, etCredits;
    private TextView tvTitle;
    private Button btnSave;

    public interface OnStudentAddedListener {
        void onStudentAdded();
    }

    public static AddStudentFragment newInstance(long studentId) {
        AddStudentFragment fragment = new AddStudentFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_STUDENT_ID, studentId);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnStudentAddedListener(OnStudentAddedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            studentId = getArguments().getLong(ARG_STUDENT_ID, -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_student, container, false);
        dbHelper = new StudentDbHelper(requireContext());

        tvTitle = view.findViewById(R.id.tv_fragment_title);
        etName = view.findViewById(R.id.et_student_name);
        etDate = view.findViewById(R.id.et_reg_date);
        etCourse = view.findViewById(R.id.et_course_name);
        etCredits = view.findViewById(R.id.et_credits);
        btnSave = view.findViewById(R.id.btn_save);

        etDate.setOnClickListener(v -> showDatePicker(etDate));

        if (studentId != -1) {
            loadStudentData();
            btnSave.setText("Update Student");
            tvTitle.setText("Edit Student");
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String date = etDate.getText().toString();
            String course = etCourse.getText().toString();
            String creditsStr = etCredits.getText().toString();

            if (name.isEmpty() || date.isEmpty() || course.isEmpty() || creditsStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int credits = Integer.parseInt(creditsStr);
            if (studentId == -1) {
                saveData(name, date, course, credits);
            } else {
                updateData(name, date, course, credits);
            }
        });

        return view;
    }

    private void loadStudentData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor studentCursor = db.query(StudentEntry.TABLE_NAME, null, StudentEntry._ID + " = ?", 
                new String[]{String.valueOf(studentId)}, null, null, null);
        
        if (studentCursor.moveToFirst()) {
            etName.setText(studentCursor.getString(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_NAME)));
            etDate.setText(studentCursor.getString(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_REG_DATE)));
        }
        studentCursor.close();

        Cursor courseCursor = db.query(CourseEntry.TABLE_NAME, null, CourseEntry.COLUMN_STUDENT_ID + " = ?", 
                new String[]{String.valueOf(studentId)}, null, null, null);
        
        if (courseCursor.moveToFirst()) {
            etCourse.setText(courseCursor.getString(courseCursor.getColumnIndexOrThrow(CourseEntry.COLUMN_NAME_COURSE_NAME)));
            etCredits.setText(String.valueOf(courseCursor.getInt(courseCursor.getColumnIndexOrThrow(CourseEntry.COLUMN_NAME_CREDITS))));
        }
        courseCursor.close();
    }

    private void showDatePicker(EditText etDate) {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year, month, day) -> etDate.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void saveData(String name, String date, String course, int credits) {
        saveToDatabase(name, date, course, credits);
        syncWithServer(name, date, course, credits, Request.Method.POST, null);
    }

    private void updateData(String name, String date, String course, int credits) {
        updateDatabase(name, date, course, credits);
        syncWithServer(name, date, course, credits, Request.Method.PUT, String.valueOf(studentId));
    }

    private void saveToDatabase(String name, String date, String courseName, int credits) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues studentValues = new ContentValues();
        studentValues.put(StudentEntry.COLUMN_NAME_NAME, name);
        studentValues.put(StudentEntry.COLUMN_NAME_REG_DATE, date);
        studentValues.put(StudentEntry.COLUMN_NAME_IMAGE_PATH, "p1");
        long newId = db.insert(StudentEntry.TABLE_NAME, null, studentValues);

        ContentValues courseValues = new ContentValues();
        courseValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, courseName);
        courseValues.put(CourseEntry.COLUMN_NAME_CREDITS, credits);
        courseValues.put(CourseEntry.COLUMN_STUDENT_ID, newId);
        db.insert(CourseEntry.TABLE_NAME, null, courseValues);
    }

    private void updateDatabase(String name, String date, String courseName, int credits) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues studentValues = new ContentValues();
        studentValues.put(StudentEntry.COLUMN_NAME_NAME, name);
        studentValues.put(StudentEntry.COLUMN_NAME_REG_DATE, date);
        db.update(StudentEntry.TABLE_NAME, studentValues, StudentEntry._ID + " = ?", new String[]{String.valueOf(studentId)});

        ContentValues courseValues = new ContentValues();
        courseValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, courseName);
        courseValues.put(CourseEntry.COLUMN_NAME_CREDITS, credits);
        db.update(CourseEntry.TABLE_NAME, courseValues, CourseEntry.COLUMN_STUDENT_ID + " = ?", new String[]{String.valueOf(studentId)});
    }

    private void syncWithServer(String name, String date, String course, int credits, int method, String id) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("name", name);
            jsonBody.put("regDate", date);
            jsonBody.put("courseName", course);
            jsonBody.put("credits", credits);
            if (id != null) jsonBody.put("id", id);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = id == null ? BASE_URL : BASE_URL + "/" + id;
        JsonObjectRequest request = new JsonObjectRequest(method, url, jsonBody,
                response -> {
                    Toast.makeText(getContext(), "Synced with Server!", Toast.LENGTH_SHORT).show();
                    finishFragment();
                },
                error -> {
                    Log.e("Volley", "Error: " + error.getMessage());
                    Toast.makeText(getContext(), "Saved locally, sync failed.", Toast.LENGTH_SHORT).show();
                    finishFragment();
                });

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(request);
    }

    private void finishFragment() {
        if (listener != null) listener.onStudentAdded();
        getParentFragmentManager().beginTransaction().remove(this).commit();
    }
}