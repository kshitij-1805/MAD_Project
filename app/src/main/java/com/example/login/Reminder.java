package com.example.login;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.List;

@Entity(tableName = "reminder_table")
public class Reminder implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String medicineName;
    private String dosage;
    private String frequency;
    private String timing;
    private List<String> days;

    // Constructors, getters, and setters
    public Reminder(String medicineName, String dosage, String frequency, String timing, List<String> days) {
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.timing = timing;
        this.days = days;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMedicineName() { return medicineName; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public String getTiming() { return timing; }
    public List<String> getDays() { return days; }

    @NonNull
    @Override
    public String toString() {
        return this.medicineName;
    }
}
