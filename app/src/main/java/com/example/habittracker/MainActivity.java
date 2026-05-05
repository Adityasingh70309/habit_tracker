package com.example.habittracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity implements HabitAdapter.OnHabitActionListener {

    private AppDatabase db;
    private HabitDao habitDao;
    private HabitAdapter adapter;
    private EditText habitEditText;
    private List<Habit> habitList;
    private TextView emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);
        habitDao = db.habitDao();

        habitEditText = findViewById(R.id.habitEditText);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        emptyState = findViewById(R.id.emptyState);

        adapter = new HabitAdapter(null, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadHabits();

        // ✅ FAB Click instead of Button
        fab.setOnClickListener(v -> {
            String habitName = habitEditText.getText().toString().trim();

            if (!TextUtils.isEmpty(habitName)) {
                new Thread(() -> {
                    habitDao.insert(new Habit(habitName));

                    runOnUiThread(() -> {
                        habitEditText.setText("");
                        Toast.makeText(this, "Habit added", Toast.LENGTH_SHORT).show();
                        loadHabits();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Enter a habit name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ✅ Load + Empty State Handling
    private void loadHabits() {
        new Thread(() -> {
            habitList = habitDao.getAllHabits();

            runOnUiThread(() -> {
                adapter.updateData(habitList);

                if (habitList == null || habitList.isEmpty()) {
                    emptyState.setVisibility(View.VISIBLE);
                } else {
                    emptyState.setVisibility(View.GONE);
                }
            });
        }).start();
    }

    @Override
    public void onComplete(Habit habit) {
        new Thread(() -> {
            long now = System.currentTimeMillis();
            long lastCompleted = habit.getLastCompletedTimestamp();

            if (isSameDay(lastCompleted, now)) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Already completed today", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            if (lastCompleted == 0) {
                habit.setCurrentStreak(1);
            } else if (isYesterday(lastCompleted)) {
                habit.setCurrentStreak(habit.getCurrentStreak() + 1);
            } else {
                habit.setCurrentStreak(1);
            }

            if (habit.getCurrentStreak() > habit.getBestStreak()) {
                habit.setBestStreak(habit.getCurrentStreak());
            }

            habit.setLastCompletedTimestamp(now);
            habitDao.update(habit);

            runOnUiThread(() -> {
                Toast.makeText(this, "Habit completed!", Toast.LENGTH_SHORT).show();
                loadHabits();
            });
        }).start();
    }

    @Override
    public void onDelete(Habit habit) {
        new Thread(() -> {
            habitDao.delete(habit);

            runOnUiThread(() -> {
                Toast.makeText(this, "Habit deleted", Toast.LENGTH_SHORT).show();
                loadHabits();
            });
        }).start();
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