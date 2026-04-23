package com.example.smartcampus;

public class SemesterResultModel {
    public String semesterName;
    public String sgpa;
    public String cgpa;
    public String percentage; // Added field

    public SemesterResultModel(String semesterName, String sgpa, String cgpa, String percentage) {
        this.semesterName = semesterName;
        this.sgpa = sgpa;
        this.cgpa = cgpa;
        this.percentage = percentage;
    }
}