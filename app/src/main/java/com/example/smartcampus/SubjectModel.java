package com.example.smartcampus;

public class SubjectModel {
    public String subjectName;
    public int totalAttended;
    public int totalConducted;

    public SubjectModel(String subjectName, int totalAttended, int totalConducted) {
        this.subjectName = subjectName;
        this.totalAttended = totalAttended;
        this.totalConducted = totalConducted;
    }
}