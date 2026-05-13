package com.kigaliwebartisans.helloworld;

public class Student {
    private long id;
    private String name;
    private int age;
    private String dob;
    private String regDate;
    private String department;
    private int isFullTime;
    private String imagePath;

    public Student(long id, String name, int age, String dob, String regDate, String department, int isFullTime, String imagePath) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.dob = dob;
        this.regDate = regDate;
        this.department = department;
        this.isFullTime = isFullTime;
        this.imagePath = imagePath;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getDob() { return dob; }
    public String getRegDate() { return regDate; }
    public String getDepartment() { return department; }
    public int getIsFullTime() { return isFullTime; }
    public String getImagePath() { return imagePath; }

    public String getFullImageUrl() {
        if (imagePath == null || imagePath.isEmpty() || imagePath.equals("p1")) {
            return null;
        }
        if (imagePath.startsWith("http")) {
            return imagePath;
        }
        // Base URL for the server
        return "http://10.0.2.2:8000" + imagePath;
    }
}