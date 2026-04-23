package com.example.smartcampus;

public class TimetableModel {
    public String time, subject, type, faculty, room;

    public TimetableModel() {
        // Empty constructor required for Firebase
    }

    public TimetableModel(String time, String subject, String type, String faculty, String room) {
        this.time = time;
        this.subject = subject;
        this.type = type;
        this.faculty = faculty;
        this.room = room;
    }
}