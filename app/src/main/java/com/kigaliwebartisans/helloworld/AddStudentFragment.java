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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.kigaliwebartisans.helloworld.FeedReaderContract.CourseEntry;
import com.kigaliwebartisans.helloworld.FeedReaderContract.StudentEntry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

public class AddStudentFragment extends Fragment {

    private static final String ARG_STUDENT_ID = "student_id";
    
    // tethering usually assigns 192.168.43.1 or 192.168.1.1 to the gateway.
    // Replace with your computer's actual IP address.
    private static final String BASE_URL = "http://172.31.248.110:8000/api/students";
    
    private StudentDbHelper dbHelper;
    private OnStudentAddedListener listener;
    private long studentId = -1;

    private EditText etName, etAge, etDob, etDate, etCourse, etCredits;
    private Spinner spDepartment;
    private CheckBox cbIsFullTime;
    private TextView tvTitle;
    private Button btnSave;

    private String[] departments = {"Computer Science", "Engineering", "Business", "Arts", "Science"};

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
        etAge = view.findViewById(R.id.et_student_age);
        etDob = view.findViewById(R.id.et_student_dob);
        etDate = view.findViewById(R.id.et_reg_date);
        spDepartment = view.findViewById(R.id.sp_department);
        cbIsFullTime = view.findViewById(R.id.cb_is_fulltime);
        etCourse = view.findViewById(R.id.et_course_name);
        etCredits = view.findViewById(R.id.et_credits);
        btnSave = view.findViewById(R.id.btn_save);

        // Setup Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, departments);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDepartment.setAdapter(adapter);

        etDob.setOnClickListener(v -> showDatePicker(etDob));
        etDate.setOnClickListener(v -> showDatePicker(etDate));

        if (studentId != -1) {
            loadStudentData();
            btnSave.setText("Update Student");
            tvTitle.setText("Edit Student");
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String ageStr = etAge.getText().toString();
            String dob = etDob.getText().toString();
            String date = etDate.getText().toString();
            String dept = spDepartment.getSelectedItem().toString();
            boolean isFullTime = cbIsFullTime.isChecked();
            String course = etCourse.getText().toString();
            String creditsStr = etCredits.getText().toString();

            if (name.isEmpty() || ageStr.isEmpty() || dob.isEmpty() || date.isEmpty() || course.isEmpty() || creditsStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int age = Integer.parseInt(ageStr);
            int credits = Integer.parseInt(creditsStr);
            
            if (studentId == -1) {
                saveData(name, age, dob, date, dept, isFullTime, course, credits);
            } else {
                updateData(name, age, dob, date, dept, isFullTime, course, credits);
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
            etAge.setText(String.valueOf(studentCursor.getInt(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_AGE))));
            etDob.setText(studentCursor.getString(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_DOB)));
            etDate.setText(studentCursor.getString(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_REG_DATE)));
            
            String dept = studentCursor.getString(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_DEPARTMENT));
            for (int i = 0; i < departments.length; i++) {
                if (departments[i].equals(dept)) {
                    spDepartment.setSelection(i);
                    break;
                }
            }
            cbIsFullTime.setChecked(studentCursor.getInt(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_IS_FULLTIME)) == 1);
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

    private void showDatePicker(EditText et) {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year, month, day) -> et.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void saveData(String name, int age, String dob, String date, String dept, boolean isFullTime, String course, int credits) {
        long newId = saveToDatabase(name, age, dob, date, dept, isFullTime, course, credits);
        syncWithServer(name, age, dob, date, "p1", course, credits, Request.Method.POST, null);
    }

    private void updateData(String name, int age, String dob, String date, String dept, boolean isFullTime, String course, int credits) {
        updateDatabase(name, age, dob, date, dept, isFullTime, course, credits);
        syncWithServer(name, age, dob, date, "p1", course, credits, Request.Method.PUT, String.valueOf(studentId));
    }

    private long saveToDatabase(String name, int age, String dob, String date, String dept, boolean isFullTime, String courseName, int credits) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues studentValues = new ContentValues();
        studentValues.put(StudentEntry.COLUMN_NAME_NAME, name);
        studentValues.put(StudentEntry.COLUMN_NAME_AGE, age);
        studentValues.put(StudentEntry.COLUMN_NAME_DOB, dob);
        studentValues.put(StudentEntry.COLUMN_NAME_REG_DATE, date);
        studentValues.put(StudentEntry.COLUMN_NAME_DEPARTMENT, dept);
        studentValues.put(StudentEntry.COLUMN_NAME_IS_FULLTIME, isFullTime ? 1 : 0);
        studentValues.put(StudentEntry.COLUMN_NAME_IMAGE_PATH, "p1");
        long newId = db.insert(StudentEntry.TABLE_NAME, null, studentValues);

        ContentValues courseValues = new ContentValues();
        courseValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, courseName);
        courseValues.put(CourseEntry.COLUMN_NAME_CREDITS, credits);
        courseValues.put(CourseEntry.COLUMN_STUDENT_ID, newId);
        db.insert(CourseEntry.TABLE_NAME, null, courseValues);
        return newId;
    }

    private void updateDatabase(String name, int age, String dob, String date, String dept, boolean isFullTime, String courseName, int credits) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues studentValues = new ContentValues();
        studentValues.put(StudentEntry.COLUMN_NAME_NAME, name);
        studentValues.put(StudentEntry.COLUMN_NAME_AGE, age);
        studentValues.put(StudentEntry.COLUMN_NAME_DOB, dob);
        studentValues.put(StudentEntry.COLUMN_NAME_REG_DATE, date);
        studentValues.put(StudentEntry.COLUMN_NAME_DEPARTMENT, dept);
        studentValues.put(StudentEntry.COLUMN_NAME_IS_FULLTIME, isFullTime ? 1 : 0);
        db.update(StudentEntry.TABLE_NAME, studentValues, StudentEntry._ID + " = ?", new String[]{String.valueOf(studentId)});

        ContentValues courseValues = new ContentValues();
        courseValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, courseName);
        courseValues.put(CourseEntry.COLUMN_NAME_CREDITS, credits);
        db.update(CourseEntry.TABLE_NAME, courseValues, CourseEntry.COLUMN_STUDENT_ID + " = ?", new String[]{String.valueOf(studentId)});
    }

    private void syncWithServer(String name, int age, String dob, String date, String image, String course, int credits, int method, String id) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("name", name);
            jsonBody.put("age", age);
            jsonBody.put("dob", dob);
            jsonBody.put("image", image);
            
            // Requirements: POST /api/students expects "courses" array
            JSONArray coursesArray = new JSONArray();
            JSONObject courseObj = new JSONObject();
            courseObj.put("course_name", course);
            courseObj.put("credits", credits);
            coursesArray.put(courseObj);
            jsonBody.put("courses", coursesArray);
            
            // Additional meta-data for your backend
            jsonBody.put("regDate", date);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Fix: Ensure BASE_URL doesn't end with a slash if we're adding one, 
        // or just append the ID directly if BASE_URL already has the trailing slash.
        String url = (id == null) ? BASE_URL : (BASE_URL.endsWith("/") ? BASE_URL + id : BASE_URL + "/" + id);
        
        JsonObjectRequest request = new JsonObjectRequest(method, url, jsonBody,
                response -> {
                    Toast.makeText(getContext(), "Synced with Server!", Toast.LENGTH_SHORT).show();
                    finishFragment();
                },
                error -> {
                    String errorMessage = "Sync failed";
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        String data = new String(error.networkResponse.data);
                        Log.e("Volley", "Status Code: " + statusCode + " | Data: " + data);
                        errorMessage += " (Status: " + statusCode + ")";
                    } else {
                        Log.e("Volley", "Error: " + error.getMessage());
                        if (error.getMessage() != null && error.getMessage().contains("Timeout")) {
                            errorMessage += " (Timeout)";
                        }
                    }
                    
                    Toast.makeText(getContext(), "Saved locally. " + errorMessage, Toast.LENGTH_SHORT).show();
                    finishFragment();
                });

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(request);
    }

    private void finishFragment() {
        if (listener != null) listener.onStudentAdded();
        getParentFragmentManager().beginTransaction().remove(this).commit();
    }
}