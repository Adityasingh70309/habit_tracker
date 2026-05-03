package com.example.habittracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Calendar;
import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    private List<Habit> habitList;
    private OnHabitActionListener listener;

    public interface OnHabitActionListener {
        void onComplete(Habit habit);
        void onDelete(Habit habit);
    }

    public HabitAdapter(List<Habit> habitList, OnHabitActionListener listener) {
        this.habitList = habitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habitList.get(position);
        holder.habitName.setText(habit.getName());
        holder.streakText.setText("Streak: " + habit.getCurrentStreak());

        // Simple check to see if completed today
        boolean isCompletedToday = isSameDay(habit.getLastCompletedTimestamp(), System.currentTimeMillis());
        holder.completeButton.setEnabled(!isCompletedToday);
        holder.completeButton.setText(isCompletedToday ? "Done" : "Complete");

        holder.completeButton.setOnClickListener(v -> listener.onComplete(habit));
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(habit));
    }

    @Override
    public int getItemCount() {
        return habitList.size();
    }

    public void updateData(List<Habit> newList) {
        this.habitList = newList;
        notifyDataSetChanged();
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

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        TextView habitName, streakText;
        Button completeButton;
        ImageButton deleteButton;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            habitName = itemView.findViewById(R.id.habitName);
            streakText = itemView.findViewById(R.id.streakText);
            completeButton = itemView.findViewById(R.id.completeButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
