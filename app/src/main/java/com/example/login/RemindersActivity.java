package com.example.login;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RemindersActivity extends AppCompatActivity {

    private RecyclerView recyclerViewReminders;
    private ReminderAdapter reminderAdapter;
    private List<Reminder> reminderList = new ArrayList<>();
    private FloatingActionButton btnAddReminder; // Change Button to FloatingActionButton
    ExecutorService executorService = Executors.newSingleThreadExecutor();
    LiveData<List<Reminder>> liveData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders);

        recyclerViewReminders = findViewById(R.id.recyclerViewReminders);
        btnAddReminder = findViewById(R.id.btnAddReminder); // Update the ID to fabAddReminder

        // Set up RecyclerView
        recyclerViewReminders.setLayoutManager(new LinearLayoutManager(this));
        reminderAdapter = new ReminderAdapter(reminderList);
        recyclerViewReminders.setAdapter(reminderAdapter);

        // FloatingActionButton to add a new reminder
        btnAddReminder.setOnClickListener(v -> {
            Intent intent = new Intent(RemindersActivity.this, AddReminderActivity.class);
            startActivityForResult(intent, 1);
        });

        // ItemTouchHelper for swipe to delete
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                reminderList.remove(position);
                reminderAdapter.notifyItemRemoved(position);
                Toast.makeText(RemindersActivity.this, "Reminder Deleted", Toast.LENGTH_SHORT).show();
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerViewReminders);

        // Load reminders from the database
        liveData = ReminderDatabase.getInstance(RemindersActivity.this).reminderDao().getAllReminders();
        liveData.observe(this, reminders -> {
            if (reminders == null) return;
            Log.e("TAG", "onCreate: " + reminders);
            reminderList.clear();
            reminderList.addAll(reminders);
            reminderAdapter.notifyDataSetChanged();
        });

        // Create notification channel
        createNotificationChannel();
    }

    // Create notification channel
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Medicine Reminder";
            String description = "Channel for Medicine Reminder Notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("med_reminder_channel", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            Reminder newReminder = (Reminder) data.getSerializableExtra("newReminder");
            long timestamp = data.getLongExtra("timestamp", 0);
            Intent notificationIntent = new Intent(this, NotificationReceiver.class);
            notificationIntent.putExtra("medicineName", newReminder.getMedicineName());
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, newReminder.getId(), notificationIntent, PendingIntent.FLAG_IMMUTABLE);

            // Schedule the alarm
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, timestamp, pendingIntent);
            }
            if (newReminder != null) {
                executorService.execute(() -> ReminderDatabase.getInstance(RemindersActivity.this).reminderDao().insert(newReminder));
                Toast.makeText(this, "Reminder Added", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
