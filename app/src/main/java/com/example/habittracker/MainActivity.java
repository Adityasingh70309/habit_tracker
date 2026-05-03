package com.example.habittracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity implements HabitAdapter.OnHabitActionListener {

    private AppDatabase db;
    private HabitDao habitDao;
    private HabitAdapter adapter;
    private EditText habitEditText;
    private List<Habit> habitList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);
        habitDao = db.habitDao();

        habitEditText = findViewById(R.id.habitEditText);
        Button addButton = findViewById(R.id.addButton);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        habitList = habitDao.getAllHabits();
        adapter = new HabitAdapter(habitList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> {
            String habitName = habitEditText.getText().toString().trim();
            if (!TextUtils.isEmpty(habitName)) {
                Habit newHabit = new Habit(habitName);
                habitDao.insert(newHabit);
                habitEditText.setText("");
                refreshHabits();
            } else {
                Toast.makeText(this, "Enter a habit name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshHabits() {
        habitList = habitDao.getAllHabits();
        adapter.updateData(habitList);
    }

    @Override
    public void onComplete(Habit habit) {
        long now = System.currentTimeMillis();
        long lastCompleted = habit.getLastCompletedTimestamp();

        if (isSameDay(lastCompleted, now)) {
            return; // Already completed today
        }

        if (isYesterday(lastCompleted)) {
            habit.setCurrentStreak(habit.getCurrentStreak() + 1);
        } else {
            habit.setCurrentStreak(1);
        }

        if (habit.getCurrentStreak() > habit.getBestStreak()) {
            habit.setBestStreak(habit.getCurrentStreak());
        }

        habit.setLastCompletedTimestamp(now);
        habitDao.update(habit);
        refreshHabits();
    }

    @Override
    public void onDelete(Habit habit) {
        habitDao.delete(habit);
        refreshHabits();
    }

    private boolean isSameDay(long ts1, long ts2) {
        if (ts1 == 0 || ts2 == 0) return false;
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(ts1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTimeInMillis(ts2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private boolean isYesterday(long ts) {
        if (ts == 0) return false;
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(ts);
        Calendar cal2 = Calendar.getInstance();
        cal2.add(Calendar.DAY_OF_YEAR, -1);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
}
