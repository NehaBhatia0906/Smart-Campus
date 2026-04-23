package com.example.smartcampus;

public class FacultyModel {
    public String id; // The Firebase key (e.g., fac_nusratj)
    public String name;
    public String designation;
    public String cabin;
    public boolean is_in_cabin;

    public FacultyModel() {
        // Required empty constructor for Firebase
    }

    public FacultyModel(String id, String name, String designation, String cabin, boolean is_in_cabin) {
        this.id = id;
        this.name = name;
        this.designation = designation;
        this.cabin = cabin;
        this.is_in_cabin = is_in_cabin;
    }
}