package com.example.login;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddReminderActivity extends AppCompatActivity {

    private EditText etMedicineName, etDosage;
    private Spinner spinnerFrequency;
    private Button btnSelectDate, btnSelectTime, btnSaveReminder;
    private TextView tvSelectedDate, tvSelectedTime;
    private CheckBox cbAllDays, cbMonday, cbTuesday, cbWednesday, cbThursday, cbFriday, cbSaturday, cbSunday;

    private String selectedDate = "None";
    private String selectedTime = "None";
    private String selectedFrequency = "";
    private static int reminderIdCounter = 0; // Static counter for unique IDs

    // Method to get the next unique reminder ID
    private int getNextReminderId() {
        return reminderIdCounter++;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reminder);

        etMedicineName = findViewById(R.id.etMedicineName);
        etDosage = findViewById(R.id.etDosage);
        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        btnSaveReminder = findViewById(R.id.btnSaveReminder);
        cbAllDays = findViewById(R.id.cbAllDays);
        cbMonday = findViewById(R.id.cbMonday);
        cbTuesday = findViewById(R.id.cbTuesday);
        cbWednesday = findViewById(R.id.cbWednesday);
        cbThursday = findViewById(R.id.cbThursday);
        cbFriday = findViewById(R.id.cbFriday);
        cbSaturday = findViewById(R.id.cbSaturday);
        cbSunday = findViewById(R.id.cbSunday);

        // Setup frequency spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.frequency_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(adapter);

        spinnerFrequency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFrequency = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedFrequency = ""; // Default selection
            }
        });

        // Date Picker
        btnSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        tvSelectedDate.setText("Selected Date: " + selectedDate);
                    }, year, month, day);
            datePickerDialog.show();
        });

        // Time Picker
        btnSelectTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, selectedHour, selectedMinute) -> {
                        selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
                        tvSelectedTime.setText("Selected Time: " + selectedTime);
                    }, hour, minute, true);
            timePickerDialog.show();
        });

        // Handle Save Reminder Button
        btnSaveReminder.setOnClickListener(v -> saveReminder());

        // Handle All Days checkbox
        cbAllDays.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cbMonday.setChecked(isChecked);
            cbTuesday.setChecked(isChecked);
            cbWednesday.setChecked(isChecked);
            cbThursday.setChecked(isChecked);
            cbFriday.setChecked(isChecked);
            cbSaturday.setChecked(isChecked);
            cbSunday.setChecked(isChecked);
        });
    }

    private void saveReminder() {
        String medicineName = etMedicineName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();

        // Ensure no fields are empty
        if (medicineName.isEmpty() || dosage.isEmpty() || selectedDate.equals("None") || selectedTime.equals("None")) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a new reminder
        Reminder reminder = new Reminder(medicineName, dosage, selectedFrequency, selectedTime, getSelectedDays());

//        reminder.setId(getNextReminderId());
//        scheduleNotification(reminder);
        // Return to main activity or update the RecyclerView
        Intent intent = new Intent();
        intent.putExtra("newReminder", reminder); // Sending data back
        setResult(RESULT_OK, intent);
        finish(); // Close the activity
    }


    private void scheduleNotification(Reminder reminder) {
        // Parse the selected date and time
        String[] dateParts = selectedDate.split("/");
        String[] timeParts = selectedTime.split(":");

        int selectedYear = Integer.parseInt(dateParts[2]);
        int selectedMonth = Integer.parseInt(dateParts[1]) - 1; // Months are 0-indexed
        int selectedDay = Integer.parseInt(dateParts[0]);
        int selectedHour = Integer.parseInt(timeParts[0]);
        int selectedMinute = Integer.parseInt(timeParts[1]);

        // Set up the calendar with the selected date and time
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, selectedYear);
        calendar.set(Calendar.MONTH, selectedMonth);
        calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
        calendar.set(Calendar.MINUTE, selectedMinute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Check if the selected time is in the past
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            // If the selected time is in the past, add one day
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        // Create the notification intent
        Intent notificationIntent = new Intent(this, NotificationReceiver.class);
        notificationIntent.putExtra("medicineName", reminder.getMedicineName());
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, reminder.getId(), notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Schedule the alarm
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

    private List<String> getSelectedDays() {
        List<String> days = new ArrayList<>();
        if (cbAllDays.isChecked()) {
            days.add("All Days");
        } else {
            if (cbMonday.isChecked()) days.add("Monday");
            if (cbTuesday.isChecked()) days.add("Tuesday");
            if (cbWednesday.isChecked()) days.add("Wednesday");
            if (cbThursday.isChecked()) days.add("Thursday");
            if (cbFriday.isChecked()) days.add("Friday");
            if (cbSaturday.isChecked()) days.add("Saturday");
            if (cbSunday.isChecked()) days.add("Sunday");
        }
        return days; // Returns the list of selected days
    }
}