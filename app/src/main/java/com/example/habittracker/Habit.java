package com.example.habittracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "habits")
public class Habit {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private int currentStreak;
    private int bestStreak;
    private long lastCompletedTimestamp; // 0 if never completed

    public Habit(String name) {
        this.name = name;
        this.currentStreak = 0;
        this.bestStreak = 0;
        this.lastCompletedTimestamp = 0;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }
    public long getLastCompletedTimestamp() { return lastCompletedTimestamp; }
    public void setLastCompletedTimestamp(long lastCompletedTimestamp) { this.lastCompletedTimestamp = lastCompletedTimestamp; }
}
