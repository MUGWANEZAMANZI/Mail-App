package com.kigaliwebartisans.helloworld;

public class Student {
    private long id;
    private String name;
    private String regDate;
    private String imagePath;

    public Student(long id, String name, String regDate, String imagePath) {
        this.id = id;
        this.name = name;
        this.regDate = regDate;
        this.imagePath = imagePath;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getRegDate() { return regDate; }
    public String getImagePath() { return imagePath; }
}