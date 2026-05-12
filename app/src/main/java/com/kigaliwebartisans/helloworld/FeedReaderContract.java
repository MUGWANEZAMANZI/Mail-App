package com.kigaliwebartisans.helloworld;

import android.provider.BaseColumns;

public final class FeedReaderContract {
    private FeedReaderContract() {}

    // Table 1: Student Details
    public static class StudentEntry implements BaseColumns {
        public static final String TABLE_NAME = "studentDetails";
        public static final String COLUMN_NAME_NAME = "name";
        public static final String COLUMN_NAME_AGE = "age";
        public static final String COLUMN_NAME_DOB = "dob";
        public static final String COLUMN_NAME_REG_DATE = "regDate";
        public static final String COLUMN_NAME_DEPARTMENT = "department";
        public static final String COLUMN_NAME_IS_FULLTIME = "isFullTime";
        public static final String COLUMN_NAME_IMAGE_PATH = "imagePath";
    }

    // Table 2: Student Courses (Linked by Student ID)
    public static class CourseEntry implements BaseColumns {
        public static final String TABLE_NAME = "studentCourses";
        public static final String COLUMN_NAME_COURSE_NAME = "courseName";
        public static final String COLUMN_NAME_CREDITS = "credits";
        public static final String COLUMN_STUDENT_ID = "studentId";
    }
}