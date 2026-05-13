package com.kigaliwebartisans.helloworld;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.kigaliwebartisans.helloworld.FeedReaderContract.CourseEntry;
import com.kigaliwebartisans.helloworld.FeedReaderContract.StudentEntry;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> studentList;
    private Context context;
    private StudentDbHelper dbHelper;
    private OnStudentClickListener clickListener;

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
    }

    public StudentAdapter(Context context, List<Student> studentList, OnStudentClickListener clickListener) {
        this.context = context;
        this.studentList = studentList;
        this.clickListener = clickListener;
        this.dbHelper = new StudentDbHelper(context);
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.tvName.setText(student.getName());
        holder.tvDept.setText("Dept: " + student.getDepartment());
        holder.tvDate.setText("Reg Date: " + student.getRegDate());
        holder.tvStatus.setText("Status: " + (student.getIsFullTime() == 1 ? "Full-time" : "Part-time"));

        String courseName = getCourseForStudent(student.getId());
        holder.tvCourse.setText("Course: " + courseName);

        String imageUrl = student.getFullImageUrl();
        if (imageUrl != null) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.bg_circle)
                    .error(R.drawable.bg_circle)
                    .circleCrop()
                    .into(holder.ivAvatar);
        } else {
            int resId = context.getResources().getIdentifier(student.getImagePath(), "drawable", context.getPackageName());
            if (resId != 0) {
                holder.ivAvatar.setImageResource(resId);
            } else {
                holder.ivAvatar.setImageResource(R.drawable.bg_circle);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onStudentClick(student);
            }
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    private String getCourseForStudent(long studentId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {CourseEntry.COLUMN_NAME_COURSE_NAME};
        String selection = CourseEntry.COLUMN_STUDENT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(studentId)};

        Cursor cursor = db.query(CourseEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        String course = "N/A";
        if (cursor != null && cursor.moveToFirst()) {
            course = cursor.getString(cursor.getColumnIndexOrThrow(CourseEntry.COLUMN_NAME_COURSE_NAME));
            cursor.close();
        }
        return course;
    }

    public void updateData(List<Student> newList) {
        this.studentList = newList;
        notifyDataSetChanged();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvDept, tvDate, tvCourse, tvStatus;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_student_avatar);
            tvName = itemView.findViewById(R.id.tv_student_name);
            tvDept = itemView.findViewById(R.id.tv_student_dept);
            tvDate = itemView.findViewById(R.id.tv_student_date);
            tvCourse = itemView.findViewById(R.id.tv_student_course);
            tvStatus = itemView.findViewById(R.id.tv_student_status);
        }
    }
}