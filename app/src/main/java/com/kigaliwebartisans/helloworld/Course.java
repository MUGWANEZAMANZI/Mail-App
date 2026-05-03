package com.kigaliwebartisans.helloworld;

public class Course {
    private long id;
    private String courseName;
    private int credits;
    private long studentId;

    public Course(long id, String courseName, int credits, long studentId) {
        this.id = id;
        this.courseName = courseName;
        this.credits = credits;
        this.studentId = studentId;
    }

    public long getId() { return id; }
    public String getCourseName() { return courseName; }
    public int getCredits() { return credits; }
    public long getStudentId() { return studentId; }
}