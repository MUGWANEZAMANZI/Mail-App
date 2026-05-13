package com.kigaliwebartisans.helloworld;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.kigaliwebartisans.helloworld.FeedReaderContract.CourseEntry;
import com.kigaliwebartisans.helloworld.FeedReaderContract.StudentEntry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddStudentFragment extends Fragment {

    private static final String ARG_STUDENT_ID = "student_id";
    private static final String BASE_URL = "http://10.0.2.2:8000/api/students";
    
    private StudentDbHelper dbHelper;
    private OnStudentAddedListener listener;
    private long studentId = -1;

    private EditText etName, etAge, etDob, etDate, etCourse, etCredits;
    private Spinner spDepartment;
    private CheckBox cbIsFullTime;
    private TextView tvTitle;
    private Button btnSave, btnDelete, btnSelectImage;
    private ImageView ivStudentImage;

    private byte[] imageBytes = null;
    private String[] departments = {"Computer Science", "Engineering", "Business", "Arts", "Science"};

    private final ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), uri);
                        ivStudentImage.setImageBitmap(bitmap);
                        imageBytes = getFileDataFromDrawable(bitmap);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
    );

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
        ivStudentImage = view.findViewById(R.id.iv_student_image);
        btnSelectImage = view.findViewById(R.id.btn_select_image);
        etName = view.findViewById(R.id.et_student_name);
        etAge = view.findViewById(R.id.et_student_age);
        etDob = view.findViewById(R.id.et_student_dob);
        etDate = view.findViewById(R.id.et_reg_date);
        spDepartment = view.findViewById(R.id.sp_department);
        cbIsFullTime = view.findViewById(R.id.cb_is_fulltime);
        etCourse = view.findViewById(R.id.et_course_name);
        etCredits = view.findViewById(R.id.et_credits);
        btnSave = view.findViewById(R.id.btn_save);
        btnDelete = view.findViewById(R.id.btn_delete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, departments);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDepartment.setAdapter(adapter);

        etDob.setOnClickListener(v -> showDatePicker(etDob));
        etDate.setOnClickListener(v -> showDatePicker(etDate));
        btnSelectImage.setOnClickListener(v -> mGetContent.launch("image/*"));

        if (studentId != -1) {
            loadStudentData();
            btnSave.setText("Update Student");
            tvTitle.setText("Edit Student");
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(v -> confirmDelete());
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

    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Yes", (dialog, which) -> deleteStudent())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteStudent() {
        String url = BASE_URL + "/" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> {
                    deleteFromLocal();
                    Toast.makeText(getContext(), "Student Deleted from server", Toast.LENGTH_SHORT).show();
                    finishFragment();
                },
                error -> {
                    Log.e("Volley", "Delete failed: " + error.getMessage());
                    deleteFromLocal();
                    finishFragment();
                });
        VolleySingleton.getInstance(requireContext()).addToRequestQueue(request);
    }

    private void deleteFromLocal() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(StudentEntry.TABLE_NAME, StudentEntry._ID + " = ?", new String[]{String.valueOf(studentId)});
        db.delete(CourseEntry.TABLE_NAME, CourseEntry.COLUMN_STUDENT_ID + " = ?", new String[]{String.valueOf(studentId)});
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

            String imagePath = studentCursor.getString(studentCursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME_IMAGE_PATH));
            if (imagePath != null && !imagePath.equals("p1")) {
                String fullImageUrl = imagePath.startsWith("http") ? imagePath : "http://10.0.2.2:8000" + imagePath;
                Glide.with(this)
                        .load(fullImageUrl)
                        .placeholder(R.drawable.bg_circle)
                        .error(R.drawable.bg_circle)
                        .into(ivStudentImage);
            }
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

    private byte[] getFileDataFromDrawable(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    private void saveData(String name, int age, String dob, String date, String dept, boolean isFullTime, String course, int credits) {
        saveToDatabase(name, age, dob, date, dept, isFullTime, course, credits);
        syncWithServer(name, age, dob, date, dept, isFullTime, course, credits, Request.Method.POST, null);
    }

    private void updateData(String name, int age, String dob, String date, String dept, boolean isFullTime, String course, int credits) {
        updateDatabase(name, age, dob, date, dept, isFullTime, course, credits);
        syncWithServer(name, age, dob, date, dept, isFullTime, course, credits, Request.Method.PUT, String.valueOf(studentId));
    }

    private long saveToDatabase(String name, int age, String dob, String date, String dept, boolean isFullTime, String courseName, int credits) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(StudentEntry.COLUMN_NAME_NAME, name);
        values.put(StudentEntry.COLUMN_NAME_AGE, age);
        values.put(StudentEntry.COLUMN_NAME_DOB, dob);
        values.put(StudentEntry.COLUMN_NAME_REG_DATE, date);
        values.put(StudentEntry.COLUMN_NAME_DEPARTMENT, dept);
        values.put(StudentEntry.COLUMN_NAME_IS_FULLTIME, isFullTime ? 1 : 0);
        values.put(StudentEntry.COLUMN_NAME_IMAGE_PATH, "p1");
        long newId = db.insert(StudentEntry.TABLE_NAME, null, values);

        ContentValues cValues = new ContentValues();
        cValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, courseName);
        cValues.put(CourseEntry.COLUMN_NAME_CREDITS, credits);
        cValues.put(CourseEntry.COLUMN_STUDENT_ID, newId);
        db.insert(CourseEntry.TABLE_NAME, null, cValues);
        return newId;
    }

    private void updateDatabase(String name, int age, String dob, String date, String dept, boolean isFullTime, String courseName, int credits) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(StudentEntry.COLUMN_NAME_NAME, name);
        values.put(StudentEntry.COLUMN_NAME_AGE, age);
        values.put(StudentEntry.COLUMN_NAME_DOB, dob);
        values.put(StudentEntry.COLUMN_NAME_REG_DATE, date);
        values.put(StudentEntry.COLUMN_NAME_DEPARTMENT, dept);
        values.put(StudentEntry.COLUMN_NAME_IS_FULLTIME, isFullTime ? 1 : 0);
        db.update(StudentEntry.TABLE_NAME, values, StudentEntry._ID + " = ?", new String[]{String.valueOf(studentId)});

        ContentValues cValues = new ContentValues();
        cValues.put(CourseEntry.COLUMN_NAME_COURSE_NAME, courseName);
        cValues.put(CourseEntry.COLUMN_NAME_CREDITS, credits);
        db.update(CourseEntry.TABLE_NAME, cValues, CourseEntry.COLUMN_STUDENT_ID + " = ?", new String[]{String.valueOf(studentId)});
    }

    private void syncWithServer(String name, int age, String dob, String date, String dept, boolean isFullTime, String course, int credits, int method, String id) {
        String url = (id == null) ? BASE_URL : BASE_URL + "/" + id;
        
        // For PUT requests with multipart, many backends prefer POST with _method=PUT
        int requestMethod = (method == Request.Method.PUT) ? Request.Method.POST : method;

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(requestMethod, url,
                response -> {
                    Toast.makeText(getContext(), "Synced with Server!", Toast.LENGTH_SHORT).show();
                    finishFragment();
                },
                error -> {
                    String message = "Server sync failed";
                    if (error.networkResponse != null) {
                        message += ": " + error.networkResponse.statusCode;
                        Log.e("Volley", "Error body: " + new String(error.networkResponse.data));
                    }
                    Log.e("Volley", message + " - " + error.getMessage());
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    finishFragment();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("name", name);
                params.put("age", String.valueOf(age));
                params.put("dob", dob);
                params.put("reg_date", date);
                params.put("department", dept);
                params.put("is_fulltime", isFullTime ? "1" : "0");
                params.put("image_path", "p1");
                
                // Laravel style for array data in multipart
                params.put("courses[0][course_name]", course);
                params.put("courses[0][credits]", String.valueOf(credits));

                if (method == Request.Method.PUT) {
                    params.put("_method", "PUT");
                }
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                if (imageBytes != null) {
                    long imagename = System.currentTimeMillis();
                    params.put("image", new DataPart(imagename + ".jpg", imageBytes, "image/jpeg"));
                }
                return params;
            }
        };

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(multipartRequest);
    }

    private void finishFragment() {
        if (listener != null) listener.onStudentAdded();
        getParentFragmentManager().beginTransaction().remove(this).commit();
    }
}
